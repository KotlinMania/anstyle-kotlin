// port-lint: tests style.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public class StyleStdInlineTests {
    @kotlin.test.Test
    public fun printSizeOf() {
        dbg(sizeOf<Style>(typeLayoutT = UnresolvedTypeLayout<Style>()))
        dbg(sizeOf<StyleDisplay>(typeLayoutT = UnresolvedTypeLayout<StyleDisplay>()))
    }
}
