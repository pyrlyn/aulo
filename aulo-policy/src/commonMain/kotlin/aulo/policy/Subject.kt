package aulo.policy

/**
 * What a tool call acts on (T5.1). Every value comes from a model, so each type accepts one spelling only and the
 * constructors reject the rest: a rule or grant for `bank.example` must not miss `Bank.Example.`.
 */
sealed interface Subject {
    /** The subject as rules and grants name it, for example `site:bank.example`. */
    val key: String

    /** A whole command line, compared as written: a grant for one command never covers a longer one. */
    data class Shell(
        val command: String,
    ) : Subject {
        init {
            requireText("command", command, MAX_COMMAND_BYTES)
        }

        override val key get() = "shell:$command"
    }

    /** An application by its bundle id. */
    data class App(
        val bundle: String,
    ) : Subject {
        init {
            requireName("bundle", bundle)
        }

        override val key get() = "app:$bundle"
    }

    /**
     * A host name as DNS sees it: lower-case ASCII, punycode for other scripts, no scheme, port, user or trailing dot.
     */
    data class Site(
        val host: String,
    ) : Subject {
        init {
            requireName("host", host)
            require(HOST.matches(host)) { "host is not a plain lower-case host name" }
        }

        override val key get() = "site:$host"
    }

    /**
     * An absolute path, `/` or `C:\` at its root, with `.`, `..` and repeated separators already resolved. The caller
     * resolves links, which needs I/O.
     */
    data class File(
        val path: String,
    ) : Subject {
        init {
            requireText("path", path, MAX_PATH_BYTES)
            val windows = DRIVE.matchesAt(path, 0)
            require(windows || path.startsWith('/')) { "path is not absolute" }
            require(!windows || '/' !in path) { "path mixes separators" }
            val names = path.substringAfter(if (windows) '\\' else '/').split('/', '\\')
            require(names == listOf("") || names.none { it in UNRESOLVED }) { "path is not resolved" }
        }

        override val key get() = "file:$path"
    }

    /** One tool of one MCP server. */
    data class Mcp(
        val server: String,
        val tool: String,
    ) : Subject {
        init {
            requireName("server", server)
            requireName("tool", tool)
            // Otherwise server `a` with tool `b/c` and server `a/b` with tool `c` would share a key.
            require('/' !in server) { "server contains a slash" }
        }

        override val key get() = "mcp:$server/$tool"
    }

    /** Synthetic input to the desktop, by what it drives. */
    data class Input(
        val kind: InputKind,
    ) : Subject {
        override val key get() = "input:${kind.name.lowercase()}"
    }

    companion object {
        /** Longer than any command a person could review in an approval. */
        const val MAX_COMMAND_BYTES = 64 * 1024

        /** `PATH_MAX` of Linux. */
        const val MAX_PATH_BYTES = 4 * 1024

        /** The longest DNS name is 253 characters; tool, server and bundle names stay under the same bound. */
        const val MAX_NAME_BYTES = 253
    }
}

enum class InputKind { KEYBOARD, POINTER }

// One case for the drive too, or `c:\` and `C:\` would be two subjects.
private val DRIVE = Regex("[A-Z]:\\\\")
private val HOST = Regex("[a-z0-9_-]+(\\.[a-z0-9_-]+)*")
private val UNRESOLVED = setOf("", ".", "..")

private fun requireText(
    field: String,
    value: String,
    maxBytes: Int,
) {
    require(value.isNotBlank()) { "$field is empty" }
    require('\u0000' !in value) { "$field contains NUL" }
    require(value.encodeToByteArray().size <= maxBytes) { "$field is longer than $maxBytes bytes" }
}

private fun requireName(
    field: String,
    value: String,
) {
    requireText(field, value, Subject.MAX_NAME_BYTES)
    require(value.none { it.isWhitespace() || it.isISOControl() }) { "$field contains a space or control character" }
}
