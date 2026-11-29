package app.darek.fuchy

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.darek.data.AppPreferences
import app.darek.listen.Command
import app.darek.listen.enabledCommands
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** phase-3.md, *Tests*: fails towards dialling what the user did not type, or another gate's Number. */
class NumberTest {
    @get:Rule val folder = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @After
    fun tearDown() = scope.cancel()

    private val gate = ownCommand("gate")

    private fun calling(
        id: String,
        fucha: String,
    ): Command = gate.copy(id = id, fucha = fucha, bundled = false)

    private val bramy =
        ownFucha.copy(
            id = "bramy",
            bundled = false,
            approved = true,
            commands = listOf(calling("garage", "bramy"), calling("wicket", "bramy")),
        )

    private fun numbered(
        fucha: String,
        vararg numbers: Pair<String, String>,
    ) = fucha to FuchaState(on = true, numbers = mapOf(*numbers))

    private fun normalisedNumber(typed: String) = Number.normalised(typed)?.digits

    @Test
    fun spaces_dashes_and_brackets_go_and_one_leading_plus_stays() {
        assertEquals("+48123456789", normalisedNumber(" +48 (12) 345-67-89 "))
        assertEquals("123", normalisedNumber("1-2-3"))
        assertEquals("600700800", normalisedNumber("600 700–800"))
        assertEquals("123456789012345", normalisedNumber("123456789012345"))
    }

    @Test
    fun anything_else_is_refused() {
        listOf(
            "",
            "12",
            "+12",
            "1234567890123456",
            "++48123456",
            "48+123456",
            "123.456.789",
            "123#",
            "*100#",
            "abc123456",
            "١٢٣٤٥٦",
            "+",
        ).forEach { assertNull(it, normalisedNumber(it)) }
    }

    @Test
    fun a_command_that_calls_is_enabled_only_with_its_own_number() {
        val garageOnly = mapOf(numbered("bramy", "garage" to "111"))
        assertEquals(setOf("garage"), enabledCommands(listOf(bramy), garageOnly).map { it.id }.toSet())

        val otherFucha = bramy.copy(id = "inne", commands = listOf(calling("garage", "inne")))
        assertTrue(enabledCommands(listOf(otherFucha), garageOnly).isEmpty())

        val gateUnderOwnId = mapOf(numbered(ownFucha.id, "garage" to "111"))
        assertFalse(enabledCommands(listOf(ownFucha), gateUnderOwnId).any { it.calls })
    }

    @Test
    fun a_fucha_from_outside_that_calls_is_enabled_only_granted_and_with_its_own_number() {
        val garage = CommandSource(id = "garaz", phrase = "otwórz garaż", action = "call", reply = "Otwieram garaż.")
        val outside =
            accepted(
                weather
                    .copy(id = "bramy", permissions = listOf("call"), addresses = emptyList(), sends = emptyList())
                    .withCommand(garage),
            )

        fun enabled(state: FuchaState) =
            listenFor(listOf(Installed(outside, isOn(outside, state, emptyMap()), state))).enabled.map { it.id }.toSet()

        val number = mapOf("garaz" to "600700800")
        val granted = setOf(Permission.CALL)
        assertEquals(setOf("garaz"), enabled(FuchaState(on = true, granted = granted, numbers = number)))
        assertEquals(emptySet<String>(), enabled(FuchaState(on = true, granted = granted)))
        assertEquals(emptySet<String>(), enabled(FuchaState(on = true, numbers = number)))
        assertEquals(
            emptySet<String>(),
            enabled(FuchaState(on = true, granted = granted, numbers = mapOf("gate" to "1"))),
        )
    }

    @Test
    fun the_number_dialled_is_the_firing_command_s_own() {
        val states = mapOf(numbered("bramy", "garage" to "111", "wicket" to "222"))
        assertEquals("111", states.numberFor(bramy.commands[0]))
        assertEquals("222", states.numberFor(bramy.commands[1]))
        assertNull(states.numberFor(gate))
    }

    @Test
    fun an_update_keeps_the_numbers_of_commands_that_still_call_by_id_and_drops_the_rest() {
        val old = FuchaState(on = true, numbers = mapOf("garage" to "111", "wicket" to "222"))
        val newer =
            bramy.copy(
                version = 2,
                commands = listOf(calling("garage", "bramy"), calling("door", "bramy")),
            )
        val after = stateAfter(InstallPlan(newer, Installed(bramy, true, old), emptyList()), old)
        assertEquals(mapOf("garage" to "111"), after.numbers)

        val speaksNow = newer.copy(commands = listOf(calling("garage", "bramy").copy(action = Action.SPEAK)))
        assertEquals(
            emptyMap<String, String>(),
            stateAfter(InstallPlan(speaksNow, Installed(bramy, true, old), emptyList()), old).numbers,
        )
    }

    @Test
    fun a_fresh_install_clears_the_numbers() {
        val old = FuchaState(on = true, numbers = mapOf("garage" to "111"))
        val unsigned = bramy.copy(version = 2, approved = false)
        val plan = InstallPlan(unsigned, Installed(bramy, true, old), emptyList())
        assertTrue(plan.fresh)
        assertEquals(emptyMap<String, String>(), stateAfter(plan, old).numbers)
    }

    @Test
    fun saving_a_number_on_a_fresh_install_leaves_darek_s_own_fucha_on_and_stores_only_its_digits() =
        runBlocking {
            val preferences =
                AppPreferences(PreferenceDataStoreFactory.create(scope = scope) { folder.newFile("p.preferences_pb") })
            val fuchy = Fuchy(folder.newFolder("fuchy"), ownFucha, preferences)
            fuchy.load()

            fuchy.setNumber(gate, Number.normalised(" 600 700-800 "))
            assertTrue(
                fuchy.installed
                    .first()
                    .single { it.fucha.bundled }
                    .on,
            )
            assertEquals(ownFucha.commands.toSet(), fuchy.enabled.first())
            assertEquals("600700800", fuchy.numberFor(gate))

            fuchy.setNumber(gate, null)
            assertTrue(
                fuchy.installed
                    .first()
                    .single { it.fucha.bundled }
                    .on,
            )
            assertFalse(fuchy.enabled.first().any { it.calls })
        }
}
