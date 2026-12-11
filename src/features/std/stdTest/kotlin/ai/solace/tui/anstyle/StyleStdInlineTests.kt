// port-lint: tests style.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public class StyleStdInlineTests {
    @kotlin.test.Test
    public fun printSizeOf() {
        dbg(sizeOf<Style>(typeLayoutT = NativeHandleTypeLayout<Style>()))
        dbg(sizeOf<StyleDisplay>(typeLayoutT = NativeHandleTypeLayout<StyleDisplay>()))
    }
}
