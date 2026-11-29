package app.darek.fuchy

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.darek.data.AppPreferences
import app.darek.listen.Command
import app.darek.speak.PolishPhonemes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** phase-3.md section 4: the user's own Reply. */
class ReplyTest {
    @get:Rule val folder = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @After
    fun tearDown() = scope.cancel()

    private val sayIt = ownCommand("say-something")

    private fun speaking(id: String): Command = sayIt.copy(id = id, fucha = "gadki", bundled = false)

    private val gadki =
        ownFucha.copy(
            id = "gadki",
            bundled = false,
            approved = true,
            commands = listOf(speaking("hello"), speaking("bye")),
        )

    private fun written(
        typed: String,
        own: String = "Co tam, mordo?",
    ) = WrittenReply.of(typed, own)?.text

    @Test
    fun every_command_whose_reply_is_spoken_gets_an_editor_and_no_other() {
        assertEquals(listOf("say-something", "gate"), ownFucha.rewritable.map { it.id })
        assertTrue(accepted(weatherAction).rewritable.isEmpty())
        assertEquals(listOf("jaka-pogoda"), accepted(weather).rewritable.map { it.id })
    }

    @Test
    fun a_reply_is_read_only_for_its_own_command_and_only_while_it_speaks_one() {
        val states = mapOf("gadki" to FuchaState(on = true, replies = mapOf("hello" to "Siema!")))
        assertEquals("Siema!", states.replyFor(gadki.commands[0]))
        assertNull(states.replyFor(gadki.commands[1]))
        assertNull(states.replyFor(gadki.commands[0].copy(fucha = "inne")))
        assertNull(states.replyFor(gadki.commands[0].copy(action = Action.WEATHER)))
    }

    @Test
    fun an_update_keeps_the_replies_of_commands_that_still_speak_by_id_and_drops_the_rest() {
        val old = FuchaState(on = true, replies = mapOf("hello" to "Siema!", "bye" to "Nara!"))
        val newer =
            gadki.copy(
                version = 2,
                commands = listOf(speaking("hello"), speaking("bye").copy(action = Action.WEATHER), speaking("new")),
            )
        val after = stateAfter(InstallPlan(newer, Installed(gadki, true, old), emptyList()), old)
        assertEquals(mapOf("hello" to "Siema!"), after.replies)
    }

    @Test
    fun a_fresh_install_clears_the_replies() {
        val old = FuchaState(on = true, replies = mapOf("hello" to "Siema!"))
        val plan = InstallPlan(gadki.copy(version = 2, approved = false), Installed(gadki, true, old), emptyList())
        assertTrue(plan.fresh)
        assertEquals(emptyMap<String, String>(), stateAfter(plan, old).replies)
    }

    @Test
    fun a_blank_reply_or_the_fucha_s_own_typed_back_is_the_fucha_s_own() {
        assertNull(written(""))
        assertNull(written("   "))
        assertNull(written(" Co tam, mordo? "))
        assertEquals("Elo, ziomek.", written("Elo, ziomek."))
    }

    @Test
    fun a_reply_is_capped_at_200_characters_without_splitting_a_character() {
        assertEquals(WrittenReply.MAX, WrittenReply.capped("a".repeat(250)).length)
        assertEquals("a".repeat(199), WrittenReply.capped("a".repeat(199) + "😀"))
        assertEquals("a".repeat(198) + "😀", WrittenReply.capped("a".repeat(198) + "😀😀"))
        assertEquals("ą", WrittenReply.capped("ą"))
    }

    @Test
    fun the_editor_lists_what_the_voice_cannot_say_each_once() {
        assertEquals(
            listOf("%", "@", "é", "😀", "&"),
            PolishPhonemes.unvoiced("Mam 50% dla @Ani i @Ola, café 😀 & więcej"),
        )
    }

    @Test
    fun letters_numbers_and_marks_nobody_says_aloud_are_not_listed() {
        listOf(
            "Otwieram bramę.",
            "ZAŻÓŁĆ GĘŚLĄ JAŹŃ!",
            "Jest 21:30, a na dworze -5°C, jutro +2°.",
            "„Tak” (albo nie) – powiedział… \"ok\" 'no'?",
            "Brama otwarta; wjeżdżaj: x, q, v",
        ).forEach { assertEquals(it, emptyList<String>(), PolishPhonemes.unvoiced(it)) }
    }

    @Test
    fun saving_a_reply_on_a_fresh_install_leaves_darek_s_own_fucha_on() =
        runBlocking {
            val preferences =
                AppPreferences(PreferenceDataStoreFactory.create(scope = scope) { folder.newFile("p.preferences_pb") })
            val fuchy = Fuchy(folder.newFolder("fuchy"), ownFucha, preferences)
            fuchy.load()

            fuchy.setReply(sayIt, WrittenReply.of("Elo!", own = "Co tam, mordo?"))
            assertTrue(
                fuchy.installed
                    .first()
                    .single { it.fucha.bundled }
                    .on,
            )
            assertEquals("Elo!", fuchy.replyFor(sayIt))

            fuchy.setReply(sayIt, null)
            assertNull(fuchy.replyFor(sayIt))
            assertTrue(
                fuchy.installed
                    .first()
                    .single { it.fucha.bundled }
                    .on,
            )
        }
}
