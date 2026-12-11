// port-lint: tests effect.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public class EffectStdInlineTests {
    @kotlin.test.Test
    public fun printSizeOf() {
        dbg(sizeOf<Effects>(typeLayoutT = NativeHandleTypeLayout<Effects>()))
        dbg(sizeOf<EffectsDisplay>(typeLayoutT = NativeHandleTypeLayout<EffectsDisplay>()))
    }

    @kotlin.test.Test
    public fun noAlign() {
        fun assertNoAlign(d: Any) {
            val expected = RustAllocString.from("$d")
            val actual = RustAllocString.from("$d")
            check(expected == actual)
        }
        assertNoAlign(Effects.BOLD.render())
    }
}
