import Testing
import Anstyle

@Suite("Anstyle exported behavior")
struct AnstyleExportTests {
    @Test func ansiPaletteConversion() {
        let color: ai.solace.tui.anstyle.AnsiColor? = ai.solace.tui.anstyle.AnsiColor.Companion.shared.from(index: 1)
        #expect(color == .Red)
        #expect(ai.solace.tui.anstyle.AnsiColor.Companion.shared.from(index: 16) == nil)
    }

    @Test func rgbComponents() {
        let rgb: ai.solace.tui.anstyle.RgbColor = ai.solace.tui.anstyle.RgbColor.Companion.shared.from(r: 12, g: 34, b: 56)
        #expect(rgb.r == 12)
        #expect(rgb.g == 34)
        #expect(rgb.b == 56)
        let color: ai.solace.tui.anstyle.Color = ai.solace.tui.anstyle.Color.Companion.shared.from(rgb: rgb)
        #expect(color.onDefault().toString() == "\u{1B}[38;2;12;34;56m")
    }

    @Test func styleEffects() {
        let plain: ai.solace.tui.anstyle.Style = ai.solace.tui.anstyle.Style.Companion.shared.new()
        #expect(plain.isPlain())
        let bold: ai.solace.tui.anstyle.Style = plain.bold()
        #expect(!bold.isPlain())
        #expect(!bold.getEffects().isPlain())
        #expect(bold.toString() == "\u{1B}[1m")
        #expect(plain.isPlain())
    }

    @Test func effectsIdentityConversion() {
        let effects: ai.solace.tui.anstyle.Effects = ai.solace.tui.anstyle.Effects.Companion.shared.new()
        let style: ai.solace.tui.anstyle.Style = ai.solace.tui.anstyle.Style.Companion.shared.from(effects: effects)
        #expect(style.isPlain())
        #expect(style.toString().isEmpty)
    }

    @Test func resetAndStyleDebugFormatting() {
        #expect(Anstyle.Reset.shared.toString() == "\u{1B}[0m")
        #expect(Anstyle.Reset.shared.debugString() == "Reset")

        let styled = Anstyle.AnsiColor.Red.on(background: Anstyle.AnsiColor.Blue).underline()
        #expect(styled.renderReset().renderString() == "\u{1B}[0m")
        #expect(
            styled.debugString()
                == "Style { fg: Some(Ansi(Red)), bg: Some(Ansi(Blue)), underline: None, effects: Effects(UNDERLINE) }"
        )
    }

    @Test func ansi256AndEffectsSetOperations() {
        let c256 = Anstyle.Ansi256Color.Companion.shared.from(color: .BrightGreen)
        #expect(c256.index == 10)
        #expect(Anstyle.index(c256) == 10)
        #expect(c256.intoAnsi() == .BrightGreen)
        #expect(c256.renderFg().renderString() == "\u{1B}[38;5;10m")

        let combined = Anstyle.Effects.Companion.shared.BOLD.insert(other: Anstyle.Effects.Companion.shared.ITALIC)
        #expect(combined.contains(other: Anstyle.Effects.Companion.shared.BOLD))
        #expect(combined.contains(other: Anstyle.Effects.Companion.shared.ITALIC))
        #expect(combined.render().renderString() == "\u{1B}[1m\u{1B}[3m")
        #expect(combined.toString() == "Effects(BOLD | ITALIC)")
    }

    @Test func stateTransitionAndLossyConversion() {
        let escTransition = Anstyle.parse.state.stateChange(state: .Ground, byte: 0x1B)
        #expect(escTransition.state == .Escape)
        #expect(escTransition.action == .Nop)

        let printTransition = Anstyle.parse.state.stateChange(state: .Ground, byte: 0x41)
        #expect(printTransition.action == .Print)

        let pureRed = Anstyle.RgbColor.Companion.shared.from(r: 255, g: 0, b: 0)
        #expect(Anstyle.lossy.rgbToXterm(color: pureRed).index == 196)
    }
}
