// port-lint: source style.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple

/**
 * ANSI Text styling
 *
 * You can format a [Style] to render the corresponding ANSI code.
 * Passing `alternate = true` to [fmt] (or calling [renderReset]) renders the ANSI reset code
 * when styling is active, eliding it when plain.
 * Together, this makes it convenient to render styles inline around formatted values.
 *
 * # Examples
 *
 * ```kotlin
 * val style = Style.new().bold()
 *
 * val value = 42
 * val rendered = "${style.render()}$value${style.renderReset()}"
 * ```
 */
class Style(
    private val fg: Color? = null,
    private val bg: Color? = null,
    private val underline: Color? = null,
    effects: Effects = Effects.PLAIN,
) : Displayable,
    Comparable<Style> {
    private val effects: Effects = Effects(effects.bits)

    fun clone(): Style = copy()

    fun copy(
        fg: Color? = this.fg,
        bg: Color? = this.bg,
        underline: Color? = this.underline,
        effects: Effects = this.effects,
    ): Style = Style(fg = fg, bg = bg, underline = underline, effects = Effects(effects.bits))

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Style) return false
        return fg == other.fg &&
            bg == other.bg &&
            underline == other.underline &&
            effects == other.effects
    }

    override fun hashCode(): Int {
        var result = fg?.hashCode() ?: 0
        result = 31 * result + (bg?.hashCode() ?: 0)
        result = 31 * result + (underline?.hashCode() ?: 0)
        result = 31 * result + effects.hashCode()
        return result
    }

    override fun compareTo(other: Style): Int {
        val fgCmp = compareNullable(fg, other.fg)
        if (fgCmp != 0) return fgCmp
        val bgCmp = compareNullable(bg, other.bg)
        if (bgCmp != 0) return bgCmp
        val ulCmp = compareNullable(underline, other.underline)
        if (ulCmp != 0) return ulCmp
        return effects.compareTo(other.effects)
    }

    private fun <T : Comparable<T>> compareNullable(a: T?, b: T?): Int =
        when {
            a == null && b == null -> 0
            a == null -> -1
            b == null -> 1
            else -> a.compareTo(b)
        }

    // # Core

    /**
     * Set foreground color
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().fgColor(AnsiColor.Red.toColor())
     * ```
     */
    fun fgColor(fg: Color?): Style = copy(fg = fg)

    /**
     * Set background color
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().bgColor(AnsiColor.Red.toColor())
     * ```
     */
    fun bgColor(bg: Color?): Style = copy(bg = bg)

    /**
     * Set underline color
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().underlineColor(AnsiColor.Red.toColor())
     * ```
     */
    fun underlineColor(underline: Color?): Style = copy(underline = underline)

    /**
     * Set text effects
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().effects(Effects.BOLD or Effects.UNDERLINE)
     * ```
     */
    fun effects(effects: Effects): Style = copy(effects = effects)

    /**
     * Render the ANSI code
     *
     * [Style] also implements [Displayable] directly, so calling this method is optional.
     */
    fun render(): Displayable = StyleDisplay(this.copy())

    override fun formatTo(appendable: Appendable): Appendable {
        effects.render().formatTo(appendable)

        fg?.let { it.renderFg().formatTo(appendable) }
        bg?.let { it.renderBg().formatTo(appendable) }
        underline?.let { it.renderUnderline().formatTo(appendable) }

        return appendable
    }

    fun fmtTo(appendable: Appendable): Appendable = formatTo(appendable)

    fun fmt(appendable: Appendable): Appendable = formatTo(appendable)

    /**
     * Format this [Style] into [appendable], rendering [renderReset] when [alternate] is `true`
     * (matching the `#` alternate format flag).
     */
    fun fmt(appendable: Appendable, alternate: Boolean): Appendable =
        if (alternate) {
            renderReset().formatTo(appendable)
        } else {
            formatTo(appendable)
        }

    /**
     * Format the structured Debug representation of this [Style] into [out].
     */
    fun fmtDebug(out: StringBuilder) {
        DebugStruct(out, "Style")
            .fieldWith("fg") { fmtOptionColorDebug(it, fg) }
            .fieldWith("bg") { fmtOptionColorDebug(it, bg) }
            .fieldWith("underline") { fmtOptionColorDebug(it, underline) }
            .fieldWith("effects") { effects.fmt(it) }
            .finish()
    }

    /**
     * Return the structured Debug representation of this [Style].
     */
    fun debugString(): String = buildString { fmtDebug(this) }

    /**
     * Combine `this` with [effects] using bitwise OR.
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().bitor(Effects.BOLD)
     * ```
     */
    fun bitor(effects: Effects): Style = copy(effects = this.effects.insert(effects))

    /**
     * Combine [effects] into `this` in place using bitwise OR.
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new()
     * style.bitorAssign(Effects.BOLD)
     * ```
     */
    fun bitorAssign(effects: Effects): Style {
        this.effects.bitorAssign(effects)
        return this
    }

    /**
     * Subtract [effects] from `this`.
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().bold().underline().sub(Effects.BOLD)
     * ```
     */
    fun sub(effects: Effects): Style = copy(effects = this.effects.remove(effects))

    /**
     * Remove [effects] from `this` in place.
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().bold().underline()
     * style.subAssign(Effects.BOLD)
     * ```
     */
    fun subAssign(effects: Effects): Style {
        this.effects.subAssign(effects)
        return this
    }

    /**
     * Check whether `this` equals a style containing only [other] effects.
     *
     * # Examples
     *
     * ```kotlin
     * val effects = Effects.BOLD
     * check(Style.new().effects(effects).eq(effects))
     * check(!(RgbColor(0u, 0u, 0u).onDefault() or effects).eq(effects))
     * ```
     */
    fun eq(other: Effects): Boolean = matches(other)

    /**
     * Write the ANSI code
     */
    fun writeTo(appendable: Appendable): Appendable {
        effects.writeTo(appendable)

        fg?.let { it.writeFgTo(appendable) }
        bg?.let { it.writeBgTo(appendable) }
        underline?.let { it.writeUnderlineTo(appendable) }

        return appendable
    }

    /**
     * Renders the relevant [Reset] code
     *
     * Unlike [Reset.render], this will elide the code if there is nothing to reset.
     */
    fun renderReset(): Displayable =
        if (this != Style()) {
            Reset
        } else {
            EMPTY_DISPLAY
        }

    /**
     * Write the relevant [Reset] code
     *
     * Unlike [Reset.render], this will elide the code if there is nothing to reset.
     */
    fun writeResetTo(appendable: Appendable): Appendable {
        if (this != Style()) {
            appendable.append(RESET)
        }
        return appendable
    }

    // # Convenience

    /**
     * Apply `bold` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().bold()
     * ```
     */
    fun bold(): Style = copy(effects = effects.insert(Effects.BOLD))

    /**
     * Apply `dimmed` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().dimmed()
     * ```
     */
    fun dimmed(): Style = copy(effects = effects.insert(Effects.DIMMED))

    /**
     * Apply `italic` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().italic()
     * ```
     */
    fun italic(): Style = copy(effects = effects.insert(Effects.ITALIC))

    /**
     * Apply `underline` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().underline()
     * ```
     */
    fun underline(): Style = copy(effects = effects.insert(Effects.UNDERLINE))

    /**
     * Apply `blink` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().blink()
     * ```
     */
    fun blink(): Style = copy(effects = effects.insert(Effects.BLINK))

    /**
     * Apply `invert` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().invert()
     * ```
     */
    fun invert(): Style = copy(effects = effects.insert(Effects.INVERT))

    /**
     * Apply `hidden` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().hidden()
     * ```
     */
    fun hidden(): Style = copy(effects = effects.insert(Effects.HIDDEN))

    /**
     * Apply `strikethrough` effect
     *
     * # Examples
     *
     * ```kotlin
     * val style = Style.new().strikethrough()
     * ```
     */
    fun strikethrough(): Style = copy(effects = effects.insert(Effects.STRIKETHROUGH))

    // # Reflection

    /** Get the foreground color */
    fun getFgColor(): Color? = fg

    /** Get the background color */
    fun getBgColor(): Color? = bg

    /** Get the underline color */
    fun getUnderlineColor(): Color? = underline

    /** Get the effects */
    fun getEffects(): Effects = Effects(effects.bits)

    /**
     * Check if no styling is enabled
     */
    fun isPlain(): Boolean =
        fg == null && bg == null && underline == null && effects.isPlain()

    override fun toString(): String = buildString { formatTo(this) }

    companion object {
        /**
         * No styling
         */
        val PLAIN: Style get() = Style()

        /**
         * No effects enabled
         *
         * # Examples
         *
         * ```kotlin
         * val style = Style.new()
         * ```
         */
        fun new(): Style = Style()

        /**
         * Default plain [Style]
         */
        fun default(): Style = Style()

        /**
         * Convert [Effects] into a [Style]
         *
         * # Examples
         *
         * ```kotlin
         * val style = Style.from(Effects.BOLD)
         * ```
         */
        fun from(effects: Effects): Style = Style(effects = Effects(effects.bits))
    }
}

private val EMPTY_DISPLAY: Displayable = NullFormatter("")

private fun fmtOptionColorDebug(out: StringBuilder, color: Color?) {
    if (color == null) {
        out.append("None")
    } else {
        DebugTuple(out, "Some")
            .fieldWith { color.fmtDebug(it) }
            .finish()
    }
}

/** Convert [Effects] into a [Style]. */
fun Effects.toStyle(): Style = Style(effects = Effects(this.bits))

/** Combine a [Style] with [Effects] using bitwise OR. */
infix fun Style.or(effects: Effects): Style = copy(effects = getEffects().insert(effects))

/** Add [Effects] to a [Style]. */
operator fun Style.plus(effects: Effects): Style = copy(effects = getEffects().insert(effects))

/** Set the foreground [Color] on a [Style]. */
operator fun Style.plus(color: Color): Style = fgColor(color)

/** Merge two [Style] instances. */
operator fun Style.plus(other: Style): Style =
    copy(
        fg = other.getFgColor() ?: getFgColor(),
        bg = other.getBgColor() ?: getBgColor(),
        underline = other.getUnderlineColor() ?: getUnderlineColor(),
        effects = getEffects().insert(other.getEffects()),
    )

/** Subtract [Effects] from a [Style]. */
operator fun Style.minus(effects: Effects): Style = copy(effects = getEffects().remove(effects))

/** Check if [Style] equals a plain style with only [effects]. */
fun Style.matches(effects: Effects): Boolean = this == effects.toStyle()

internal class StyleDisplay(
    style: Style,
) : Displayable {
    private val style: Style = style.copy()

    fun clone(): StyleDisplay = StyleDisplay(style)

    fun fmt(appendable: Appendable): Appendable = formatTo(appendable)

    override fun formatTo(appendable: Appendable): Appendable = style.formatTo(appendable)

    override fun toString(): String = buildString { formatTo(this) }
}
