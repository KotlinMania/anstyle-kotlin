// port-lint: source color.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.io.error.Error
import io.github.kotlinmania.rustlang.core.io.write.Write
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.str.fromUtf8Unchecked

/**
 * Any ANSI color code scheme
 */
public sealed class Color {
    /**
     * Available 4-bit ANSI color palette codes
     *
     * The user's terminal defines the meaning of the each palette code.
     */
    public data class Ansi(
        public var value: AnsiColor,
    ) : Color()

    /**
     * 256 (8-bit) color support
     *
     * - `0 .. 16` are [AnsiColor] palette codes
     * - `0 .. 232` map to [RgbColor] color values
     * - `232 ..` map to [RgbColor] gray-scale values
     */
    public data class Ansi256(
        public var value: Ansi256Color,
    ) : Color()

    /**
     * 24-bit ANSI RGB color codes
     */
    public data class Rgb(
        public var value: RgbColor,
    ) : Color()

    public fun rustEquals(other: Color): Boolean = this == other

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun on(background: Color): Style = Style.new().fgColor(this).bgColor(background)

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun onDefault(): Style = Style.new().fgColor(this)

    /**
     * Render the ANSI code for a foreground color
     */
    public open fun renderFg(): Any =
        when (this) {
            is Color.Ansi -> {
                val (color) = this
                color.asFgBuffer()
            }
            is Color.Ansi256 -> {
                val (color1) = this
                color1.asFgBuffer()
            }
            is Color.Rgb -> {
                val (color2) = this
                color2.asFgBuffer()
            }
        }

    public open fun writeFgTo(write: Write<*>): Result<Unit, Error> {
        val buffer =
            when (this) {
                is Color.Ansi -> {
                    val (color) = this
                    color.asFgBuffer()
                }
                is Color.Ansi256 -> {
                    val (color1) = this
                    color1.asFgBuffer()
                }
                is Color.Rgb -> {
                    val (color2) = this
                    color2.asFgBuffer()
                }
            }
        return buffer.writeTo(write)
    }

    /**
     * Render the ANSI code for a background color
     */
    public open fun renderBg(): Any =
        when (this) {
            is Color.Ansi -> {
                val (color) = this
                color.asBgBuffer()
            }
            is Color.Ansi256 -> {
                val (color1) = this
                color1.asBgBuffer()
            }
            is Color.Rgb -> {
                val (color2) = this
                color2.asBgBuffer()
            }
        }

    public open fun writeBgTo(write: Write<*>): Result<Unit, Error> {
        val buffer =
            when (this) {
                is Color.Ansi -> {
                    val (color) = this
                    color.asBgBuffer()
                }
                is Color.Ansi256 -> {
                    val (color1) = this
                    color1.asBgBuffer()
                }
                is Color.Rgb -> {
                    val (color2) = this
                    color2.asBgBuffer()
                }
            }
        return buffer.writeTo(write)
    }

    public open fun renderUnderline(): Any =
        when (this) {
            is Color.Ansi -> {
                val (color) = this
                color.asUnderlineBuffer()
            }
            is Color.Ansi256 -> {
                val (color1) = this
                color1.asUnderlineBuffer()
            }
            is Color.Rgb -> {
                val (color2) = this
                color2.asUnderlineBuffer()
            }
        }

    public open fun writeUnderlineTo(write: Write<*>): Result<Unit, Error> {
        val buffer =
            when (this) {
                is Color.Ansi -> {
                    val (color) = this
                    color.asUnderlineBuffer()
                }
                is Color.Ansi256 -> {
                    val (color1) = this
                    color1.asUnderlineBuffer()
                }
                is Color.Rgb -> {
                    val (color2) = this
                    color2.asUnderlineBuffer()
                }
            }
        return buffer.writeTo(write)
    }

    public companion object {
        public fun from(inner: AnsiColor): Color = Color.Ansi(inner)

        public fun from(inner: Ansi256Color): Color = Color.Ansi256(inner)

        public fun from(inner: RgbColor): Color = Color.Rgb(inner)

        public fun from(inner: UByte): Color = Color.Ansi256(Ansi256Color.from(inner))

        public fun from(inner: Triple<UByte, UByte, UByte>): Color = Color.Rgb(RgbColor.from(inner))
    }
}

/**
 * Available 4-bit ANSI color palette codes
 *
 * The user's terminal defines the meaning of the each palette code.
 */
public sealed class AnsiColor(
    public val value: UByte,
) {
    /**
     * Black: #0 (foreground code `30`, background code `40`).
     */
    public data object Black : AnsiColor(0u)

    /**
     * Red: #1 (foreground code `31`, background code `41`).
     */
    public data object Red : AnsiColor((Black.value + 1u).toUByte())

    /**
     * Green: #2 (foreground code `32`, background code `42`).
     */
    public data object Green : AnsiColor((Red.value + 1u).toUByte())

    /**
     * Yellow: #3 (foreground code `33`, background code `43`).
     */
    public data object Yellow : AnsiColor((Green.value + 1u).toUByte())

    /**
     * Blue: #4 (foreground code `34`, background code `44`).
     */
    public data object Blue : AnsiColor((Yellow.value + 1u).toUByte())

    /**
     * Magenta: #5 (foreground code `35`, background code `45`).
     */
    public data object Magenta : AnsiColor((Blue.value + 1u).toUByte())

    /**
     * Cyan: #6 (foreground code `36`, background code `46`).
     */
    public data object Cyan : AnsiColor((Magenta.value + 1u).toUByte())

    /**
     * White: #7 (foreground code `37`, background code `47`).
     */
    public data object White : AnsiColor((Cyan.value + 1u).toUByte())

    /**
     * Bright black: #0 (foreground code `90`, background code `100`).
     */
    public data object BrightBlack : AnsiColor((White.value + 1u).toUByte())

    /**
     * Bright red: #1 (foreground code `91`, background code `101`).
     */
    public data object BrightRed : AnsiColor((BrightBlack.value + 1u).toUByte())

    /**
     * Bright green: #2 (foreground code `92`, background code `102`).
     */
    public data object BrightGreen : AnsiColor((BrightRed.value + 1u).toUByte())

    /**
     * Bright yellow: #3 (foreground code `93`, background code `103`).
     */
    public data object BrightYellow : AnsiColor((BrightGreen.value + 1u).toUByte())

    /**
     * Bright blue: #4 (foreground code `94`, background code `104`).
     */
    public data object BrightBlue : AnsiColor((BrightYellow.value + 1u).toUByte())

    /**
     * Bright magenta: #5 (foreground code `95`, background code `105`).
     */
    public data object BrightMagenta : AnsiColor((BrightBlue.value + 1u).toUByte())

    /**
     * Bright cyan: #6 (foreground code `96`, background code `106`).
     */
    public data object BrightCyan : AnsiColor((BrightMagenta.value + 1u).toUByte())

    /**
     * Bright white: #7 (foreground code `97`, background code `107`).
     */
    public data object BrightWhite : AnsiColor((BrightCyan.value + 1u).toUByte())

    public fun rustEquals(other: AnsiColor): Boolean = this == other

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value.toInt()

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun on(background: Color): Style = Style.new().fgColor(Color.from(this)).bgColor(background)

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun onDefault(): Style = Style.new().fgColor(Color.Ansi(this))

    /**
     * Render the ANSI code for a foreground color
     */
    public open fun renderFg(): Any = NullFormatter(this.asFgStr())

    public open fun asFgStr(): String =
        when (this) {
            AnsiColor.Black -> "\u001b[30m"
            AnsiColor.Red -> "\u001b[31m"
            AnsiColor.Green -> "\u001b[32m"
            AnsiColor.Yellow -> "\u001b[33m"
            AnsiColor.Blue -> "\u001b[34m"
            AnsiColor.Magenta -> "\u001b[35m"
            AnsiColor.Cyan -> "\u001b[36m"
            AnsiColor.White -> "\u001b[37m"
            AnsiColor.BrightBlack -> "\u001b[90m"
            AnsiColor.BrightRed -> "\u001b[91m"
            AnsiColor.BrightGreen -> "\u001b[92m"
            AnsiColor.BrightYellow -> "\u001b[93m"
            AnsiColor.BrightBlue -> "\u001b[94m"
            AnsiColor.BrightMagenta -> "\u001b[95m"
            AnsiColor.BrightCyan -> "\u001b[96m"
            AnsiColor.BrightWhite -> "\u001b[97m"
        }

    public open fun asFgBuffer(): DisplayBuffer = DisplayBuffer.default().writeStr(this.asFgStr())

    /**
     * Render the ANSI code for a background color
     */
    public open fun renderBg(): Any = NullFormatter(this.asBgStr())

    public open fun asBgStr(): String =
        when (this) {
            AnsiColor.Black -> "\u001b[40m"
            AnsiColor.Red -> "\u001b[41m"
            AnsiColor.Green -> "\u001b[42m"
            AnsiColor.Yellow -> "\u001b[43m"
            AnsiColor.Blue -> "\u001b[44m"
            AnsiColor.Magenta -> "\u001b[45m"
            AnsiColor.Cyan -> "\u001b[46m"
            AnsiColor.White -> "\u001b[47m"
            AnsiColor.BrightBlack -> "\u001b[100m"
            AnsiColor.BrightRed -> "\u001b[101m"
            AnsiColor.BrightGreen -> "\u001b[102m"
            AnsiColor.BrightYellow -> "\u001b[103m"
            AnsiColor.BrightBlue -> "\u001b[104m"
            AnsiColor.BrightMagenta -> "\u001b[105m"
            AnsiColor.BrightCyan -> "\u001b[106m"
            AnsiColor.BrightWhite -> "\u001b[107m"
        }

    public open fun asBgBuffer(): DisplayBuffer = DisplayBuffer.default().writeStr(this.asBgStr())

    public open fun asUnderlineBuffer(): DisplayBuffer {
        // No per-color codes; must delegate to `Ansi256Color`
        return Ansi256Color.from(this).asUnderlineBuffer()
    }

    /**
     * Change the color to/from bright
     */
    public open fun bright(yes: Boolean): AnsiColor =
        if (yes) {
            when (this) {
                AnsiColor.Black -> AnsiColor.BrightBlack
                AnsiColor.Red -> AnsiColor.BrightRed
                AnsiColor.Green -> AnsiColor.BrightGreen
                AnsiColor.Yellow -> AnsiColor.BrightYellow
                AnsiColor.Blue -> AnsiColor.BrightBlue
                AnsiColor.Magenta -> AnsiColor.BrightMagenta
                AnsiColor.Cyan -> AnsiColor.BrightCyan
                AnsiColor.White -> AnsiColor.BrightWhite
                AnsiColor.BrightBlack -> this
                AnsiColor.BrightRed -> this
                AnsiColor.BrightGreen -> this
                AnsiColor.BrightYellow -> this
                AnsiColor.BrightBlue -> this
                AnsiColor.BrightMagenta -> this
                AnsiColor.BrightCyan -> this
                AnsiColor.BrightWhite -> this
            }
        } else {
            when (this) {
                AnsiColor.Black -> this
                AnsiColor.Red -> this
                AnsiColor.Green -> this
                AnsiColor.Yellow -> this
                AnsiColor.Blue -> this
                AnsiColor.Magenta -> this
                AnsiColor.Cyan -> this
                AnsiColor.White -> this
                AnsiColor.BrightBlack -> AnsiColor.Black
                AnsiColor.BrightRed -> AnsiColor.Red
                AnsiColor.BrightGreen -> AnsiColor.Green
                AnsiColor.BrightYellow -> AnsiColor.Yellow
                AnsiColor.BrightBlue -> AnsiColor.Blue
                AnsiColor.BrightMagenta -> AnsiColor.Magenta
                AnsiColor.BrightCyan -> AnsiColor.Cyan
                AnsiColor.BrightWhite -> AnsiColor.White
            }
        }

    /**
     * Report whether the color is bright
     */
    public open fun isBright(): Boolean =
        when (this) {
            AnsiColor.Black -> false
            AnsiColor.Red -> false
            AnsiColor.Green -> false
            AnsiColor.Yellow -> false
            AnsiColor.Blue -> false
            AnsiColor.Magenta -> false
            AnsiColor.Cyan -> false
            AnsiColor.White -> false
            AnsiColor.BrightBlack -> true
            AnsiColor.BrightRed -> true
            AnsiColor.BrightGreen -> true
            AnsiColor.BrightYellow -> true
            AnsiColor.BrightBlue -> true
            AnsiColor.BrightMagenta -> true
            AnsiColor.BrightCyan -> true
            AnsiColor.BrightWhite -> true
        }

    public companion object {
        public fun typeLayout(): TypeLayout<AnsiColor> =
            TransparentTypeLayout<AnsiColor, UByte>(PrimitiveLayouts.U8, { discriminant ->
                when (discriminant) {
                    AnsiColor.Black.value -> AnsiColor.Black
                    AnsiColor.Red.value -> AnsiColor.Red
                    AnsiColor.Green.value -> AnsiColor.Green
                    AnsiColor.Yellow.value -> AnsiColor.Yellow
                    AnsiColor.Blue.value -> AnsiColor.Blue
                    AnsiColor.Magenta.value -> AnsiColor.Magenta
                    AnsiColor.Cyan.value -> AnsiColor.Cyan
                    AnsiColor.White.value -> AnsiColor.White
                    AnsiColor.BrightBlack.value -> AnsiColor.BrightBlack
                    AnsiColor.BrightRed.value -> AnsiColor.BrightRed
                    AnsiColor.BrightGreen.value -> AnsiColor.BrightGreen
                    AnsiColor.BrightYellow.value -> AnsiColor.BrightYellow
                    AnsiColor.BrightBlue.value -> AnsiColor.BrightBlue
                    AnsiColor.BrightMagenta.value -> AnsiColor.BrightMagenta
                    AnsiColor.BrightCyan.value -> AnsiColor.BrightCyan
                    AnsiColor.BrightWhite.value -> AnsiColor.BrightWhite
                    else -> throw IllegalArgumentException("Invalid AnsiColor discriminant: " + discriminant)
                }
            }, { it.value })
    }
}

/**
 * 256 (8-bit) color support
 *
 * - `0 .. 16` are [AnsiColor] palette codes
 * - `0 .. 232` map to [RgbColor] color values
 * - `232 ..` map to [RgbColor] gray-scale values
 */
public open class Ansi256Color(
    public var value: UByte,
) {
    public var field0: UByte
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Ansi256Color = Ansi256Color(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Ansi256Color) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = "Ansi256Color(value=$value)"

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun on(background: Color): Style = Style.new().fgColor(Color.from(this)).bgColor(background)

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun onDefault(): Style = Style.new().fgColor(Color.Ansi256(this))

    /**
     * Get the raw value
     */
    public open fun index(): UByte = this.value

    /**
     * Convert to [AnsiColor] when there is a 1:1 mapping
     */
    public open fun intoAnsi(): AnsiColor? =
        when (this.index()) {
            0u.toUByte() -> AnsiColor.Black
            1u.toUByte() -> AnsiColor.Red
            2u.toUByte() -> AnsiColor.Green
            3u.toUByte() -> AnsiColor.Yellow
            4u.toUByte() -> AnsiColor.Blue
            5u.toUByte() -> AnsiColor.Magenta
            6u.toUByte() -> AnsiColor.Cyan
            7u.toUByte() -> AnsiColor.White
            8u.toUByte() -> AnsiColor.BrightBlack
            9u.toUByte() -> AnsiColor.BrightRed
            10u.toUByte() -> AnsiColor.BrightGreen
            11u.toUByte() -> AnsiColor.BrightYellow
            12u.toUByte() -> AnsiColor.BrightBlue
            13u.toUByte() -> AnsiColor.BrightMagenta
            14u.toUByte() -> AnsiColor.BrightCyan
            15u.toUByte() -> AnsiColor.BrightWhite
            else -> null
        }

    /**
     * Render the ANSI code for a foreground color
     */
    public open fun renderFg(): Any = this.asFgBuffer()

    public open fun asFgBuffer(): DisplayBuffer =
        DisplayBuffer
            .default()
            .writeStr("\u001b[38;5;")
            .writeCode(this.index())
            .writeStr("m")

    /**
     * Render the ANSI code for a background color
     */
    public open fun renderBg(): Any = this.asBgBuffer()

    public open fun asBgBuffer(): DisplayBuffer =
        DisplayBuffer
            .default()
            .writeStr("\u001b[48;5;")
            .writeCode(this.index())
            .writeStr("m")

    public open fun asUnderlineBuffer(): DisplayBuffer =
        DisplayBuffer
            .default()
            .writeStr("\u001b[58;5;")
            .writeCode(this.index())
            .writeStr("m")

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Ansi256Color> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Ansi256Color",
                    fields =
                        listOf(
                            FieldSpec("value", 1L, 1L),
                        ),
                    repr = ReprKind.TRANSPARENT,
                ),
                { addr ->
                    Ansi256Color(
                        (PrimitiveLayouts.U8).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U8).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Ansi256Color> = TYPE_LAYOUT

        /**
         * Losslessly convert from [AnsiColor]
         */
        public fun fromAnsi(color: AnsiColor): Ansi256Color =
            when (color) {
                AnsiColor.Black -> Ansi256Color(0u.toUByte())
                AnsiColor.Red -> Ansi256Color(1u.toUByte())
                AnsiColor.Green -> Ansi256Color(2u.toUByte())
                AnsiColor.Yellow -> Ansi256Color(3u.toUByte())
                AnsiColor.Blue -> Ansi256Color(4u.toUByte())
                AnsiColor.Magenta -> Ansi256Color(5u.toUByte())
                AnsiColor.Cyan -> Ansi256Color(6u.toUByte())
                AnsiColor.White -> Ansi256Color(7u.toUByte())
                AnsiColor.BrightBlack -> Ansi256Color(8u.toUByte())
                AnsiColor.BrightRed -> Ansi256Color(9u.toUByte())
                AnsiColor.BrightGreen -> Ansi256Color(10u.toUByte())
                AnsiColor.BrightYellow -> Ansi256Color(11u.toUByte())
                AnsiColor.BrightBlue -> Ansi256Color(12u.toUByte())
                AnsiColor.BrightMagenta -> Ansi256Color(13u.toUByte())
                AnsiColor.BrightCyan -> Ansi256Color(14u.toUByte())
                AnsiColor.BrightWhite -> Ansi256Color(15u.toUByte())
            }

        public fun from(inner: UByte): Ansi256Color = Ansi256Color(inner)

        public fun from(inner: AnsiColor): Ansi256Color = Ansi256Color.fromAnsi(inner)
    }
}

/**
 * 24-bit ANSI RGB color codes
 */
public open class RgbColor(
    public var field0: UByte,
    public var field1: UByte,
    public var field2: UByte,
) {
    public open fun clone(): RgbColor = RgbColor(field0, field1, field2)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RgbColor) return false
        if (this.field0 != other.field0) return false
        if (this.field1 != other.field1) return false
        if (this.field2 != other.field2) return false
        return true
    }

    override fun hashCode(): Int {
        var result = this.field0.hashCode()
        result = 31 * result + this.field1.hashCode()
        result = 31 * result + this.field2.hashCode()
        return result
    }

    override fun toString(): String = "RgbColor(field0=$field0, field1=$field1, field2=$field2)"

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun on(background: Color): Style = Style.new().fgColor(Color.from(this)).bgColor(background)

    /**
     * Create a [`Style`][Style] with this as the foreground
     */
    public open fun onDefault(): Style = Style.new().fgColor(Color.Rgb(this))

    /**
     * Red
     */
    public open fun r(): UByte = this.field0

    /**
     * Green
     */
    public open fun g(): UByte = this.field1

    /**
     * Blue
     */
    public open fun b(): UByte = this.field2

    /**
     * Render the ANSI code for a foreground color
     */
    public open fun renderFg(): Any = this.asFgBuffer()

    public open fun asFgBuffer(): DisplayBuffer =
        DisplayBuffer
            .default()
            .writeStr("\u001b[38;2;")
            .writeCode(this.r())
            .writeStr(";")
            .writeCode(this.g())
            .writeStr(";")
            .writeCode(this.b())
            .writeStr("m")

    /**
     * Render the ANSI code for a background color
     */
    public open fun renderBg(): Any = this.asBgBuffer()

    public open fun asBgBuffer(): DisplayBuffer =
        DisplayBuffer
            .default()
            .writeStr("\u001b[48;2;")
            .writeCode(this.r())
            .writeStr(";")
            .writeCode(this.g())
            .writeStr(";")
            .writeCode(this.b())
            .writeStr("m")

    public open fun asUnderlineBuffer(): DisplayBuffer =
        DisplayBuffer
            .default()
            .writeStr("\u001b[58;2;")
            .writeCode(this.r())
            .writeStr(";")
            .writeCode(this.g())
            .writeStr(";")
            .writeCode(this.b())
            .writeStr("m")

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<RgbColor> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "RgbColor",
                    fields =
                        listOf(
                            FieldSpec("field0", 1L, 1L),
                            FieldSpec("field1", 1L, 1L),
                            FieldSpec("field2", 1L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    RgbColor(
                        (PrimitiveLayouts.U8).readNative(addr),
                        (PrimitiveLayouts.U8).readNative(addr + 1L),
                        (PrimitiveLayouts.U8).readNative(addr + 2L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U8).writeNative(addr, value.field0)
                    (PrimitiveLayouts.U8).writeNative(addr + 1L, value.field1)
                    (PrimitiveLayouts.U8).writeNative(addr + 2L, value.field2)
                },
            )

        public fun typeLayout(): StructTypeLayout<RgbColor> = TYPE_LAYOUT

        public fun from(inner: Triple<UByte, UByte, UByte>): RgbColor {
            val (r, g, b) = inner
            return RgbColor(r, g, b)
        }
    }
}

public val DISPLAY_BUFFER_CAPACITY: Int = 19

public open class DisplayBuffer(
    public var buffer: UByteArray,
    public var len: Int,
) {
    public open fun clone(): DisplayBuffer = DisplayBuffer(buffer, len)

    public open fun writeStr(part: String): DisplayBuffer {
        val selfMut = this.clone()
        for ((i, b) in (part.encodeToByteArray().map { it.toUByte() }).mapIndexed { index, item -> Pair(index, item) }) {
            selfMut.buffer[selfMut.len + i] = b
        }
        selfMut.len += part.length
        return selfMut
    }

    public open fun writeCode(code: UByte): DisplayBuffer {
        val selfMut = this.clone()
        val c1: UByte = ((code / 100u.toUByte()) % 10u.toUByte()).toUByte()
        val c2: UByte = ((code / 10u.toUByte()) % 10u.toUByte()).toUByte()
        val c3: UByte = (code % 10u.toUByte()).toUByte()
        var printed = false
        if (c1 != 0u.toUByte()) {
            printed = true
            selfMut.buffer[selfMut.len] = (48u.toUByte() + c1).toUByte()
            selfMut.len += 1
        }
        if (c2 != 0u.toUByte() || printed) {
            selfMut.buffer[selfMut.len] = (48u.toUByte() + c2).toUByte()
            selfMut.len += 1
        }
        // If we received a zero value we must still print a value.
        selfMut.buffer[selfMut.len] = (48u.toUByte() + c3).toUByte()
        selfMut.len += 1
        return selfMut
    }

    public open fun asStr(): String {
        // SAFETY: Only `String` can be written to the buffer
        return fromUtf8Unchecked(((this.buffer).sliceArray(0 until this.len)).asList())
    }

    public open fun writeTo(write: Write<*>): Result<Unit, Error> = write.writeAll(this.asStr().encodeToByteArray().map { it.toUByte() })

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append(this.asStr())
            Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<DisplayBuffer> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "DisplayBuffer",
                    fields =
                        listOf(
                            FieldSpec("buffer", ((DISPLAY_BUFFER_CAPACITY).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                            FieldSpec("len", 4L, 4L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    DisplayBuffer(
                        (PrimitiveArrayLayouts.uByteArray(DISPLAY_BUFFER_CAPACITY)).readNative(addr),
                        (PrimitiveLayouts.USIZE32).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(DISPLAY_BUFFER_CAPACITY)).writeNative(addr, value.buffer)
                    (PrimitiveLayouts.USIZE32).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len"), value.len)
                },
            )

        public fun typeLayout(): StructTypeLayout<DisplayBuffer> = TYPE_LAYOUT

        public fun default(): DisplayBuffer = DisplayBuffer(UByteArray(DISPLAY_BUFFER_CAPACITY), 0)
    }
}

public open class NullFormatter(
    public var value: String,
) {
    public var field0: String
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): NullFormatter = NullFormatter(value)

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append(this.value)
            Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun default(): NullFormatter = NullFormatter("")
    }
}
