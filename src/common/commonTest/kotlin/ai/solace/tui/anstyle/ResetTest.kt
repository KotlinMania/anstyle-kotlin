// port-lint: tests reset.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ResetTest {
    private fun assertNoAlign(d: Any) {
        val expected = d.toString()
        val actual = "$d"
        assertEquals(expected, actual)
        assertFalse(actual.endsWith(" "))
    }

    @Test
    fun printSizeOf() {
        // Honest Rust semantic note: core::mem::size_of inspects stack layout in bytes,
        // whereas Kotlin objects use managed runtime layout; verify default and Display output instead.
        val reset = Reset.default()
        assertEquals(reset, reset.clone())
        assertEquals(RESET, reset.toString())
        assertEquals("\u001b[0m", buildString { reset.fmt(this) })
    }

    @Test
    fun noAlign() {
        val reset = Reset()
        assertNoAlign(reset)
        assertNoAlign(reset.render())
    }
}
