package app.darek.listen

import app.darek.fuchy.gateNumbered
import app.darek.fuchy.ownCommand
import app.darek.fuchy.ownFucha
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A grammar Vosk cannot read drops its words without a sound, and the Command never fires. */
class GrammarTest {
    private val sayOnly = setOf(ownCommand("say-something"), ownCommand("update-fuchy"))
    private val all = ownFucha.commands
    private val decoys = ownFucha.decoys
    private val callOff = Grammar.json(sayOnly, decoys, Persona.DAREK)
    private val callOn = Grammar.json(all, decoys, Persona.DAREK)

    private fun phrases(json: String): List<String> = Json.decodeFromString(json)

    @Test
    fun with_the_call_off_there_is_no_gate_and_no_cancel_word() {
        assertTrue(callOff, callOff.contains("\"darek powiedz coś\""))
        assertFalse(callOff, callOff.contains("\\u"))
        val phrases = phrases(callOff)
        assertFalse(phrases.any { "bramę" in it })
        Grammar.CANCEL_WORDS.forEach { assertFalse(it, it in phrases) }
    }

    @Test
    fun with_the_call_on_the_gate_and_the_cancel_words_are_in() {
        assertTrue(callOn, callOn.contains("\"darek otwórz bramę\""))
        assertFalse(callOn, callOn.contains("\\u"))
        assertTrue(
            callOn
                .toByteArray(Charsets.UTF_8)
                .asList()
                .windowed(2)
                .contains(listOf(0xC4.toByte(), 0x99.toByte())),
        )
        val phrases = phrases(callOn)
        assertTrue(phrases.containsAll(Grammar.CANCEL_WORDS))
        assertTrue("bramę" in phrases)
    }

    @Test
    fun without_a_number_the_gate_is_not_enabled_and_not_in_the_grammar() {
        val enabled = enabledCommands(listOf(ownFucha), gateNumbered(null))
        assertEquals(sayOnly, enabled)
        assertFalse(phrases(Grammar.json(enabled, decoys, Persona.DAREK)).any { "bramę" in it })
    }

    @Test
    fun with_a_number_the_gate_is_enabled_and_in_the_grammar() {
        val enabled = enabledCommands(listOf(ownFucha), gateNumbered("123456789"))
        assertEquals(all.toSet(), enabled)
        assertTrue("darek otwórz bramę" in phrases(Grammar.json(enabled, decoys, Persona.DAREK)))
    }

    @Test
    fun the_decoys_and_unk_are_always_in() {
        listOf(callOff, callOn).map(::phrases).forEach { phrases ->
            assertTrue(phrases.containsAll(Grammar.decoys(Persona.DAREK, decoys)))
            assertTrue(Grammar.UNKNOWN in phrases)
            assertTrue(HEJ in phrases)
            assertTrue("hej darek" in phrases)
            assertEquals(phrases.distinct(), phrases)
        }
    }

    @Test
    fun the_chosen_persona_s_name_starts_every_command_and_the_other_name_is_a_decoy() {
        val daria = phrases(Grammar.json(all, decoys, Persona.DARIA))
        assertTrue("daria powiedz coś" in daria)
        assertTrue("daria otwórz bramę" in daria)
        assertEquals(
            Grammar.decoyPhrases(all, Persona.DARIA).filter { it.startsWith("darek ") },
            daria.filter { it.startsWith("darek ") },
        )
        assertTrue("darek" in daria)
        assertTrue("daria" in phrases(callOff))
    }

    @Test
    fun the_decoys_are_adr_0016_s_list_and_the_other_persona_s_name() {
        val adr0016 =
            setOf(
                "marek",
                "jarek",
                "janek",
                "dawid",
                "maria",
                "marii",
                "darka",
                "darku",
                "darii",
                "darię",
                "dario",
                "otwórz",
                "zamknij",
                "brama",
            )
        assertEquals(adr0016 + "daria", Grammar.decoys(Persona.DAREK, decoys).toSet())
        assertEquals(adr0016 + "darek", Grammar.decoys(Persona.DARIA, decoys).toSet())
        Persona.entries.forEach { assertEquals(Grammar.decoys(it, decoys).distinct(), Grammar.decoys(it, decoys)) }
    }

    @Test
    fun every_name_decoy_has_a_whole_phrase_for_each_enabled_command_and_none_for_the_others() {
        val off = phrases(callOff)
        val on = phrases(Grammar.json(all, decoys, Persona.DARIA))
        assertTrue("dario powiedz coś" in off)
        assertFalse(off.any { it.endsWith("otwórz bramę") && !it.startsWith("darek") })
        (Grammar.NAME_DECOYS + "darek").forEach { name ->
            assertTrue(name, "$name otwórz bramę" in on)
            assertTrue(name, "$name powiedz coś" in on)
        }
        assertFalse("daria otwórz bramę" in Grammar.decoyPhrases(all, Persona.DARIA))
    }
}
