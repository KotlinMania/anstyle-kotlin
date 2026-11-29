// port-lint: tests style.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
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
        val style = Style().bold()
        assertTrue(style.getEffects().contains(Effects.BOLD))
        assertFalse(style.isPlain())

        val plain = Style.PLAIN
        assertTrue(plain.isPlain())
        assertEquals("", plain.renderReset().toString())
    }

    @Test
    fun styleCombinations() {
        val style1 = Style.new() or Effects.BOLD
        assertTrue(style1.getEffects().contains(Effects.BOLD))

        val style2 = Style.new().bold().underline() - Effects.BOLD
        assertFalse(style2.getEffects().contains(Effects.BOLD))
        assertTrue(style2.getEffects().contains(Effects.UNDERLINE))

        val style3 = Style.new() + Effects.ITALIC
        assertTrue(style3.getEffects().contains(Effects.ITALIC))

        val style4 = Style.new() + AnsiColor.Red.toColor()
        assertEquals(AnsiColor.Red.toColor(), style4.getFgColor())
    }

    @Test
    fun styleEquality() {
        val effects = Effects.BOLD
        assertEquals(Style.new().effects(effects), effects.toStyle())
        assertTrue(Style.new().effects(effects).matches(effects))
        assertTrue(Style.new().effects(effects).eq(effects))
        assertNotEquals(Effects.UNDERLINE or effects, effects)
        assertNotEquals(RgbColor(0u, 0u, 0u).onDefault() or effects, effects.toStyle())
    }

    @Test
    fun styleRenderAlternateAndReset() {
        val style = Style().bold()
        val rendered = style.render().toString()
        assertEquals("\u001b[1m", rendered)
        assertEquals(RESET, style.renderReset().toString())
        assertEquals("\u001b[1m", buildString { style.fmt(this, alternate = false) })
        assertEquals(RESET, buildString { style.fmt(this, alternate = true) })
        assertEquals("\u001b[1m", buildString { style.writeTo(this) })
        assertEquals(RESET, buildString { style.writeResetTo(this) })

        val plain = Style.new()
        assertEquals("", plain.renderReset().toString())
        assertEquals("", buildString { plain.fmt(this, alternate = true) })
        assertEquals("", buildString { plain.writeResetTo(this) })
    }

    @Test
    fun styleColorsAndDebugStruct() {
        val style =
            Style
                .new()
                .fgColor(AnsiColor.Red.toColor())
                .bgColor(AnsiColor.Blue.toColor())
                .underlineColor(RgbColor(1u, 2u, 3u).toColor())
                .bold()

        assertEquals(AnsiColor.Red.toColor(), style.getFgColor())
        assertEquals(AnsiColor.Blue.toColor(), style.getBgColor())
        assertEquals(RgbColor(1u, 2u, 3u).toColor(), style.getUnderlineColor())
        assertEquals(
            "Style { fg: Some(Ansi(Red)), bg: Some(Ansi(Blue)), underline: Some(Rgb(RgbColor(1, 2, 3))), effects: Effects(BOLD) }",
            style.debugString(),
        )
    }

    @Test
    fun styleBitorAssignMutatesReceiverAndRetainedAlias() {
        val style = Style.new()
        val alias = style
        val returned = style.bitorAssign(Effects.BOLD)

        assertSame(style, alias)
        assertSame(style, returned)
        assertEquals(Effects.BOLD, style.getEffects())
        assertEquals(Effects.BOLD, alias.getEffects())
    }

    @Test
    fun styleSubAssignMutatesReceiverAndRetainedAlias() {
        val style = Style.new().bold().underline()
        val alias = style
        val returned = style.subAssign(Effects.BOLD)

        assertSame(style, alias)
        assertSame(style, returned)
        assertEquals(Effects.UNDERLINE, style.getEffects())
        assertEquals(Effects.UNDERLINE, alias.getEffects())
    }

    @Test
    fun styleFromAndInputBoundarySnapshot() {
        val effects = Effects.BOLD
        val style = Style(effects = effects)
        effects.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, style.getEffects())

        val effects2 = Effects.BOLD
        val styleFrom = Style.from(effects2)
        effects2.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, styleFrom.getEffects())
    }

    @Test
    fun styleGetEffectsOutputSnapshot() {
        val style = Style().bold()
        val retrieved = style.getEffects()
        retrieved.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, style.getEffects())
    }

    @Test
    fun styleCopyAndCloneDeepCopy() {
        val style = Style().bold()
        val copy = style.copy()
        val cloned = style.clone()
        style.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, copy.getEffects())
        assertEquals(Effects.BOLD, cloned.getEffects())
        assertEquals(Effects.BOLD or Effects.UNDERLINE, style.getEffects())
    }

    @Test
    fun savedStyleDisplaySnapshot() {
        val style = Style().bold()
        val display = style.render()
        val before = display.toString()
        style.bitorAssign(Effects.UNDERLINE)
        val after = display.toString()

        assertEquals(before, after)
        assertEquals("\u001b[1m", after)
    }

    @Test
    fun retainedAliasStillMutates() {
        val s1 = Style.new().bold()
        val s2 = s1
        s1.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD or Effects.UNDERLINE, s2.getEffects())
        assertSame(s1, s2)
    }
}
