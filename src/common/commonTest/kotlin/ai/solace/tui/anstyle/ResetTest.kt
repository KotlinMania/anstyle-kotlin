// port-lint: tests reset.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame

class ResetTest {
    private fun assertNoAlign(d: Displayable) {
        val expected = d.toString()
        val actual = buildString { d.formatTo(this) }
        assertEquals(expected, actual)
        assertFalse(actual.endsWith(" "))
    }

    @Test
    fun printSizeOf() {
        // Honest Rust semantic note: core::mem::size_of inspects stack layout in bytes,
        // whereas Reset is a singleton object in Kotlin; verify identity and debug output instead.
        assertSame(Reset, Reset.clone())
        assertEquals("Reset", Reset.debugString())
        assertEquals(0, Reset.compareTo(Reset))
    }

    @Test
    fun noAlign() {
        assertNoAlign(Reset)
        assertNoAlign(Reset.render())
    }
}
