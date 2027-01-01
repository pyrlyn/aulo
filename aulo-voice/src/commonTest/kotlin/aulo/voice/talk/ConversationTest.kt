package aulo.voice.talk

import aulo.speech.SttEngine
import aulo.speech.SttPoll
import aulo.speech.Transcript
import aulo.speech.TtsEngine
import aulo.speech.TtsRequest
import aulo.speech.TurnDecision
import aulo.speech.VadEvent
import aulo.testkit.FakeStt
import aulo.testkit.FakeTts
import aulo.testkit.FakeVad
import aulo.testkit.SPOKEN
import aulo.testkit.SilenceTurn
import aulo.testkit.TTS_SAMPLES_PER_CHAR
import aulo.testkit.frame
import aulo.testkit.loud
import aulo.testkit.quiet
import aulo.types.TurnId
import aulo.types.VoiceState
import kotlin.test.Test
import kotlin.test.assertEquals

private val first = TurnId("01ARZ3NDEKTSV4RRFFQ69G5FA1")
private val second = TurnId("01ARZ3NDEKTSV4RRFFQ69G5FA2")
private val third = TurnId("01ARZ3NDEKTSV4RRFFQ69G5FA3")

class ConversationTest {
    private fun conversation(interruptOnBargeIn: Boolean = true): Conversation {
        val ids = listOf(first, second, third).iterator()
        return Conversation(interruptOnBargeIn, ids::next)
    }

    private val press = TalkInput.StartListening(Trigger.PUSH_TO_TALK)
    private val wake = TalkInput.StartListening(Trigger.WAKE_WORD)

    /** Takes the conversation to the agent working on [first]. */
    private fun Conversation.ask() = apply { feed(press, TalkInput.StopListening, TalkInput.Heard(first, "hello")) }

    /** Takes the conversation to the first sentence of the reply to [first]. */
    private fun Conversation.answer() = ask().apply { on(TalkInput.Sentence(first, "Hi.")) }

    private fun Conversation.feed(vararg inputs: TalkInput) = inputs.flatMap { on(it) }

    @Test
    fun aPressedTurnRunsFromTheMicrophoneToTheLastSample() {
        val talk = conversation()
        assertEquals(listOf(TalkCommand.BeginUtterance(first, null), TalkCommand.Show(VoiceState.LISTENING)), talk.on(press))
        assertEquals(listOf(TalkCommand.FinishUtterance(first), TalkCommand.Show(VoiceState.THINKING)), talk.on(TalkInput.StopListening))
        // Waiting for the transcript and waiting for the agent are both thinking, so clients hear of it once.
        assertEquals(listOf<TalkCommand>(TalkCommand.Submit(first, "hello")), talk.on(TalkInput.Heard(first, "hello")))
        assertEquals(
            listOf(TalkCommand.BeginSpeech(first), TalkCommand.Speak(first, "Hi."), TalkCommand.Show(VoiceState.SPEAKING)),
            talk.on(TalkInput.Sentence(first, "Hi.")),
        )
        assertEquals(listOf<TalkCommand>(TalkCommand.Speak(first, "Bye.")), talk.on(TalkInput.Sentence(first, "Bye.")))
        assertEquals(listOf<TalkCommand>(TalkCommand.FinishSpeech(first)), talk.on(TalkInput.ReplyEnded(first)))
        assertEquals(listOf<TalkCommand>(TalkCommand.Show(VoiceState.IDLE)), talk.on(TalkInput.PlaybackEnded(first)))
    }

    @Test
    fun aPauseDoesNotEndAnUtteranceTheUserHoldsOpen() {
        val talk = conversation()
        talk.on(press)
        assertEquals(emptyList(), talk.feed(TalkInput.SpeechStarted(0), TalkInput.EndOfTurn, press))
        assertEquals(VoiceState.LISTENING, talk.state)
    }

    @Test
    fun aPauseEndsAnUtteranceAWakeWordOpened() {
        val talk = conversation()
        talk.on(wake)
        assertEquals(listOf(TalkCommand.FinishUtterance(first), TalkCommand.Show(VoiceState.THINKING)), talk.on(TalkInput.EndOfTurn))
    }

    @Test
    fun aPressTakesOverAnOpenMicrophoneAndAWakeWordDoesNotReleaseIt() {
        val talk = conversation()
        talk.on(wake)
        assertEquals(emptyList(), talk.feed(press, wake, TalkInput.EndOfTurn))
        assertEquals(TalkCommand.FinishUtterance(first), talk.on(TalkInput.StopListening).first())
    }

    @Test
    fun sayingNothingStartsNoTurn() {
        val talk = conversation()
        talk.feed(press, TalkInput.StopListening)
        assertEquals(listOf<TalkCommand>(TalkCommand.Show(VoiceState.IDLE)), talk.on(TalkInput.Heard(first, " \n")))
    }

    @Test
    fun speakingOverAReplySilencesItBeforeAnythingElse() {
        val talk = conversation().answer()
        assertEquals(
            listOf(
                TalkCommand.StopSpeech(first),
                TalkCommand.Interrupt(first),
                TalkCommand.BeginUtterance(second, 640),
                TalkCommand.Show(VoiceState.LISTENING),
            ),
            talk.on(TalkInput.SpeechStarted(640)),
        )
        // Nobody holds the microphone, so silence ends it.
        assertEquals(TalkCommand.FinishUtterance(second), talk.on(TalkInput.EndOfTurn).first())
    }

    @Test
    fun aKeptTurnWorksOnUnheard() {
        val talk = conversation(interruptOnBargeIn = false).answer()
        assertEquals(
            listOf(TalkCommand.StopSpeech(first), TalkCommand.BeginUtterance(second, 640), TalkCommand.Show(VoiceState.LISTENING)),
            talk.on(TalkInput.SpeechStarted(640)),
        )
        assertEquals(
            emptyList(),
            talk.feed(TalkInput.Sentence(first, "Late."), TalkInput.ReplyEnded(first), TalkInput.PlaybackEnded(first)),
        )
        talk.feed(TalkInput.EndOfTurn, TalkInput.Heard(second, "wait"))
        assertEquals(emptyList(), talk.feed(TalkInput.Sentence(first, "Later."), TalkInput.ReplyEnded(first)))
        assertEquals(TalkCommand.BeginSpeech(second), talk.on(TalkInput.Sentence(second, "Yes?")).first())
    }

    @Test
    fun aFinishedReplyIsSilencedButNotInterrupted() {
        val talk = conversation().answer()
        talk.on(TalkInput.ReplyEnded(first))
        assertEquals(
            listOf(TalkCommand.StopSpeech(first), TalkCommand.BeginUtterance(second, 640), TalkCommand.Show(VoiceState.LISTENING)),
            talk.on(TalkInput.SpeechStarted(640)),
        )
    }

    @Test
    fun aPressTakesTheFloorWhileTheAgentThinks() {
        assertEquals(
            listOf(TalkCommand.Interrupt(first), TalkCommand.BeginUtterance(second, null), TalkCommand.Show(VoiceState.LISTENING)),
            conversation().ask().on(press),
        )
        assertEquals(
            listOf(TalkCommand.BeginUtterance(second, null), TalkCommand.Show(VoiceState.LISTENING)),
            conversation(interruptOnBargeIn = false).ask().on(press),
        )
    }

    @Test
    fun aPressBeforeTheTranscriptStartsOverAndTheOldTranscriptIsDropped() {
        val talk = conversation()
        talk.feed(press, TalkInput.StopListening)
        assertEquals(
            listOf(TalkCommand.CancelUtterance(first), TalkCommand.BeginUtterance(second, null), TalkCommand.Show(VoiceState.LISTENING)),
            talk.on(press),
        )
        talk.on(TalkInput.StopListening)
        assertEquals(emptyList(), talk.on(TalkInput.Heard(first, "old")))
        assertEquals(listOf<TalkCommand>(TalkCommand.Submit(second, "new")), talk.on(TalkInput.Heard(second, "new")))
    }

    @Test
    fun speechIsNotABargeInWhenNothingIsSpoken() {
        assertEquals(emptyList(), conversation().on(TalkInput.SpeechStarted(0)))
        assertEquals(emptyList(), conversation().ask().on(TalkInput.SpeechStarted(0)))
    }

    @Test
    fun aReplyWithNothingToSayEndsSilently() {
        assertEquals(listOf<TalkCommand>(TalkCommand.Show(VoiceState.IDLE)), conversation().ask().on(TalkInput.ReplyEnded(first)))
    }

    @Test
    fun playbackThatRunsDryMidReplyDoesNotEndTheTurn() {
        val talk = conversation().answer()
        assertEquals(emptyList(), talk.on(TalkInput.PlaybackEnded(first)))
        assertEquals(listOf<TalkCommand>(TalkCommand.Speak(first, "More.")), talk.on(TalkInput.Sentence(first, "More.")))
    }

    @Test
    fun anUtteranceWithNoWorkingEngineEndsTheTurn() {
        val listening = conversation().apply { on(press) }
        assertEquals(listOf<TalkCommand>(TalkCommand.Show(VoiceState.IDLE)), listening.on(TalkInput.EngineFailed(first)))
        val thinking = conversation().apply { feed(press, TalkInput.StopListening) }
        assertEquals(listOf<TalkCommand>(TalkCommand.Show(VoiceState.IDLE)), thinking.on(TalkInput.EngineFailed(first)))
    }

    @Test
    fun aReplyWithNoWorkingVoiceGoesOnUnspoken() {
        val talk = conversation().answer()
        assertEquals(listOf(TalkCommand.StopSpeech(first), TalkCommand.Show(VoiceState.THINKING)), talk.on(TalkInput.EngineFailed(first)))
        assertEquals(emptyList(), talk.on(TalkInput.Sentence(first, "Unheard.")))
        assertEquals(listOf<TalkCommand>(TalkCommand.Show(VoiceState.IDLE)), talk.on(TalkInput.ReplyEnded(first)))

        val ending = conversation().answer().apply { on(TalkInput.ReplyEnded(first)) }
        assertEquals(listOf(TalkCommand.StopSpeech(first), TalkCommand.Show(VoiceState.IDLE)), ending.on(TalkInput.EngineFailed(first)))
    }

    @Test
    fun newsOfAnotherTurnChangesNothing() {
        fun late(turnId: TurnId) =
            listOf(
                TalkInput.Heard(turnId, "x"),
                TalkInput.Sentence(turnId, "x"),
                TalkInput.ReplyEnded(turnId),
                TalkInput.PlaybackEnded(turnId),
                TalkInput.EngineFailed(turnId),
            )
        val phases =
            listOf(
                conversation(),
                conversation().apply { on(press) },
                conversation().apply { feed(press, TalkInput.StopListening) },
                conversation().ask(),
                conversation().answer(),
                conversation().answer().apply { on(TalkInput.ReplyEnded(first)) },
            )
        for (talk in phases) {
            val before = talk.state
            assertEquals(emptyList(), late(third).flatMap { talk.on(it) }, "$before")
            assertEquals(before, talk.state)
        }
    }

    /** The speech worker in miniature: real engine contracts, fake engines, no clock and no devices. */
    private class Worker(
        private val talk: Conversation,
    ) {
        private val vad = FakeVad()
        private val turns = SilenceTurn()
        private val stt: SttEngine = FakeStt()
        private val tts: TtsEngine = FakeTts()
        private val out = FloatArray(1_000)
        private var frames = 0
        private var current = first
        private var hearing = false
        private var speaking = false
        private val answers = mutableListOf<TalkInput>()
        val submitted = mutableListOf<String>()
        val states = mutableListOf<VoiceState>()
        var played = 0
            private set

        fun feed(input: TalkInput) {
            for (command in talk.on(input)) {
                when (command) {
                    is TalkCommand.BeginUtterance -> {
                        current = command.turnId
                        stt.begin(current, null)
                        turns.reset()
                        hearing = true
                    }

                    is TalkCommand.FinishUtterance -> {
                        hearing = false
                        stt.finish()
                        val transcript = Transcript(current)
                        assertEquals(SttPoll.UPDATED, stt.poll(transcript))
                        answers += TalkInput.Heard(transcript.turnId, transcript.text.toString())
                    }

                    is TalkCommand.CancelUtterance -> {
                        stt.cancel()
                    }

                    is TalkCommand.Submit -> {
                        submitted += command.text
                    }

                    is TalkCommand.Interrupt -> {}

                    is TalkCommand.BeginSpeech -> {
                        tts.begin(TtsRequest(command.turnId))
                        speaking = true
                    }

                    is TalkCommand.Speak -> {
                        tts.pushText(command.text)
                    }

                    is TalkCommand.FinishSpeech -> {
                        tts.finish()
                    }

                    is TalkCommand.StopSpeech -> {
                        tts.cancel()
                        speaking = false
                    }

                    is TalkCommand.Show -> {
                        states += command.state
                    }
                }
            }
            while (answers.isNotEmpty()) feed(answers.removeAt(0))
        }

        fun hear(
            samples: FloatArray,
            count: Int,
        ) = repeat(count) {
            val frame = frame(samples, frames++)
            val event = vad.push(frame)
            if (event is VadEvent.SpeechStarted) feed(TalkInput.SpeechStarted(event.position))
            if (hearing) {
                stt.push(frame)
                val inSpeech = samples === loud
                if (turns.push(frame, inSpeech) is TurnDecision.EndOfTurn) feed(TalkInput.EndOfTurn)
            }
        }

        fun play() {
            while (speaking) {
                val poll = tts.poll(out)
                if (poll.isPending) return
                if (poll.isDone) {
                    speaking = false
                    feed(TalkInput.PlaybackEnded(current))
                }
                played += poll.samples
            }
        }
    }

    @Test
    fun fakeEnginesRunAFullTurnAndABargeIn() {
        val worker = Worker(conversation())
        worker.feed(wake)
        worker.hear(loud, 4)
        worker.hear(quiet, 35)
        assertEquals(listOf(SPOKEN.take(8)), worker.submitted)

        val reply = "It is open."
        worker.feed(TalkInput.Sentence(first, reply))
        worker.feed(TalkInput.ReplyEnded(first))
        worker.play()
        assertEquals(reply.length * TTS_SAMPLES_PER_CHAR, worker.played)
        val turn = listOf(VoiceState.LISTENING, VoiceState.THINKING, VoiceState.SPEAKING, VoiceState.IDLE)
        assertEquals(turn, worker.states)

        worker.feed(press)
        worker.hear(loud, 2)
        worker.feed(TalkInput.StopListening)
        worker.feed(TalkInput.Sentence(second, reply))
        worker.hear(quiet, 1)
        worker.hear(loud, 4)
        worker.play()
        assertEquals(reply.length * TTS_SAMPLES_PER_CHAR, worker.played, "a silenced reply plays nothing more")
        worker.hear(quiet, 35)
        assertEquals(3, worker.submitted.size)
        assertEquals(listOf(VoiceState.SPEAKING, VoiceState.LISTENING, VoiceState.THINKING), worker.states.takeLast(3))
    }
}
