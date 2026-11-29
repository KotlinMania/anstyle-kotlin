package ai.solace.tui.anstyle.lossy

import ai.solace.tui.anstyle.Ansi256Color
import ai.solace.tui.anstyle.AnsiColor
import ai.solace.tui.anstyle.Color
import ai.solace.tui.anstyle.RgbColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LossyTest {
    @Test
    fun ansiAndPaletteRoundTrips() {
        for (ansi in AnsiColor.entries) {
            val rgb = ansiToRgb(ansi, Palette.VGA)
            assertEquals(ansi, rgbToAnsi(rgb, Palette.VGA))
            assertEquals(Ansi256Color.fromAnsi(ansi), colorToXterm(Color.Ansi(ansi)))
            assertEquals(ansi, xtermToAnsi(Ansi256Color.fromAnsi(ansi), Palette.VGA))
        }
        assertNull(Palette.VGA.getByIndex(16u))
    }

    @Test
    fun rgbAndXtermCubeConversions() {
        val pureRed = RgbColor(255u, 0u, 0u)
        val xtermRed = rgbToXterm(pureRed)
        assertEquals(Ansi256Color(196u), xtermRed)
        assertEquals(pureRed, xtermToRgb(xtermRed))
        assertEquals(pureRed, colorToRgb(Color.Rgb(pureRed)))
        assertEquals(AnsiColor.Red, colorToAnsi(Color.Rgb(pureRed), Palette.WIN10_CONSOLE))
        assertEquals(AnsiColor.BrightRed, colorToAnsi(Color.Rgb(RgbColor(231u, 72u, 86u)), Palette.WIN10_CONSOLE))
    }
}
