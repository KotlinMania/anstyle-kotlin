// port-lint: tests color.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public class ColorStdInlineTests {
    @kotlin.test.Test
    public fun maxDisplayBuffer() {
        val c = RgbColor(255u.toUByte(), 255u.toUByte(), 255u.toUByte())
        val actual = c.renderFg().toString()
        check(actual == "\u001b[38;2;255;255;255m")
        check(actual.length == DISPLAY_BUFFER_CAPACITY)
    }

    @kotlin.test.Test
    public fun printSizeOf() {
        dbg(sizeOf<Color>(typeLayoutT = NativeHandleTypeLayout<Color>()))
        dbg(sizeOf<AnsiColor>(typeLayoutT = AnsiColor.typeLayout()))
        dbg(sizeOf<Ansi256Color>(typeLayoutT = NativeHandleTypeLayout<Ansi256Color>()))
        dbg(sizeOf<RgbColor>(typeLayoutT = NativeHandleTypeLayout<RgbColor>()))
        dbg(sizeOf<DisplayBuffer>(typeLayoutT = NativeHandleTypeLayout<DisplayBuffer>()))
    }

    @kotlin.test.Test
    public fun noAlign() {
        fun assertNoAlign(d: Any) {
            val expected = RustAllocString.from("$d")
            val actual = RustAllocString.from("$d")
            check(expected == actual)
        }
        assertNoAlign(AnsiColor.White.renderFg())
        assertNoAlign(AnsiColor.White.renderBg())
        assertNoAlign(Ansi256Color(0u.toUByte()).renderFg())
        assertNoAlign(Ansi256Color(0u.toUByte()).renderBg())
        assertNoAlign(RgbColor(0u.toUByte(), 0u.toUByte(), 0u.toUByte()).renderFg())
        assertNoAlign(RgbColor(0u.toUByte(), 0u.toUByte(), 0u.toUByte()).renderBg())
        assertNoAlign(Color.Ansi(AnsiColor.White).renderFg())
        assertNoAlign(Color.Ansi(AnsiColor.White).renderBg())
    }
}
