// port-lint: tests style.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class StyleTest {
    @Test
    fun printSizeOf() {
        // Honest Rust semantic note: core::mem::size_of inspects stack layout in bytes,
        // whereas Kotlin objects use managed runtime layout; verify default plain state instead.
        assertTrue(Style.default().isPlain())
        assertEquals("", StyleDisplay(Style.default()).toString())
    }

    @Test
    fun basicUsage() {
        val style = Style.new().bold()
        assertTrue(style.getEffects().contains(Effects.BOLD))
        assertFalse(style.isPlain())

        val plain = Style.new()
        assertTrue(plain.isPlain())
        assertEquals("", plain.renderReset().toString())
    }

    @Test
    fun styleCombinations() {
        val style1 = Style.new().bitor(Effects.BOLD)
        assertTrue(style1.getEffects().contains(Effects.BOLD))

        val style2 = Style.new().bold().underline() - Effects.BOLD
        assertFalse(style2.getEffects().contains(Effects.BOLD))
        assertTrue(style2.getEffects().contains(Effects.UNDERLINE))
    }

    @Test
    fun styleEquality() {
        val effects = Effects.BOLD.clone()
        assertEquals(Style.new().effects(effects), Style.from(effects))
        assertTrue(Style.new().effects(effects).eq(effects))
        assertEquals<Any>(Style.new().effects(effects), effects)
        assertNotEquals<Any>(
            Style.new().effects(Effects.new().insert(Effects.UNDERLINE).insert(Effects.BOLD)),
            effects,
        )
        assertNotEquals(
            RgbColor(0u, 0u, 0u).onDefault().bitor(Effects.BOLD),
            Style.from(Effects.BOLD.clone()),
        )
    }

    @Test
    fun styleRenderAndReset() {
        val style = Style.new().bold()
        assertEquals("\u001b[1m", style.render().toString())
        assertEquals("\u001b[1m", style.toString())
        assertEquals(RESET, style.renderReset().toString())
        assertEquals("\u001b[1m", buildString { style.fmtTo(this) })

        val plain = Style.new()
        assertEquals("", plain.render().toString())
        assertEquals("", plain.renderReset().toString())
    }

    @Test
    fun styleColors() {
        val style =
            Style
                .new()
                .fgColor(Color.from(AnsiColor.Red))
                .bgColor(Color.from(AnsiColor.Blue))
                .underlineColor(Color.from(RgbColor(1u, 2u, 3u)))
                .bold()

        assertEquals(Color.from(AnsiColor.Red), style.getFgColor())
        assertEquals(Color.from(AnsiColor.Blue), style.getBgColor())
        assertEquals(Color.from(RgbColor(1u, 2u, 3u)), style.getUnderlineColor())
        assertEquals("\u001b[1m\u001b[31m\u001b[44m\u001b[58;2;1;2;3m", style.toString())
    }

    @Test
    fun styleBitorAndSubAssign() {
        val style = Style.new()
        style.bitorAssign(Effects.BOLD)
        assertEquals(Effects.BOLD, style.getEffects())

        style.bitorAssign(Effects.UNDERLINE)
        style.subAssign(Effects.BOLD)
        assertEquals(Effects.UNDERLINE, style.getEffects())
    }
}
