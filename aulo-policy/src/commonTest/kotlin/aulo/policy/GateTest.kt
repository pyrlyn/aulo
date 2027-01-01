package aulo.policy

import aulo.types.ChatId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class GateTest {
    private class Book : GrantBook {
        val kept = mutableListOf<Grant>()
        var broken = false

        override fun all(): List<Grant> = if (broken) error("unreadable") else kept.toList()

        override fun add(grant: Grant) {
            if (broken) error("read-only") else kept += grant
        }
    }

    private val fixed =
        object : Clock {
            override fun now() = NOW
        }
    private val book = Book()
    private val time = TestTimeSource()
    private val make = Subject.Shell("make")

    private fun gate(rules: Rules = Rules()) = Gate(Policy(rules) { false }, book, 1.minutes, fixed, time)

    private fun Gate.ask(
        call: ToolCall,
        turn: TurnState = TURN,
    ) = call.also { assertIs<Ruling.Wait>(submit(it, turn)) }.id

    @Test
    fun aCallRunsOnlyOnAnAllowAndOnce() {
        val call = call(make)
        val run = assertIs<Ruling.Run>(gate(Rules(allow = listOf(rule(make.key)))).submit(call, TURN))
        assertEquals(call, run.permit.use())
        assertFailsWith<IllegalStateException> { run.permit.use() }
        assertEquals(Ruling.Refuse(Step.RULE), gate(Rules(deny = listOf(rule(make.key)))).submit(call, TURN))
    }

    @Test
    fun theFirstAnswerWins() {
        val gate = gate()
        val call = call(make)
        val id = gate.ask(call)
        assertEquals(call, assertIs<Ruling.Run>(gate.answer(id, Answer.ALLOW_ONCE, AnswerSource.CLICK)).permit.use())
        assertNull(gate.answer(id, Answer.ALLOW_ONCE, AnswerSource.CLICK))
        assertNull(gate.answer(call().id, Answer.ALLOW_ONCE, AnswerSource.CLICK), "never asked")
        assertTrue(book.kept.isEmpty(), "once leaves no grant")
    }

    @Test
    fun noAnswerInTimeRefuses() {
        val gate = gate()
        val late = gate.ask(call())
        time += 59.seconds
        val fresh = gate.ask(call())
        assertEquals(emptyList(), gate.expire())
        time += 1.seconds
        assertEquals(Ruling.Refuse(Step.TIMEOUT), gate.answer(late, Answer.ALLOW_ALWAYS, AnswerSource.CLICK))
        assertTrue(book.kept.isEmpty())
        time += 59.seconds
        assertEquals(listOf(fresh), gate.expire())
        assertNull(gate.answer(fresh, Answer.ALLOW_ONCE, AnswerSource.CLICK))
    }

    @Test
    fun alwaysIsReusedInTheNextTurnAndChatOnlyInItsChat() {
        val gate = gate()
        val elsewhere = TURN.copy(chatId = ChatId.new())
        gate.answer(gate.ask(call(make)), Answer.ALLOW_CHAT, AnswerSource.CLICK)
        assertIs<Ruling.Run>(gate.submit(call(make), TURN))
        gate.answer(gate.ask(call(make), elsewhere), Answer.ALLOW_ALWAYS, AnswerSource.CLICK)
        assertIs<Ruling.Run>(gate.submit(call(make), elsewhere))
        assertEquals(listOf(CHAT, null), book.kept.map { it.chatId })
        // The grants are all that carries over, so a daemon that reads them back decides the same.
        assertIs<Ruling.Run>(gate().submit(call(make), elsewhere))
    }

    @Test
    fun neverRefusesTheNextCallAndAnOpenOne() {
        val gate = gate()
        val first = gate.ask(call(make))
        val second = gate.ask(call(make))
        assertEquals(Ruling.Refuse(Step.APPROVAL), gate.answer(first, Answer.DENY_ALWAYS, AnswerSource.VOICE))
        assertEquals(Ruling.Refuse(Step.GRANT), gate.answer(second, Answer.ALLOW_ALWAYS, AnswerSource.CLICK))
        assertEquals(Ruling.Refuse(Step.GRANT), gate.submit(call(make), TURN))
        assertEquals(listOf(false), book.kept.map { it.allow })
    }

    @Test
    fun anAlwaysThatCannotStandCountsOnce() {
        val gate = gate()
        val id = gate.ask(call(make, Risk.DESTRUCTIVE))
        assertIs<Ruling.Run>(gate.answer(id, Answer.ALLOW_ALWAYS, AnswerSource.CLICK))
        assertTrue(book.kept.isEmpty())
        gate.ask(call(make, Risk.DESTRUCTIVE))
    }

    @Test
    fun aSpokenYesNeverWidensAccess() {
        val gate = gate()
        val destructive = gate.ask(call(make, Risk.DESTRUCTIVE))
        assertEquals(
            Ruling.Wait(destructive, needsClick = true),
            gate.answer(destructive, Answer.ALLOW_ONCE, AnswerSource.VOICE),
        )
        assertIs<Ruling.Run>(gate.answer(destructive, Answer.ALLOW_ONCE, AnswerSource.CLICK))

        val plain = gate.ask(call(make))
        for (answer in listOf(Answer.ALLOW_CHAT, Answer.ALLOW_ALWAYS)) {
            assertIs<Ruling.Wait>(gate.answer(plain, answer, AnswerSource.VOICE))
        }
        assertTrue(book.kept.isEmpty())
        assertIs<Ruling.Run>(gate.answer(plain, Answer.ALLOW_ONCE, AnswerSource.VOICE))

        val refused = gate.ask(call(make, Risk.DESTRUCTIVE))
        assertEquals(Ruling.Refuse(Step.APPROVAL), gate.answer(refused, Answer.DENY_ONCE, AnswerSource.VOICE))
    }

    @Test
    fun stopClosesEveryOpenQuestion() {
        val gate = gate()
        val other = ChatId.new()
        val here = gate.ask(call())
        val there = gate.ask(call(), TURN.copy(chatId = other))
        assertEquals(listOf(there), gate.stop(other))
        assertEquals(listOf(here), gate.stop())
        assertNull(gate.answer(here, Answer.ALLOW_ONCE, AnswerSource.CLICK))
    }

    @Test
    fun aReusedCallIdAndAFloodOfQuestionsAreRefused() {
        val gate = gate()
        val call = call(make)
        gate.ask(call)
        val swapped = call.copy(subjects = listOf(Subject.Shell("rm -rf /")))
        assertEquals(Ruling.Refuse(Step.UNDECIDABLE), gate.submit(swapped, TURN))
        repeat(Gate.MAX_OPEN - 1) { gate.ask(call()) }
        assertEquals(Ruling.Refuse(Step.UNDECIDABLE), gate.submit(call(), TURN))
    }

    @Test
    fun grantsThatCannotBeReadOrKeptRunNothing() {
        val gate = gate(Rules(allow = listOf(rule("shell:other"))))
        val id = gate.ask(call(make))
        book.broken = true
        assertEquals(Ruling.Refuse(Step.UNDECIDABLE), gate.submit(call(Subject.Shell("other")), TURN))
        assertEquals(Ruling.Refuse(Step.UNDECIDABLE), gate.answer(id, Answer.ALLOW_ALWAYS, AnswerSource.CLICK))
    }
}
