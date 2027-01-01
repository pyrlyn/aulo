package aulo.voice.talk

import aulo.types.TurnId
import aulo.types.VoiceState

/** What happened, in the order the speech worker saw it. */
sealed interface TalkInput {
    /** The user opened the microphone: the push-to-talk hotkey, button or RPC (held until [StopListening]), or a wake word. */
    data class StartListening(
        val trigger: Trigger,
    ) : TalkInput

    /** Push-to-talk was released. */
    data object StopListening : TalkInput

    /** The VAD heard speech start at this stream position. */
    data class SpeechStarted(
        val position: Long,
    ) : TalkInput

    /** The turn detector heard the user finish. */
    data object EndOfTurn : TalkInput

    /** The final transcript of [turnId]; blank when nothing was said. */
    data class Heard(
        val turnId: TurnId,
        val text: String,
    ) : TalkInput

    /** The reply to [turnId] has a sentence ready to speak. */
    data class Sentence(
        val turnId: TurnId,
        val text: String,
    ) : TalkInput

    /** The reply to [turnId] is over, whether the agent finished, failed or was interrupted. */
    data class ReplyEnded(
        val turnId: TurnId,
    ) : TalkInput

    /** The last sample of the reply to [turnId] was played. */
    data class PlaybackEnded(
        val turnId: TurnId,
    ) : TalkInput

    /** Every speech engine failed while [turnId] was being heard or spoken. */
    data class EngineFailed(
        val turnId: TurnId,
    ) : TalkInput
}

/** Who opened the microphone, which decides who ends the utterance. */
enum class Trigger {
    /** The user holds it open, so a pause does not end the utterance: one press is one utterance. */
    PUSH_TO_TALK,

    /** Nobody holds it open; the turn detector ends the utterance. */
    WAKE_WORD,
}

/** What the pipeline does next. Commands come in the order they must run. */
sealed interface TalkCommand {
    /**
     * Start speech to text for [turnId]. [from] is where the user's speech started when it was
     * heard before the microphone was opened (barge-in), so the first word is not lost.
     */
    data class BeginUtterance(
        val turnId: TurnId,
        val from: Long?,
    ) : TalkCommand

    data class FinishUtterance(
        val turnId: TurnId,
    ) : TalkCommand

    data class CancelUtterance(
        val turnId: TurnId,
    ) : TalkCommand

    /** Send the transcript to the chat session as a user turn. */
    data class Submit(
        val turnId: TurnId,
        val text: String,
    ) : TalkCommand

    /** Interrupt the agent's work on [turnId]. */
    data class Interrupt(
        val turnId: TurnId,
    ) : TalkCommand

    /** Start text to speech for the reply to [turnId]; [Speak] follows. */
    data class BeginSpeech(
        val turnId: TurnId,
    ) : TalkCommand

    data class Speak(
        val turnId: TurnId,
        val text: String,
    ) : TalkCommand

    /** No more sentences; play what is queued. */
    data class FinishSpeech(
        val turnId: TurnId,
    ) : TalkCommand

    /** Silence playback now and drop queued speech. */
    data class StopSpeech(
        val turnId: TurnId,
    ) : TalkCommand

    /** Tell clients. */
    data class Show(
        val state: VoiceState,
    ) : TalkCommand
}

/**
 * The turn-taking of one voice conversation (spec §4.3) as a state machine: no audio, clock,
 * engine or coroutine, so every order of events can be tested. The speech worker feeds it from one
 * thread and runs the commands it returns.
 *
 * Results arrive late: an engine or the agent can still answer for a turn the user has talked over.
 * Everything that belongs to a turn carries its id, and a turn that is no longer current is ignored.
 *
 * [interruptOnBargeIn] is `voice.barge_in`: when the user takes the floor from a running reply, the
 * agent is interrupted, or works on and is no longer spoken.
 */
class Conversation(
    private val interruptOnBargeIn: Boolean,
    private val newTurnId: () -> TurnId = TurnId::new,
) {
    private sealed interface Phase {
        val state: VoiceState

        data object Idle : Phase {
            override val state = VoiceState.IDLE
        }

        data class Hearing(
            val turnId: TurnId,
            val held: Boolean,
        ) : Phase {
            override val state = VoiceState.LISTENING
        }

        data class Transcribing(
            val turnId: TurnId,
        ) : Phase {
            override val state = VoiceState.THINKING
        }

        /** The agent works; [muted] once speaking failed, so the rest of the reply is only shown. */
        data class Replying(
            val turnId: TurnId,
            val muted: Boolean,
        ) : Phase {
            override val state = VoiceState.THINKING
        }

        data class Speaking(
            val turnId: TurnId,
            val replyEnded: Boolean,
        ) : Phase {
            override val state = VoiceState.SPEAKING
        }
    }

    private var phase: Phase = Phase.Idle

    val state: VoiceState get() = phase.state

    /** Applies [input] and returns what to do; empty when the input changes nothing. */
    fun on(input: TalkInput): List<TalkCommand> {
        val before = phase.state
        val commands =
            when (input) {
                is TalkInput.StartListening -> start(input.trigger)

                TalkInput.StopListening -> finishUtterance(byUser = true)

                // Speech matters only over a reply. While listening, the turn detector follows it.
                is TalkInput.SpeechStarted -> if (phase is Phase.Speaking) listen(held = false, from = input.position) else emptyList()

                TalkInput.EndOfTurn -> finishUtterance(byUser = false)

                is TalkInput.Heard -> heard(input)

                is TalkInput.Sentence -> sentence(input)

                is TalkInput.ReplyEnded -> replyEnded(input.turnId)

                is TalkInput.PlaybackEnded -> playbackEnded(input.turnId)

                is TalkInput.EngineFailed -> engineFailed(input.turnId)
            }
        return if (phase.state == before) commands else commands + TalkCommand.Show(phase.state)
    }

    private fun start(trigger: Trigger): List<TalkCommand> {
        val held = trigger == Trigger.PUSH_TO_TALK
        val now = phase
        if (now !is Phase.Hearing) return listen(held, from = null)
        // The microphone is open already. A press takes it over, so a pause no longer cuts the user off.
        if (held) phase = now.copy(held = true)
        return emptyList()
    }

    /** Opens a new utterance for the user, whoever had the floor. */
    private fun listen(
        held: Boolean,
        from: Long?,
    ): List<TalkCommand> =
        buildList {
            when (val now = phase) {
                // start() keeps an open utterance, so Hearing never gets here.
                Phase.Idle, is Phase.Hearing -> {}

                is Phase.Transcribing -> {
                    add(TalkCommand.CancelUtterance(now.turnId))
                }

                is Phase.Replying -> {
                    if (interruptOnBargeIn) add(TalkCommand.Interrupt(now.turnId))
                }

                is Phase.Speaking -> {
                    // Silence first: it has 150 ms.
                    add(TalkCommand.StopSpeech(now.turnId))
                    if (interruptOnBargeIn && !now.replyEnded) add(TalkCommand.Interrupt(now.turnId))
                }
            }
            val turnId = newTurnId()
            phase = Phase.Hearing(turnId, held)
            add(TalkCommand.BeginUtterance(turnId, from))
        }

    private fun finishUtterance(byUser: Boolean): List<TalkCommand> {
        val now = phase as? Phase.Hearing ?: return emptyList()
        if (now.held && !byUser) return emptyList()
        phase = Phase.Transcribing(now.turnId)
        return listOf(TalkCommand.FinishUtterance(now.turnId))
    }

    private fun heard(input: TalkInput.Heard): List<TalkCommand> {
        if (phase != Phase.Transcribing(input.turnId)) return emptyList()
        if (input.text.isBlank()) {
            phase = Phase.Idle
            return emptyList()
        }
        phase = Phase.Replying(input.turnId, muted = false)
        return listOf(TalkCommand.Submit(input.turnId, input.text))
    }

    private fun sentence(input: TalkInput.Sentence): List<TalkCommand> {
        val speak = TalkCommand.Speak(input.turnId, input.text)
        return when (phase) {
            Phase.Replying(input.turnId, muted = false) -> {
                phase = Phase.Speaking(input.turnId, replyEnded = false)
                listOf(TalkCommand.BeginSpeech(input.turnId), speak)
            }

            Phase.Speaking(input.turnId, replyEnded = false) -> {
                listOf(speak)
            }

            else -> {
                emptyList()
            }
        }
    }

    private fun replyEnded(turnId: TurnId): List<TalkCommand> {
        val now = phase
        if (now is Phase.Replying && now.turnId == turnId) phase = Phase.Idle
        if (now != Phase.Speaking(turnId, replyEnded = false)) return emptyList()
        phase = Phase.Speaking(turnId, replyEnded = true)
        return listOf(TalkCommand.FinishSpeech(turnId))
    }

    private fun playbackEnded(turnId: TurnId): List<TalkCommand> {
        // Playback that runs dry while the agent still writes is a pause, not the end.
        if (phase == Phase.Speaking(turnId, replyEnded = true)) phase = Phase.Idle
        return emptyList()
    }

    /** Voice fails open: a lost utterance ends the turn, a lost voice leaves the reply on the screen. */
    private fun engineFailed(turnId: TurnId): List<TalkCommand> {
        when (val now = phase) {
            Phase.Idle, is Phase.Replying -> {}

            is Phase.Hearing -> {
                if (now.turnId == turnId) phase = Phase.Idle
            }

            is Phase.Transcribing -> {
                if (now.turnId == turnId) phase = Phase.Idle
            }

            is Phase.Speaking -> {
                if (now.turnId == turnId) {
                    phase = if (now.replyEnded) Phase.Idle else Phase.Replying(turnId, muted = true)
                    return listOf(TalkCommand.StopSpeech(turnId))
                }
            }
        }
        return emptyList()
    }
}
