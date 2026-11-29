// port-lint: tests effect.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class EffectsTest {
    private fun assertNoAlign(d: Displayable) {
        val expected = d.toString()
        val actual = buildString { d.formatTo(this) }
        assertEquals(expected, actual)
        assertFalse(actual.endsWith(" "))
    }

    @Test
    fun printSizeOf() {
        // Honest Rust semantic note: core::mem::size_of inspects stack layout in bytes,
        // whereas Kotlin objects use managed runtime layout; verify bitmask invariants instead.
        assertEquals(12, METADATA.size)
        assertEquals(0u.toUShort(), Effects.PLAIN.bits)
    }

    @Test
    fun noAlign() {
        assertNoAlign(Effects.BOLD.render())
    }

    @Test
    fun debugFormat() {
        val effects = Effects.PLAIN
        assertEquals("Effects()", effects.toString())
        assertEquals("Effects()", effects.debugString())

        val effects2 = Effects.BOLD or Effects.UNDERLINE
        assertEquals("Effects(BOLD | UNDERLINE)", effects2.toString())
        assertEquals("Effects(BOLD | UNDERLINE)", effects2.debugString())
    }

    @Test
    fun effectsBitorAssignMutatesReceiverAndRetainedAlias() {
        val effects = Effects.BOLD
        val alias = effects
        val returned = effects.bitorAssign(Effects.UNDERLINE)

        assertSame(effects, alias)
        assertSame(effects, returned)
        assertEquals(Effects.BOLD or Effects.UNDERLINE, effects)
        assertEquals(Effects.BOLD or Effects.UNDERLINE, alias)
    }

    @Test
    fun effectsSubAssignMutatesReceiverAndRetainedAlias() {
        val effects = Effects.BOLD or Effects.UNDERLINE
        val alias = effects
        val returned = effects.subAssign(Effects.BOLD)

        assertSame(effects, alias)
        assertSame(effects, returned)
        assertEquals(Effects.UNDERLINE, effects)
        assertEquals(Effects.UNDERLINE, alias)
    }

    @Test
    fun effectsDebugFmtVersusRenderEmpty() {
        val effects = Effects.PLAIN
        val debugStr = buildString { effects.fmt(this) }
        val renderStr = buildString { effects.render().formatTo(this) }
        val displayFmtStr = buildString { EffectsDisplay(effects).fmt(this) }

        assertEquals("Effects()", debugStr)
        assertEquals("", renderStr)
        assertEquals("", displayFmtStr)
        assertEquals(debugStr, effects.toString())
    }

    @Test
    fun effectsDebugFmtVersusRenderNonEmpty() {
        val effects = Effects.BOLD or Effects.UNDERLINE
        val debugStr = buildString { effects.fmt(this) }
        val renderStr = buildString { effects.render().formatTo(this) }
        val displayFmtStr = buildString { EffectsDisplay(effects).fmt(this) }

        assertEquals("Effects(BOLD | UNDERLINE)", debugStr)
        assertEquals("\u001b[1m\u001b[4m", renderStr)
        assertEquals("\u001b[1m\u001b[4m", displayFmtStr)
        assertEquals(debugStr, effects.toString())
    }

    @Test
    fun effectsFromCopiesValueSnapshot() {
        val original = Effects.BOLD
        val fromCopy = Effects.from(original)
        original.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, fromCopy)
        assertEquals(Effects.BOLD or Effects.UNDERLINE, original)
    }

    @Test
    fun effectsCopyAndCloneIndependent() {
        val original = Effects.BOLD
        val copy = original.copy()
        val cloned = original.clone()
        original.bitorAssign(Effects.UNDERLINE)

        assertEquals(Effects.BOLD, copy)
        assertEquals(Effects.BOLD, cloned)
        assertEquals(Effects.BOLD or Effects.UNDERLINE, original)
    }

    @Test
    fun effectsSetClearAndDefault() {
        val enabled = Effects.default().set(Effects.CURLY_UNDERLINE, true)
        assertTrue(enabled.contains(Effects.CURLY_UNDERLINE))
        val disabled = enabled.set(Effects.CURLY_UNDERLINE, false)
        assertTrue(disabled.isPlain())
        assertTrue((Effects.BOLD or Effects.INVERT).clear().isPlain())
    }

    @Test
    fun effectsSavedIteratorSnapshot() {
        val effects = Effects.BOLD
        val iter = effects.iter()
        effects.bitorAssign(Effects.UNDERLINE)

        val iterated = mutableListOf<Effects>()
        while (iter.hasNext()) {
            iterated.add(iter.next())
        }
        assertEquals(1, iterated.size)
        assertEquals(Effects.BOLD, iterated[0])
    }

    @Test
    fun effectsSavedRenderSnapshot() {
        val effects = Effects.BOLD
        val display = effects.render()
        val before = display.toString()
        effects.bitorAssign(Effects.UNDERLINE)
        val after = display.toString()

        assertEquals(before, after)
        assertEquals("\u001b[1m", after)
    }
}
