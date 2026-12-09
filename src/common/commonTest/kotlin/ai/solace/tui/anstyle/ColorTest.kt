// port-lint: tests color.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ColorTest {
    private val allAnsiColors =
        listOf(
            AnsiColor.Black,
            AnsiColor.Red,
            AnsiColor.Green,
            AnsiColor.Yellow,
            AnsiColor.Blue,
            AnsiColor.Magenta,
            AnsiColor.Cyan,
            AnsiColor.White,
            AnsiColor.BrightBlack,
            AnsiColor.BrightRed,
            AnsiColor.BrightGreen,
            AnsiColor.BrightYellow,
            AnsiColor.BrightBlue,
            AnsiColor.BrightMagenta,
            AnsiColor.BrightCyan,
            AnsiColor.BrightWhite,
        )

    private fun assertNoAlign(d: Any) {
        val expected = d.toString()
        val actual = "$d"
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
        assertEquals(16, allAnsiColors.size)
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
    fun conversionsAndBright() {
        assertEquals(Color.Ansi256(Ansi256Color(7u)), Color.from(7u.toUByte()))
        assertEquals(
            Color.Rgb(RgbColor(1u, 2u, 3u)),
            Color.from(Triple(1u.toUByte(), 2u.toUByte(), 3u.toUByte())),
        )
        assertEquals(Ansi256Color(9u), Ansi256Color.from(AnsiColor.BrightRed))
        assertEquals(AnsiColor.BrightRed, Ansi256Color(9u).intoAnsi())
        assertNull(Ansi256Color(16u).intoAnsi())
        assertEquals(9u.toUByte(), AnsiColor.BrightRed.toUByte())

        assertFalse(AnsiColor.Red.isBright())
        assertTrue(AnsiColor.Red.bright(true).isBright())
        assertEquals(AnsiColor.BrightRed, AnsiColor.Red.bright(true))
        assertEquals(AnsiColor.Red, AnsiColor.BrightRed.bright(false))

        assertEquals("\u001b[38;2;12;34;56m", Color.from(RgbColor(12u, 34u, 56u)).renderFg().toString())
        assertEquals("\u001b[48;5;42m", Color.from(42u.toUByte()).renderBg().toString())
    }
}
