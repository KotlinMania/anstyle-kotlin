// port-lint: tests effect.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EffectsTest {
    private fun assertNoAlign(d: Any) {
        val expected = d.toString()
        val actual = "$d"
        assertEquals(expected, actual)
        assertFalse(actual.endsWith(" "))
    }

    @Test
    fun printSizeOf() {
        // Honest Rust semantic note: core::mem::size_of inspects stack layout in bytes,
        // whereas Kotlin objects use managed runtime layout; verify bitmask invariants instead.
        assertEquals(12, METADATA.size)
        assertEquals(0u.toUShort(), Effects.PLAIN.value)
    }

    @Test
    fun noAlign() {
        assertNoAlign(Effects.BOLD.render())
    }

    @Test
    fun debugFormat() {
        val plain = Effects.new()
        assertEquals("Effects()", buildString { plain.fmt(this) })

        val combined = Effects.new().insert(Effects.BOLD).insert(Effects.UNDERLINE)
        assertEquals("Effects(BOLD | UNDERLINE)", buildString { combined.fmt(this) })
    }

    @Test
    fun effectsBitorAndSubAssign() {
        val effects = Effects.BOLD.clone()
        effects.bitorAssign(Effects.UNDERLINE)
        assertTrue(effects.contains(Effects.BOLD))
        assertTrue(effects.contains(Effects.UNDERLINE))
        assertEquals("Effects(BOLD | UNDERLINE)", buildString { effects.fmt(this) })

        effects.subAssign(Effects.BOLD)
        assertFalse(effects.contains(Effects.BOLD))
        assertTrue(effects.contains(Effects.UNDERLINE))
        assertEquals(Effects.UNDERLINE, effects)
    }

    @Test
    fun effectsDebugFmtVersusRender() {
        val plain = Effects.new()
        assertEquals("Effects()", buildString { plain.fmt(this) })
        assertEquals("", plain.render().toString())
        assertEquals("", EffectsDisplay(plain).toString())

        val combined = Effects.new().insert(Effects.BOLD).insert(Effects.UNDERLINE)
        assertEquals("Effects(BOLD | UNDERLINE)", buildString { combined.fmt(this) })
        assertEquals("\u001b[1m\u001b[4m", combined.render().toString())
        assertEquals("\u001b[1m\u001b[4m", EffectsDisplay(combined).toString())
    }

    @Test
    fun effectsCloneIndependent() {
        val original = Effects.BOLD.clone()
        val cloned = original.clone()
        original.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, cloned)
        assertTrue(original.contains(Effects.UNDERLINE))
    }

    @Test
    fun effectsSetClearAndDefault() {
        val enabled = Effects.default().set(Effects.CURLY_UNDERLINE, true)
        assertTrue(enabled.contains(Effects.CURLY_UNDERLINE))
        val disabled = enabled.set(Effects.CURLY_UNDERLINE, false)
        assertTrue(disabled.isPlain())
        val cleared =
            Effects
                .new()
                .insert(Effects.BOLD)
                .insert(Effects.INVERT)
                .clear()
        assertTrue(cleared.isPlain())
    }

    @Test
    fun effectsIter() {
        val effects = Effects.new().insert(Effects.BOLD).insert(Effects.ITALIC)
        val iterated = mutableListOf<Effects>()
        val iter = effects.iter()
        while (true) {
            val next = iter.next() ?: break
            iterated.add(next)
        }
        assertEquals(listOf(Effects.BOLD, Effects.ITALIC), iterated)
    }
}
