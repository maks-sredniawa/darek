package app.darek.fuchy

import app.darek.listen.configured
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The first-run card shows exactly while this is false (phase-3.md section 5). A wrong row hides the way in. */
class ConfiguredTest {
    private val own = Installed(ownFucha, on = true)

    private fun configuredWith(vararg all: Installed) = configured(listenFor(all.toList()).enabled)

    @Test
    fun darek_s_own_commands_that_only_reply_do_not_count() {
        assertFalse(configuredWith(own))
    }

    @Test
    fun nothing_on_does_not_count() {
        assertFalse(configuredWith())
        assertFalse(configuredWith(own.copy(on = false)))
    }

    @Test
    fun the_gate_with_its_number_counts() {
        assertTrue(configuredWith(own.copy(state = gateNumbered("+48600100200").getValue(ownFucha.id))))
    }

    @Test
    fun a_number_on_a_fucha_that_is_off_does_not_count() {
        assertFalse(configuredWith(Installed(ownFucha, on = false, gateNumbered("+48600100200").getValue(ownFucha.id))))
    }

    @Test
    fun an_installed_fucha_that_is_on_counts() {
        assertTrue(configuredWith(own, Installed(accepted(weatherAction), on = true)))
    }

    @Test
    fun an_installed_fucha_that_is_off_does_not_count() {
        assertFalse(configuredWith(own, Installed(accepted(weatherAction), on = false)))
    }
}
