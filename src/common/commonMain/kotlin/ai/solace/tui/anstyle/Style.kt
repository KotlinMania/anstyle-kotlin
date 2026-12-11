// port-lint: source style.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.io.write.Write
import io.github.kotlinmania.rustlang.core.ops.arith.Sub
import io.github.kotlinmania.rustlang.core.ops.arith.SubAssign
import io.github.kotlinmania.rustlang.core.ops.bit.BitOr
import io.github.kotlinmania.rustlang.core.ops.bit.BitOrAssign
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * ANSI Text styling
 *
 * You can print a `Style` to render the corresponding ANSI code.
 * Using the alternate flag `#` will render the ANSI reset code, if needed.
 * Together, this makes it convenient to render styles using inline format arguments.
 *
 * # Examples
 *
 * ```kotlin
 * import anstyle.Style
 *
 * val style = Style.new().bold()
 * val value = 42
 * println("$style$value$style")
 * ```
 */
public open class Style(
    public var fg: Color?,
    public var bg: Color?,
    internal var underline: Color?,
    internal var effects: Effects,
) : BitOr<Effects, Style>,
    BitOrAssign<Effects>,
    Sub<Effects, Style>,
    SubAssign<Effects> {
    public open fun clone(): Style = Style(fg, bg, underline, effects)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other is Effects) return this.eq(other)
        if (other !is Style) return false
        if (this.fg != other.fg) return false
        if (this.bg != other.bg) return false
        if (this.underline != other.underline) return false
        if (this.effects != other.effects) return false
        return true
    }

    override fun hashCode(): Int {
        var result = (this.fg?.hashCode() ?: 0)
        result = 31 * result + (this.bg?.hashCode() ?: 0)
        result = 31 * result + (this.underline?.hashCode() ?: 0)
        result = 31 * result + this.effects.hashCode()
        return result
    }

    /**
     * # Core
     *
     * Set foreground color
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.AnsiColor
     * import anstyle.Style
     *
     * val style = Style.new().fgColor(AnsiColor.Red.into())
     * ```
     */
    public open fun fgColor(fg: Color?): Style {
        val selfMut = this.clone()
        selfMut.fg = fg
        return selfMut
    }

    /**
     * Set background color
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.AnsiColor
     * import anstyle.Style
     *
     * val style = Style.new().bgColor(AnsiColor.Red.into())
     * ```
     */
    public open fun bgColor(bg: Color?): Style {
        val selfMut = this.clone()
        selfMut.bg = bg
        return selfMut
    }

    /**
     * Set underline color
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.AnsiColor
     * import anstyle.Style
     *
     * val style = Style.new().underlineColor(AnsiColor.Red.into())
     * ```
     */
    public open fun underlineColor(underline: Color?): Style {
        val selfMut = this.clone()
        selfMut.underline = underline
        return selfMut
    }

    /**
     * Set text effects
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import anstyle.Style
     *
     * val style = Style.new().effects(Effects.BOLD or Effects.UNDERLINE)
     * ```
     */
    public open fun effects(effects: Effects): Style {
        val selfMut = this.clone()
        selfMut.effects = effects
        return selfMut
    }

    /**
     * Render the ANSI code
     *
     * `Style` also implements `Display` directly, so calling this method is optional.
     */
    public open fun render(): Any = StyleDisplay(this)

    public open fun fmtTo(f: StringBuilder): Result<Unit, Error> {
        when (val tryResult = this.effects.render().fmt(f)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Error>(tryResult.errValue())
        }
        when (val matchVal = this.fg) {
            null -> {}
            else -> {
                val fg = matchVal
                when (val tryResult = fg.renderFg().fmt(f)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Error>(tryResult.errValue())
                }
            }
        }
        when (val matchVal1 = this.bg) {
            null -> {}
            else -> {
                val bg = matchVal1
                when (val tryResult = bg.renderBg().fmt(f)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Error>(tryResult.errValue())
                }
            }
        }
        when (val matchVal2 = this.underline) {
            null -> {}
            else -> {
                val underline = matchVal2
                when (val tryResult = underline.renderUnderline().fmt(f)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Error>(tryResult.errValue())
                }
            }
        }
        return Result.Ok<Unit, Error>(Unit)
    }

    /**
     * Write the ANSI code
     */
    public open fun writeTo(write: Write<*>): Result<Unit, io.github.kotlinmania.rustlang.core.io.error.Error> {
        when (val tryResult = this.effects.writeTo(write)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, io.github.kotlinmania.rustlang.core.io.error.Error>(tryResult.errValue())
        }
        when (val matchVal = this.fg) {
            null -> {}
            else -> {
                val fg = matchVal
                when (val tryResult = fg.writeFgTo(write)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, io.github.kotlinmania.rustlang.core.io.error.Error>(tryResult.errValue())
                }
            }
        }
        when (val matchVal1 = this.bg) {
            null -> {}
            else -> {
                val bg = matchVal1
                when (val tryResult = bg.writeBgTo(write)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, io.github.kotlinmania.rustlang.core.io.error.Error>(tryResult.errValue())
                }
            }
        }
        when (val matchVal2 = this.underline) {
            null -> {}
            else -> {
                val underline = matchVal2
                when (val tryResult = underline.writeUnderlineTo(write)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, io.github.kotlinmania.rustlang.core.io.error.Error>(tryResult.errValue())
                }
            }
        }
        return Result.Ok<Unit, io.github.kotlinmania.rustlang.core.io.error.Error>(Unit)
    }

    /**
     * Renders the relevant [`Reset`][Reset] code
     *
     * Unlike [`Reset.render`][Reset.render], this will elide the code if there is nothing to reset.
     */
    public open fun renderReset(): Any =
        if (this != Style.new()) {
            RESET
        } else {
            ""
        }

    /**
     * Write the relevant [`Reset`][Reset] code
     *
     * Unlike [`Reset.render`][Reset.render], this will elide the code if there is nothing to reset.
     */
    public open fun writeResetTo(write: Write<*>): Result<Unit, io.github.kotlinmania.rustlang.core.io.error.Error> =
        if (this != Style.new()) {
            write.writeAll(RESET.encodeToByteArray().map { it.toUByte() })
        } else {
            Result.Ok<Unit, io.github.kotlinmania.rustlang.core.io.error.Error>(Unit)
        }

    /**
     * # Convenience
     *
     * Apply `bold` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().bold()
     * ```
     */
    public open fun bold(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.BOLD)
        return selfMut
    }

    /**
     * Apply `dimmed` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().dimmed()
     * ```
     */
    public open fun dimmed(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.DIMMED)
        return selfMut
    }

    /**
     * Apply `italic` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().italic()
     * ```
     */
    public open fun italic(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.ITALIC)
        return selfMut
    }

    /**
     * Apply `underline` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().underline()
     * ```
     */
    public open fun underline(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.UNDERLINE)
        return selfMut
    }

    /**
     * Apply `blink` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().blink()
     * ```
     */
    public open fun blink(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.BLINK)
        return selfMut
    }

    /**
     * Apply `invert` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().invert()
     * ```
     */
    public open fun invert(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.INVERT)
        return selfMut
    }

    /**
     * Apply `hidden` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().hidden()
     * ```
     */
    public open fun hidden(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.HIDDEN)
        return selfMut
    }

    /**
     * Apply `strikethrough` effect
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Style
     *
     * val style = Style.new().strikethrough()
     * ```
     */
    public open fun strikethrough(): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects.insert(Effects.STRIKETHROUGH)
        return selfMut
    }

    /**
     * # Reflection
     *
     * Get the foreground color
     */
    public open fun getFgColor(): Color? = this.fg

    /**
     * Get the background color
     */
    public open fun getBgColor(): Color? = this.bg

    public open fun getUnderlineColor(): Color? = this.underline

    public open fun getEffects(): Effects = this.effects

    /**
     * Check if no styling is enabled
     */
    public open fun isPlain(): Boolean = this.fg == null && this.bg == null && this.underline == null && this.effects.isPlain()

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import anstyle.Style
     *
     * val style = Style.new() or Effects.BOLD.into()
     * ```
     */
    public override fun bitor(rhs: Effects): Style {
        val selfMut = this.clone()
        selfMut.effects = selfMut.effects or rhs
        return selfMut
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import anstyle.Style
     *
     * var style = Style.new()
     * style = style or Effects.BOLD.into()
     * ```
     */
    public override fun bitorAssign(rhs: Effects) {
        this.effects = this.effects or rhs
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import anstyle.Style
     *
     * val style = Style.new().bold().underline() - Effects.BOLD.into()
     * ```
     */
    public override fun sub(rhs: Effects): Style {
        val selfMut = this.clone()
        selfMut.effects -= rhs
        return selfMut
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import anstyle.Style
     *
     * var style = Style.new().bold().underline()
     * style -= Effects.BOLD.into()
     * ```
     */
    public override fun subAssign(rhs: Effects) {
        this.effects -= rhs
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import anstyle.RgbColor
     * import anstyle.Style
     *
     * val effects = Effects.BOLD
     * check(Style.new().effects(effects) == effects)
     * check(Effects.UNDERLINE or effects != effects)
     * check(RgbColor(0, 0, 0).onDefault() or effects != effects)
     * ```
     */
    public open fun eq(other: Effects): Boolean {
        val other1 = Style.from(other)
        return this == other1
    }

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        if (false) {
            this.renderReset().fmt(f)
        } else {
            this.fmtTo(f)
        }

    public override operator fun minus(rhs: Effects): Style = this.sub(rhs)

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun default(): Style = Style(null, null, null, Effects.default())

        /**
         * No effects enabled
         *
         * # Examples
         *
         * ```kotlin
         * import anstyle.Style
         *
         * val style = Style.new()
         * ```
         */
        public fun new(): Style = Style(fg = null, bg = null, underline = null, effects = Effects.new())

        /**
         * # Examples
         *
         * ```kotlin
         * import anstyle.Effects
         * import anstyle.Style
         *
         * val style: Style = Effects.BOLD.into()
         * ```
         */
        public fun from(effects: Effects): Style = Style.new().effects(effects)
    }
}

public open class StyleDisplay(
    public var value: Style,
) {
    public var field0: Style
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): StyleDisplay = StyleDisplay(value)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = this.value.fmtTo(f)

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun default(): StyleDisplay = StyleDisplay(Style.default())
    }
}
