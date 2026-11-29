// port-lint: tests color.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ColorTest {
    private fun assertNoAlign(d: Displayable) {
        val expected = d.toString()
        val actual = buildString { d.formatTo(this) }
        assertEquals(expected, actual)
        assertFalse(actual.endsWith(" "))
    }

    @Test
    fun maxDisplayBuffer() {
        val c = RgbColor(255u, 255u, 255u)
        val actual = c.renderFg().toString()
        assertEquals("\u001B[38;2;255;255;255m", actual)
        assertEquals(DISPLAY_BUFFER_CAPACITY, actual.length)
    }

    @Test
    fun printSizeOf() {
        // Honest Rust semantic note: core::mem::size_of inspects stack layout in bytes,
        // whereas Kotlin objects use managed runtime layout; verify variant/field invariants instead.
        assertEquals(16, AnsiColor.entries.size)
        assertEquals(19, DISPLAY_BUFFER_CAPACITY)
    }

    @Test
    fun noAlign() {
        assertNoAlign(AnsiColor.White.renderFg())
        assertNoAlign(AnsiColor.White.renderBg())
        assertNoAlign(Ansi256Color(0u).renderFg())
        assertNoAlign(Ansi256Color(0u).renderBg())
        assertNoAlign(RgbColor(0u, 0u, 0u).renderFg())
        assertNoAlign(RgbColor(0u, 0u, 0u).renderBg())
        assertNoAlign(Color.Ansi(AnsiColor.White).renderFg())
        assertNoAlign(Color.Ansi(AnsiColor.White).renderBg())
    }

    @Test
    fun canonicalColorMethods() {
        assertEquals(0u.toUByte(), Ansi256Color(0u).index())
        assertEquals(255u.toUByte(), Ansi256Color(255u).index())
        assertEquals(42u.toUByte(), Ansi256Color(42u).index())

        val black = RgbColor(0u, 0u, 0u)
        assertEquals(0u.toUByte(), black.r())
        assertEquals(0u.toUByte(), black.g())
        assertEquals(0u.toUByte(), black.b())

        val white = RgbColor(255u, 255u, 255u)
        assertEquals(255u.toUByte(), white.r())
        assertEquals(255u.toUByte(), white.g())
        assertEquals(255u.toUByte(), white.b())

        val mixed = RgbColor(12u, 34u, 56u)
        assertEquals(12u.toUByte(), mixed.r())
        assertEquals(34u.toUByte(), mixed.g())
        assertEquals(56u.toUByte(), mixed.b())
    }

    @Test
    fun conversionsBrightAndDebugFormat() {
        assertEquals(Color.Ansi256(Ansi256Color(7u)), Color.from(7u.toUByte()))
        assertEquals(Color.Rgb(RgbColor(1u, 2u, 3u)), Color.from(1u, 2u, 3u))
        assertEquals(Ansi256Color(9u), Ansi256Color.from(AnsiColor.BrightRed))
        assertEquals(AnsiColor.BrightRed, AnsiColor.from(9u))
        assertNull(AnsiColor.from(16u))
        assertEquals(9u.toUByte(), AnsiColor.BrightRed.toUByte())

        assertFalse(AnsiColor.Red.isBright())
        assertTrue(AnsiColor.Red.bright(true).isBright())
        assertEquals(AnsiColor.BrightRed, AnsiColor.Red.bright(true))
        assertEquals(AnsiColor.Red, AnsiColor.BrightRed.bright(false))

        assertEquals("Ansi(Red)", Color.from(AnsiColor.Red).debugString())
        assertEquals("Ansi256(Ansi256Color(42))", Color.from(42u.toUByte()).debugString())
        assertEquals("Rgb(RgbColor(12, 34, 56))", Color.from(12u, 34u, 56u).debugString())
    }
}
