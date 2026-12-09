import Testing
import Anstyle

@Suite("Anstyle exported behavior")
struct AnstyleExportTests {
    @Test func ansiPaletteConversion() {
        let red = Ansi256Color(value: 1).intoAnsi()
        #expect(red == AnsiColor.Red.shared)
        #expect(Ansi256Color(value: 16).intoAnsi() == nil)
        #expect(AnsiColor.Red.shared.bright(yes: true) == AnsiColor.BrightRed.shared)
        #expect(AnsiColor.BrightRed.shared.isBright())
    }

    @Test func rgbComponents() {
        let rgb = RgbColor(field0: 12, field1: 34, field2: 56)
        #expect(rgb.r() == 12)
        #expect(rgb.g() == 34)
        #expect(rgb.b() == 56)
        let color = Color.Companion.shared.from(inner: rgb)
        #expect(color.onDefault().toString() == "\u{1B}[38;2;12;34;56m")
        #expect(rgb.asFgBuffer().toString().count <= Int(DISPLAY_BUFFER_CAPACITY))
    }

    @Test func styleEffects() {
        let plain = Style.Companion.shared.new()
        #expect(plain.isPlain())
        let bold = Style.Companion.shared.new().bold()
        #expect(!bold.isPlain())
        #expect(!bold.getEffects().isPlain())
        #expect(bold.toString() == "\u{1B}[1m")
        #expect(StyleDisplay(value: bold).toString() == "\u{1B}[1m")
        #expect(plain.isPlain())
    }

    @Test func effectsIdentityConversion() {
        let effects = Effects.Companion.shared.new()
        let style = Style.Companion.shared.from(effects: effects)
        #expect(style.isPlain())
        #expect(style.toString().isEmpty)
    }

    @Test func resetAndStyleFormatting() {
        let reset = Reset()
        #expect(reset.toString() == "\u{1B}[0m")
        #expect(RESET == "\u{1B}[0m")

        let styled = AnsiColor.Red.shared
            .on(background: Color.Companion.shared.from(inner: AnsiColor.Blue.shared))
            .underline()
        #expect(styled.toString() == "\u{1B}[4m\u{1B}[31m\u{1B}[44m")
        #expect(!styled.isPlain())
    }

    @Test func ansi256AndEffectsSetOperations() {
        let c256 = Ansi256Color.Companion.shared.fromAnsi(color: AnsiColor.BrightGreen.shared)
        #expect(c256.index() == 10)
        #expect(c256.intoAnsi() == AnsiColor.BrightGreen.shared)
        #expect(c256.asFgBuffer().toString() == "\u{1B}[38;5;10m")

        let combined = Effects.Companion.shared.new()
            .insert(other: Effects.Companion.shared.BOLD)
            .insert(other: Effects.Companion.shared.ITALIC)
        #expect(combined.contains(other: Effects.Companion.shared.BOLD))
        #expect(combined.contains(other: Effects.Companion.shared.ITALIC))
        #expect(EffectsDisplay(value: combined).toString() == "\u{1B}[1m\u{1B}[3m")
        #expect(METADATA.count == 12)
    }
}
