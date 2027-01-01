package aulo.policy

import aulo.types.CallId
import aulo.types.ChatId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

internal val NOW = Instant.parse("2026-11-23T10:00:00Z")
internal val CHAT = ChatId.new()
internal val TURN = TurnState(CHAT, unattended = false, sawUntrusted = false)

internal fun rule(vararg keys: String) = SubjectRule { _, subject -> subject.key in keys }

internal fun call(
    subject: Subject = Subject.Shell("make"),
    risk: Risk? = Risk.EXEC,
    vararg more: Subject,
) = ToolCall(CallId.new(), "tool", listOf(subject, *more), risk)

internal fun grant(
    subject: Subject,
    allow: Boolean = true,
    chatId: ChatId? = null,
    expiresAt: Instant? = null,
) = Grant("tool", subject.key, allow, chatId, NOW, expiresAt)

class PolicyTest {
    private val subjects =
        listOf(
            Subject.Shell("make"),
            Subject.App("com.example.notes"),
            Subject.Site("news.example"),
            Subject.File("/work/a.txt"),
            Subject.Mcp("github", "list"),
            Subject.Input(InputKind.KEYBOARD),
        )
    private val make = Subject.Shell("make")
    private val bank = Subject.Site("bank.example")

    private fun judge(
        call: ToolCall,
        rules: Rules = Rules(),
        turn: TurnState = TURN,
        grants: List<Grant> = emptyList(),
        blocklist: Blocklist = Blocklist { it == bank },
    ) = Policy(rules, blocklist).judge(call, turn, grants, NOW)

    @Test
    fun rulesDecideForEverySubjectInTheOrderDenyAllowAsk() {
        for (subject in subjects) {
            val hit = listOf(rule(subject.key))
            val table =
                listOf(
                    Rules(deny = hit, allow = hit, ask = hit) to Decision.DENY,
                    Rules(allow = hit, ask = hit) to Decision.ALLOW,
                    Rules(ask = hit) to Decision.ASK,
                )
            for ((rules, decision) in table) {
                val verdict = judge(call(subject), rules)
                assertEquals(decision to Step.RULE, verdict.decision to verdict.step, subject.key)
            }
            // A rule for something else settles nothing.
            assertEquals(Step.RISK, judge(call(subject), Rules(allow = listOf(rule("shell:other")))).step)
        }
    }

    @Test
    fun withoutARuleOrAGrantNothingIsAllowed() {
        for (subject in subjects) {
            for (risk in Risk.entries) {
                val verdict = judge(call(subject, risk))
                assertEquals(Decision.ASK to Step.RISK, verdict.decision to verdict.step, "${subject.key} $risk")
                assertEquals(risk == Risk.DESTRUCTIVE, verdict.needsClick)
                assertEquals(risk != Risk.DESTRUCTIVE, verdict.grantable)
            }
            assertEquals(Verdict(Decision.DENY, Step.UNDECIDABLE), judge(call(subject, risk = null)))
        }
    }

    @Test
    fun aCallThatNamesNothingIsRefused() {
        val silent = ToolCall(CallId.new(), "tool", emptyList(), Risk.READ_ONLY)
        assertEquals(Verdict(Decision.DENY, Step.UNDECIDABLE), judge(silent, Rules(allow = listOf(SubjectRule { _, _ -> true }))))
        assertFailsWith<IllegalArgumentException> { silent.copy(tool = " ") }
        assertFailsWith<IllegalArgumentException> { silent.copy(tool = "t".repeat(129)) }
    }

    @Test
    fun aRuleOrBlocklistThatThrowsRefuses() {
        val broken = SubjectRule { _, _ -> error("broken") }
        val all = SubjectRule { _, _ -> true }
        val refused = Verdict(Decision.DENY, Step.UNDECIDABLE)
        assertEquals(refused, judge(call(), Rules(deny = listOf(broken), allow = listOf(all))))
        assertEquals(refused, judge(call(), Rules(allow = listOf(broken))))
        assertEquals(refused, judge(call(), Rules(allow = listOf(all)), blocklist = { error("broken") }))
    }

    @Test
    fun theStrictestSubjectDecides() {
        val other = Subject.File("/etc/hosts")
        val allowMake = Rules(allow = listOf(rule(make.key)))
        assertEquals(Decision.ALLOW, judge(call(make), allowMake).decision)
        val mixed = judge(call(make, Risk.WRITE, other), allowMake)
        assertEquals(Decision.ASK, mixed.decision)
        assertTrue(mixed.grantable)
        assertEquals(Decision.DENY, judge(call(make, Risk.WRITE, other), allowMake.copy(deny = listOf(rule(other.key)))).decision)
        // One subject of the call always asks, so no "always" settles the call.
        val withBank = judge(call(make, Risk.WRITE, bank))
        assertEquals(Triple(Decision.ASK, true, false), Triple(withBank.decision, withBank.needsClick, withBank.grantable))
    }

    @Test
    fun aGrantCoversItsToolSubjectChatAndTimeOnly() {
        val allowed = Verdict(Decision.ALLOW, Step.GRANT)
        assertEquals(allowed, judge(call(make), grants = listOf(grant(make))))
        assertEquals(allowed, judge(call(make), grants = listOf(grant(make, chatId = CHAT, expiresAt = NOW + 1.minutes))))
        val strangers =
            listOf(
                grant(Subject.Shell("make clean")),
                grant(make).copy(tool = "other"),
                grant(make, chatId = ChatId.new()),
                grant(make, expiresAt = NOW),
            )
        assertEquals(Step.RISK, judge(call(make), grants = strangers).step)
    }

    @Test
    fun aNeverBeatsAnAllowRuleAndAnAlways() {
        val verdict =
            judge(
                call(make),
                Rules(allow = listOf(rule(make.key))),
                grants = listOf(grant(make), grant(make, allow = false)),
            )
        assertEquals(Verdict(Decision.DENY, Step.GRANT), verdict)
    }

    @Test
    fun aGrantOvercomesNeitherAnAskRuleNorADestructiveOrPayingCall() {
        val grants = listOf(grant(make))
        assertEquals(Decision.ASK, judge(call(make), Rules(ask = listOf(rule(make.key))), grants = grants).decision)
        for (call in listOf(call(make, Risk.DESTRUCTIVE), call(make).copy(paysOrSignsIn = true))) {
            val verdict = judge(call, grants = grants)
            assertEquals(Triple(Decision.ASK, true, false), Triple(verdict.decision, verdict.needsClick, verdict.grantable))
        }
    }

    @Test
    fun theBlocklistAsksWhateverAllowsTheCallAndKeepsADeny() {
        val asks = Verdict(Decision.ASK, Step.BLOCKLIST, needsClick = true)
        val all = SubjectRule { _, _ -> true }
        assertEquals(asks, judge(call(bank, Risk.READ_ONLY), Rules(allow = listOf(all))))
        assertEquals(asks, judge(call(bank, Risk.READ_ONLY), grants = listOf(grant(bank))))
        assertEquals(Decision.DENY, judge(call(bank), Rules(deny = listOf(all))).decision)
    }

    @Test
    fun untrustedContentMakesAnAllowedChangeAskAndLeavesReadsAlone() {
        val seen = TURN.copy(sawUntrusted = true)
        val allow = Rules(allow = listOf(rule(make.key)))
        for (risk in listOf(Risk.WRITE, Risk.EXEC, Risk.DESTRUCTIVE, null)) {
            val verdict = judge(call(make, risk), allow, seen)
            assertEquals(Decision.ASK to Step.UNTRUSTED_CONTENT, verdict.decision to verdict.step, "$risk")
        }
        assertEquals(Decision.ALLOW, judge(call(make, Risk.READ_ONLY), allow, seen).decision)
        assertFalse(judge(call(make), turn = seen).grantable, "an injected call never becomes a standing grant")
    }

    @Test
    fun anUnattendedRunOnlyReadsWhatIsAlreadyAllowed() {
        val alone = TURN.copy(unattended = true)
        val allow = Rules(allow = listOf(rule(make.key)))
        val refused = Verdict(Decision.DENY, Step.UNATTENDED)
        assertEquals(Decision.ALLOW, judge(call(make, Risk.READ_ONLY), allow, alone).decision)
        for (risk in Risk.entries - Risk.READ_ONLY + null) assertEquals(refused, judge(call(make, risk), allow, alone))
        assertEquals(refused, judge(call(make, Risk.READ_ONLY), turn = alone), "nobody is there to ask")
    }
}
