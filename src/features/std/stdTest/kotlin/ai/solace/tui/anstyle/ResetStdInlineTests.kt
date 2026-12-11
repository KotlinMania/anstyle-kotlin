// port-lint: tests reset.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public class ResetStdInlineTests {
    @kotlin.test.Test
    public fun printSizeOf() {
        dbg(sizeOf<Reset>(typeLayoutT = NativeHandleTypeLayout<Reset>()))
    }

    @kotlin.test.Test
    public fun noAlign() {
        fun assertNoAlign(d: Any) {
            val expected = RustAllocString.from("$d")
            val actual = RustAllocString.from("$d")
            check(expected == actual)
        }
        assertNoAlign(Reset())
        assertNoAlign(Reset().render())
    }
}
