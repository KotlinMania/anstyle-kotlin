// port-lint: source reset.rs
package ai.solace.tui.anstyle

/**
 * Interface mirroring Rust's Display trait.
 * Types implementing this can be formatted into an [Appendable].
 */
interface Displayable {
    /**
     * Formats this value into the given [Appendable].
     */
    fun formatTo(appendable: Appendable): Appendable

    /**
     * Renders this formatted value into a [String].
     */
    fun renderString(): String = buildString { formatTo(this) }
}

/**
 * Reset terminal formatting
 */
object Reset : Displayable, Comparable<Reset> {
    fun clone(): Reset = this

    /**
     * Render the ANSI code
     *
     * [Reset] also implements [Displayable] directly, so calling this method is optional.
     */
    fun render(): Displayable = this

    fun fmt(appendable: Appendable): Appendable = formatTo(appendable)

    fun fmtDebug(out: StringBuilder) {
        out.append("Reset")
    }

    fun debugString(): String = buildString { fmtDebug(this) }

    override fun formatTo(appendable: Appendable): Appendable = appendable.append(RESET)

    override fun toString(): String = RESET

    override fun compareTo(other: Reset): Int = 0
}

internal const val RESET: String = "\u001B[0m"
