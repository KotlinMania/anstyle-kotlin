// port-lint: tests tests/testsuite.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals

class TestSuite {
    @Test
    fun noLeadingZero() {
        val actual =
            buildString {
                for (c in AnsiColor.entries) {
                    val style = Ansi256Color.fromAnsi(c).onDefault()
                    style.fmt(this, alternate = false)
                    style.fmtDebug(this)
                    style.fmt(this, alternate = true)
                    appendLine()
                }
            }

        val expected =
            buildString {
                for (i in 0..15) {
                    appendLine(
                        "\u001b[38;5;${i}mStyle { fg: Some(Ansi256(Ansi256Color($i))), bg: None, underline: None, effects: Effects() }\u001b[0m",
                    )
                }
            }

        assertEquals(expected, actual)
    }
}
