package app.darek.fuchy

import app.darek.listen.Command
import java.text.Normalizer

/** A Reply the user wrote for one Command (phase-3.md section 4), spoken as written by either Persona. */
@JvmInline
value class WrittenReply private constructor(
    val text: String,
) {
    companion object {
        const val MAX = 200

        /** NFC, so a letter typed as a base and a combining mark is the letter the rules read. */
        fun capped(typed: String): String {
            val text = Normalizer.normalize(typed, Normalizer.Form.NFC).take(MAX)
            return if (text.lastOrNull()?.isHighSurrogate() == true) text.dropLast(1) else text
        }

        /** Null when [typed] is blank or is the fucha's own Reply [own], which then follows the Persona again. */
        fun of(
            typed: String,
            own: String,
        ): WrittenReply? = capped(typed).takeIf { it.isNotBlank() && it.trim() != own.trim() }?.let(::WrittenReply)
    }
}

/** The Commands whose Reply the user may rewrite: the weather and *zaktualizuj fuchy* build theirs. */
val Fucha.rewritable: List<Command> get() = commands.filter { it.action.speaksReply }

/** What the user wrote for [command] in its own fucha's state, or null for the fucha's own Reply. */
fun Map<String, FuchaState>.replyFor(command: Command): String? =
    this[command.fucha]?.replies?.get(command.id)?.takeIf { command.action.speaksReply }
