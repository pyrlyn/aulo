package aulo.policy

import aulo.types.CallId
import aulo.types.ChatId
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** How a person answered; the decisions of `ApprovalDecision` in proto/aulo/v1/common.proto. */
enum class Answer(
    internal val allows: Boolean,
) {
    ALLOW_ONCE(true),
    ALLOW_CHAT(true),
    ALLOW_ALWAYS(true),
    DENY_ONCE(false),
    DENY_ALWAYS(false),
}

/** How an answer was given. */
enum class AnswerSource { CLICK, VOICE }

/**
 * Proof that one call may run, once. Only a [Gate] makes one, so a tool runner that takes a permit cannot be reached
 * around the policy.
 */
class Permit internal constructor(
    private val call: ToolCall,
) {
    private var used = false

    /** The call to run. Throws the second time: one yes runs one call. */
    fun use(): ToolCall {
        check(!used) { "permit of ${call.id} is already used" }
        used = true
        return call
    }
}

/** What becomes of a call. */
sealed interface Ruling {
    data class Run(
        val permit: Permit,
    ) : Ruling

    /** A person has to answer through [Gate.answer] first. */
    data class Wait(
        val callId: CallId,
        val needsClick: Boolean,
    ) : Ruling

    data class Refuse(
        val step: Step,
    ) : Ruling
}

/**
 * The one way from a tool call to a [Permit]: [policy] first, then, where it says Ask, a person. Every open question
 * ends in a refusal when nobody answers within [timeout].
 *
 * Not thread-safe: the daemon calls it from one coroutine at a time.
 */
class Gate(
    private val policy: Policy,
    private val grants: GrantBook,
    private val timeout: Duration,
    private val clock: Clock = Clock.System,
    // Deadlines follow elapsed time, so setting the system clock back cannot keep a question open.
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {
    private class Question(
        val call: ToolCall,
        val turn: TurnState,
        val verdict: Verdict,
        val deadline: TimeMark,
    )

    private val open = LinkedHashMap<CallId, Question>()

    /** Judges [call]. A call id that is still waiting is refused, so an answer can never reach a different call. */
    fun submit(
        call: ToolCall,
        turn: TurnState,
    ): Ruling {
        if (call.id in open || open.size >= MAX_OPEN) return Ruling.Refuse(Step.UNDECIDABLE)
        val verdict = judge(call, turn)
        return when (verdict.decision) {
            Decision.ALLOW -> {
                Ruling.Run(Permit(call))
            }

            Decision.DENY -> {
                Ruling.Refuse(verdict.step)
            }

            Decision.ASK -> {
                open[call.id] = Question(call, turn, verdict, timeSource.markNow() + timeout)
                Ruling.Wait(call.id, verdict.needsClick)
            }
        }
    }

    /**
     * Takes the person's [answer] to an open question; the first one wins, and `null` means that no such question is
     * open. A spoken yes leaves the question open when it needs a click, and when it would allow more than this call.
     */
    fun answer(
        callId: CallId,
        answer: Answer,
        source: AnswerSource,
    ): Ruling? {
        val question = open[callId] ?: return null
        val late = question.deadline.hasPassedNow()
        val widens = question.verdict.needsClick || answer != Answer.ALLOW_ONCE
        if (!late && answer.allows && source == AnswerSource.VOICE && widens) {
            return Ruling.Wait(callId, question.verdict.needsClick)
        }
        open.remove(callId)
        if (answer == Answer.DENY_ALWAYS) question.keep(allow = false, chatId = null)
        return when {
            late -> Ruling.Refuse(Step.TIMEOUT)
            !answer.allows -> Ruling.Refuse(Step.APPROVAL)
            else -> question.approve(answer)
        }
    }

    /** Closes the questions whose time is up and returns their calls, each of them refused. */
    fun expire(): List<CallId> = close { it.deadline.hasPassedNow() }

    /** The kill switch: closes every open question, or those of [chatId], and returns their calls, all refused. */
    fun stop(chatId: ChatId? = null): List<CallId> = close { chatId == null || it.turn.chatId == chatId }

    private fun close(which: (Question) -> Boolean): List<CallId> {
        val closed = open.filterValues(which).keys.toList()
        open -= closed.toSet()
        return closed
    }

    // The policy is asked again: a "never" given to another question since then also refuses this one.
    private fun Question.approve(answer: Answer): Ruling {
        val again = judge(call, turn)
        if (again.decision == Decision.DENY) return Ruling.Refuse(again.step)
        if (answer != Answer.ALLOW_ONCE && verdict.grantable) {
            keep(allow = true, chatId = turn.chatId.takeIf { answer == Answer.ALLOW_CHAT })
        }
        return Ruling.Run(Permit(call))
    }

    private fun Question.keep(
        allow: Boolean,
        chatId: ChatId?,
    ) {
        call.subjects.distinct().forEach { grants.add(Grant(call.tool, it.key, allow, chatId, clock.now())) }
    }

    private fun judge(
        call: ToolCall,
        turn: TurnState,
    ): Verdict {
        val known =
            try {
                grants.all()
            } catch (_: Exception) {
                // An unreadable "never" must not turn into a yes.
                return Verdict(Decision.DENY, Step.UNDECIDABLE)
            }
        return policy.judge(call, turn, known, clock.now())
    }

    companion object {
        /** Questions open at once. More than this is a model in a loop, not work a person can review. */
        const val MAX_OPEN = 64
    }
}
