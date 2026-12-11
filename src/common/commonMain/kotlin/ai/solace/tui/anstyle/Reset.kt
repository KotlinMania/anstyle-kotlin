// port-lint: source reset.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * Reset terminal formatting
 */
public open class Reset {
    public open fun clone(): Reset = Reset()

    override fun equals(other: Any?): Boolean = other is Reset

    override fun hashCode(): Int = 0

    /**
     * Render the ANSI code
     *
     * `Reset` also implements `Display` directly, so calling this method is optional.
     */
    public open fun render(): Any = this

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append(RESET)
            Result.Ok<Unit, Error>(Unit)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Reset> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Reset",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Reset()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<Reset> = TYPE_LAYOUT

        public fun default(): Reset = Reset()
    }
}

public val RESET: String = "\u001b[0m"
