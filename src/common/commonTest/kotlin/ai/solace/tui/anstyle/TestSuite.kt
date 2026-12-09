// port-lint: tests tests/testsuite.rs
package ai.solace.tui.anstyle

import kotlin.test.Test
import kotlin.test.assertEquals

class TestSuite {
    @Test
    fun noLeadingZero() {
        val ansiColors =
            listOf(
                AnsiColor.Black,
                AnsiColor.Red,
                AnsiColor.Green,
                AnsiColor.Yellow,
                AnsiColor.Blue,
                AnsiColor.Magenta,
                AnsiColor.Cyan,
                AnsiColor.White,
                AnsiColor.BrightBlack,
                AnsiColor.BrightRed,
                AnsiColor.BrightGreen,
                AnsiColor.BrightYellow,
                AnsiColor.BrightBlue,
                AnsiColor.BrightMagenta,
                AnsiColor.BrightCyan,
                AnsiColor.BrightWhite,
            )

        val actual =
            buildString {
                for (c in ansiColors) {
                    val style = Ansi256Color.fromAnsi(c).onDefault()
                    style.fmtTo(this)
                    append(style.renderReset().toString())
                    appendLine()
                }
            }

        val expected =
            buildString {
                for (i in 0..15) {
                    appendLine("\u001b[38;5;${i}m\u001b[0m")
                }
            }

        assertEquals(expected, actual)
    }
}
