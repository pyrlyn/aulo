package aulo.policy

import aulo.types.ChatId
import kotlin.time.Instant

/** A standing answer: this tool on this subject is allowed, or refused, from now on. */
data class Grant(
    val tool: String,
    /** A [Subject.key]. */
    val subject: String,
    val allow: Boolean,
    /** The chat the answer was given for; `null` covers every chat. */
    val chatId: ChatId?,
    val createdAt: Instant,
    /** `null` never expires. */
    val expiresAt: Instant? = null,
) {
    internal fun isLive(
        tool: String,
        chat: ChatId,
        now: Instant,
    ): Boolean = this.tool == tool && (chatId == null || chatId == chat) && (expiresAt == null || now < expiresAt)
}

/** Where grants are kept. The daemon puts them in `aulo.db`, so they survive a restart (T5.3). */
interface GrantBook {
    fun all(): List<Grant>

    /** Returns once [grant] is kept; an exception means that it is not. */
    fun add(grant: Grant)
}
