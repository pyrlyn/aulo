package aulo.policy

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SubjectTest {
    @Test
    fun everySubjectHasOneKey() {
        val keys =
            mapOf(
                Subject.Shell("git status") to "shell:git status",
                Subject.App("com.apple.Safari") to "app:com.apple.Safari",
                Subject.Site("bank.example") to "site:bank.example",
                Subject.File("/home/a/b.txt") to "file:/home/a/b.txt",
                Subject.File("/") to "file:/",
                Subject.File("C:\\work\\b.txt") to "file:C:\\work\\b.txt",
                Subject.Mcp("github", "issues/list") to "mcp:github/issues/list",
                Subject.Input(InputKind.POINTER) to "input:pointer",
            )
        keys.forEach { (subject, key) -> assertEquals(key, subject.key) }
    }

    // A second spelling of a subject would pass beside the rule written for the first.
    @Test
    fun anotherSpellingOfAHostIsRejected() {
        val hosts =
            listOf(
                "Bank.example",
                "bank.example.",
                "https://bank.example",
                "me@bank.example",
                "bank.example:443",
                "bank.example/pay",
                "bank。example",
                "bänk.example",
                ".bank.example",
                "bank..example",
                " bank.example",
                "",
            )
        hosts.forEach { assertFailsWith<IllegalArgumentException>(it) { Subject.Site(it) } }
    }

    @Test
    fun aPathThatIsNotResolvedIsRejected() {
        val paths =
            listOf(
                "notes.txt",
                "~/notes.txt",
                "/work/../etc/passwd",
                "/work/./a",
                "/work//a",
                "/work/",
                "/work/a\u0000.txt",
                "C:\\work\\..\\a",
                "C:/work/a",
                "c:\\work",
                "C:work",
                "\\\\host\\share",
            )
        paths.forEach { assertFailsWith<IllegalArgumentException>(it) { Subject.File(it) } }
    }

    @Test
    fun namesFromOutsideAreCappedAndPlain() {
        val long = "a".repeat(Subject.MAX_NAME_BYTES)
        assertEquals("app:$long", Subject.App(long).key)
        assertFailsWith<IllegalArgumentException> { Subject.App(long + "a") }
        assertFailsWith<IllegalArgumentException> { Subject.App("com.a\n") }
        assertFailsWith<IllegalArgumentException> { Subject.Mcp("a/b", "c") }
        assertFailsWith<IllegalArgumentException> { Subject.Mcp("a", "") }
        assertFailsWith<IllegalArgumentException> { Subject.Shell("  ") }
        assertFailsWith<IllegalArgumentException> { Subject.Shell("x".repeat(Subject.MAX_COMMAND_BYTES + 1)) }
        assertFailsWith<IllegalArgumentException> { Subject.File("/" + "x".repeat(Subject.MAX_PATH_BYTES)) }
    }
}
