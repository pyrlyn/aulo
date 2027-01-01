package aulo.policy

import aulo.types.AuloEvent
import aulo.types.CallId
import aulo.types.ChatId
import kotlin.time.Instant

/** What a call can do at most: the tool's own declaration, or the shell classifier's answer for a command (T5.2). */
enum class Risk { READ_ONLY, WRITE, EXEC, DESTRUCTIVE }

/** One tool call, as the agent loop asks for it. */
data class ToolCall(
    val id: CallId,
    val tool: String,
    /** Everything the call acts on. A call that names nothing cannot be judged and is refused. */
    val subjects: List<Subject>,
    /** `null` when neither the tool nor the classifier knows; no rule or grant then means refused. */
    val risk: Risk?,
    /** The tool declares a payment or a use of credentials, which a spoken yes never approves. */
    val paysOrSignsIn: Boolean = false,
) {
    init {
        // Plugin and MCP tool names come from third parties.
        require(tool.isNotBlank()) { "tool is empty" }
        require(tool.encodeToByteArray().size <= AuloEvent.ApprovalRequired.MAX_TOOL_BYTES) { "tool is too long" }
    }
}

/** The state of the turn a call belongs to. */
data class TurnState(
    val chatId: ChatId,
    /** No client is attached, or the run is a routine: nobody can answer. */
    val unattended: Boolean,
    /** Web pages, tool output or screenshots entered this turn, so the call may follow instructions found in them. */
    val sawUntrusted: Boolean,
)

/** From the weakest to the strictest, so that the strictest of several is their maximum. */
enum class Decision { ALLOW, ASK, DENY }

/** The step of spec §7 that settled a call; shown to the person and written to the audit log. */
enum class Step { RULE, GRANT, RISK, BLOCKLIST, UNTRUSTED_CONTENT, UNATTENDED, UNDECIDABLE, APPROVAL, TIMEOUT, STOPPED }

data class Verdict(
    val decision: Decision,
    val step: Step,
    /** Only a click or key approves, never a spoken yes. */
    val needsClick: Boolean = false,
    /** Whether an "always" answer may settle the next call like this one. */
    val grantable: Boolean = false,
)

/** Tells whether one rule covers [Subject] for a tool. The rule grammar comes from perm-rules (T1.8). */
fun interface SubjectRule {
    fun covers(
        tool: String,
        subject: Subject,
    ): Boolean
}

/** The configured rules. Deny is read first, then allow, then ask. */
data class Rules(
    val deny: List<SubjectRule> = emptyList(),
    val allow: List<SubjectRule> = emptyList(),
    val ask: List<SubjectRule> = emptyList(),
)

/** Names the subjects that always ask: banking, payments, crypto, password managers and system settings (T5.6). */
fun interface Blocklist {
    fun contains(subject: Subject): Boolean
}

/**
 * Decides every tool call outside the model. [judge] is a pure function of its arguments and fails closed: what no
 * rule, grant or risk settles is refused, and so is a call whose rule or blocklist throws.
 *
 * Nothing is allowed by default. Without a rule or a grant even a read asks.
 */
class Policy(
    private val rules: Rules,
    private val blocklist: Blocklist,
) {
    fun judge(
        call: ToolCall,
        turn: TurnState,
        grants: List<Grant>,
        now: Instant,
    ): Verdict {
        if (call.subjects.isEmpty()) return UNDECIDABLE
        val live = grants.filter { it.isLive(call.tool, turn.chatId, now) }
        val verdicts =
            try {
                call.subjects.map { guard(call, it, turn, settle(call, it, live)) }
            } catch (_: Exception) {
                // A broken rule must not open the gate, whichever rule it was.
                return UNDECIDABLE
            }
        val strictest = verdicts.maxBy { it.decision }
        return strictest.copy(
            needsClick = verdicts.any { it.needsClick },
            grantable = verdicts.all { it.grantable || it.decision == Decision.ALLOW } && strictest.grantable,
        )
    }

    // Rules, grants and risk. A refusal the person gave as "never" counts with the deny rules, so that no allow rule
    // can overrule it.
    private fun settle(
        call: ToolCall,
        subject: Subject,
        live: List<Grant>,
    ): Verdict {
        fun List<SubjectRule>.cover() = any { it.covers(call.tool, subject) }
        val granted = live.filter { it.subject == subject.key }
        // A destructive or paying call needs its own click each time, so no standing yes covers it.
        val standing = !call.alwaysClicks()
        return when {
            rules.deny.cover() -> Verdict(Decision.DENY, Step.RULE)
            granted.any { !it.allow } -> Verdict(Decision.DENY, Step.GRANT)
            rules.allow.cover() -> Verdict(Decision.ALLOW, Step.RULE)
            rules.ask.cover() -> Verdict(Decision.ASK, Step.RULE)
            granted.isNotEmpty() && standing -> Verdict(Decision.ALLOW, Step.GRANT)
            call.risk == null -> UNDECIDABLE
            else -> Verdict(Decision.ASK, Step.RISK, grantable = standing)
        }
    }

    // The steps after the rules. They only ever make a verdict stricter.
    private fun guard(
        call: ToolCall,
        subject: Subject,
        turn: TurnState,
        settled: Verdict,
    ): Verdict {
        if (settled.decision == Decision.DENY) return settled
        val readOnly = call.risk == Risk.READ_ONLY
        var verdict = settled.copy(needsClick = call.alwaysClicks())
        if (blocklist.contains(subject)) {
            verdict = Verdict(Decision.ASK, Step.BLOCKLIST, needsClick = true)
        } else if (turn.sawUntrusted && !readOnly) {
            val step = if (verdict.decision == Decision.ASK) verdict.step else Step.UNTRUSTED_CONTENT
            verdict = verdict.copy(decision = Decision.ASK, step = step, grantable = false)
        }
        val needsPerson = verdict.decision == Decision.ASK || !readOnly
        return if (turn.unattended && needsPerson) Verdict(Decision.DENY, Step.UNATTENDED) else verdict
    }

    private companion object {
        val UNDECIDABLE = Verdict(Decision.DENY, Step.UNDECIDABLE)
    }
}

// An unknown risk may be a destructive one.
private fun ToolCall.alwaysClicks() = risk == null || risk == Risk.DESTRUCTIVE || paysOrSignsIn
