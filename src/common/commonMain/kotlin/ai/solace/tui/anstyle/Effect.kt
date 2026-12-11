// port-lint: source effect.rs
package ai.solace.tui.anstyle

import io.github.kotlinmania.rustlang.core.io.error.Error
import io.github.kotlinmania.rustlang.core.io.write.Write
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.ops.arith.Sub
import io.github.kotlinmania.rustlang.core.ops.arith.SubAssign
import io.github.kotlinmania.rustlang.core.ops.bit.BitOr
import io.github.kotlinmania.rustlang.core.ops.bit.BitOrAssign
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * A set of text effects
 *
 * # Examples
 *
 * ```kotlin
 * import anstyle.Effects
 *
 * val effects = Effects.BOLD or Effects.UNDERLINE
 * ```
 */
public open class Effects(
    public var value: UShort,
) : BitOr<Effects, Effects>,
    BitOrAssign<Effects>,
    Sub<Effects, Effects>,
    SubAssign<Effects> {
    public var field0: UShort
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Effects = Effects(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Effects) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    /**
     * Check if no effects are enabled
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     *
     * val effects = Effects.new()
     * check(effects.isPlain())
     * val effects1 = Effects.BOLD or Effects.UNDERLINE
     * check(!effects1.isPlain())
     * ```
     */
    public open fun isPlain(): Boolean = this.value == Effects.PLAIN.value

    /**
     * Returns `true` if all of the effects in `other` are contained within `self`.
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     *
     * val effects = Effects.BOLD or Effects.UNDERLINE
     * check(effects.contains(Effects.BOLD))
     * val effects1 = Effects.new()
     * check(!effects1.contains(Effects.BOLD))
     * ```
     */
    public open fun contains(other: Effects): Boolean = (other.value and this.value) == other.value

    /**
     * Inserts the specified effects in-place.
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     *
     * val effects = Effects.new().insert(Effects.new())
     * check(effects.isPlain())
     * val effects1 = Effects.new().insert(Effects.BOLD)
     * check(effects1.contains(Effects.BOLD))
     * ```
     */
    public open fun insert(other: Effects): Effects {
        val selfMut = this.clone()
        selfMut.value = selfMut.value or other.value
        return selfMut
    }

    /**
     * Removes the specified effects in-place.
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     *
     * val effects = (Effects.BOLD or Effects.UNDERLINE).remove(Effects.BOLD)
     * check(!effects.contains(Effects.BOLD))
     * check(effects.contains(Effects.UNDERLINE))
     * ```
     */
    public open fun remove(other: Effects): Effects {
        val selfMut = this.clone()
        selfMut.value = selfMut.value and other.value.inv()
        return selfMut
    }

    /**
     * Reset all effects in-place
     * ```kotlin
     * import anstyle.Effects
     *
     * val effects = (Effects.BOLD or Effects.UNDERLINE).clear()
     * check(!effects.contains(Effects.BOLD))
     * check(!effects.contains(Effects.UNDERLINE))
     * ```
     */
    public open fun clear(): Effects = Effects.new()

    /**
     * Enable or disable the specified effects depending on the passed value.
     *
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     *
     * val effects = Effects.new().set(Effects.BOLD, true)
     * check(effects.contains(Effects.BOLD))
     * ```
     */
    public open fun set(other: Effects, enable: Boolean): Effects =
        if (enable) {
            this.insert(other)
        } else {
            this.remove(other)
        }

    /**
     * Iterate over enabled effects
     */
    public open fun iter(): EffectIter = EffectIter(index = 0, effects = this)

    /**
     * Iterate over enabled effect indices
     */
    public open fun indexIter(): EffectIndexIter = EffectIndexIter(index = 0, effects = this)

    /**
     * Render the ANSI code
     */
    public open fun render(): Any = EffectsDisplay(this)

    public open fun writeTo(write: Write<*>): Result<Unit, Error> {
        for (index in this.indexIter()) {
            when (val tryResult = write.writeAll((METADATA[index].escape).encodeToByteArray().map { it.toUByte() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Error>(tryResult.errValue())
            }
        }
        return Result.Ok<Unit, Error>(Unit)
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
     *
     * val effects = Effects.new()
     * check(RustAllocString.from("$effects") == "Effects()")
     * val effects1 = Effects.BOLD or Effects.UNDERLINE
     * check(RustAllocString.from("$effects1") == "Effects(BOLD | UNDERLINE)")
     * ```
     */
    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        f.append("Effects(")
        for ((i, index) in this.indexIter().mapIndexed { index, item -> Pair(index, item) }) {
            if (i != 0) {
                f.append(" | ")
            }
            f.append("${METADATA[index].name}")
        }
        f.append(")")
        return Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
     *
     * val effects = Effects.BOLD or Effects.UNDERLINE
     * check(RustAllocString.from("$effects") == "Effects(BOLD | UNDERLINE)")
     * ```
     */
    public override fun bitor(rhs: Effects): Effects = this.insert(rhs)

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
     *
     * var effects = Effects.BOLD
     * effects = effects or Effects.UNDERLINE
     * check(RustAllocString.from("$effects") == "Effects(BOLD | UNDERLINE)")
     * ```
     */
    public override fun bitorAssign(rhs: Effects) {
        run {
            val nextSelf = this.insert(rhs)
            this.value = nextSelf.value
        }
    }

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
     *
     * val effects = (Effects.BOLD or Effects.UNDERLINE) - Effects.BOLD
     * check(RustAllocString.from("$effects") == "Effects(UNDERLINE)")
     * ```
     */
    public override fun sub(rhs: Effects): Effects = this.remove(rhs)

    /**
     * # Examples
     *
     * ```kotlin
     * import anstyle.Effects
     * import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
     *
     * var effects = Effects.BOLD or Effects.UNDERLINE
     * effects -= Effects.BOLD
     * check(RustAllocString.from("$effects") == "Effects(UNDERLINE)")
     * ```
     */
    public override fun subAssign(rhs: Effects) {
        run {
            val nextSelf = this.remove(rhs)
            this.value = nextSelf.value
        }
    }

    public override operator fun minus(rhs: Effects): Effects = this.sub(rhs)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Effects> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Effects",
                    fields =
                        listOf(
                            FieldSpec("value", 2L, 2L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Effects(
                        (PrimitiveLayouts.U16).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U16).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Effects> = TYPE_LAYOUT

        public fun default(): Effects = Effects(0u)

        /**
         * No [Effects] applied
         */
        public val PLAIN: Effects
            get() = Effects(0u.toUShort())

        public val BOLD: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 0).toUShort())

        public val DIMMED: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 1).toUShort())

        /**
         * Not widely supported. Sometimes treated as inverse or blink
         */
        public val ITALIC: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 2).toUShort())

        /**
         * Style extensions exist for Kitty, VTE, mintty and iTerm2.
         */
        public val UNDERLINE: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 3).toUShort())

        public val DOUBLE_UNDERLINE: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 4).toUShort())

        public val CURLY_UNDERLINE: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 5).toUShort())

        public val DOTTED_UNDERLINE: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 6).toUShort())

        public val DASHED_UNDERLINE: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 7).toUShort())

        public val BLINK: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 8).toUShort())

        /**
         * Swap foreground and background colors; inconsistent emulation
         */
        public val INVERT: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 9).toUShort())

        public val HIDDEN: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 10).toUShort())

        /**
         *  Characters legible but marked as if for deletion. Not supported in Terminal.app
         */
        public val STRIKETHROUGH: Effects
            get() = Effects(((1u.toUShort()).toUInt() shl 11).toUShort())

        /**
         * No effects enabled
         *
         * # Examples
         *
         * ```kotlin
         * import anstyle.Effects
         *
         * val effects = Effects.new()
         * ```
         */
        public fun new(): Effects = Effects.PLAIN
    }
}

public open class Metadata(
    public var name: String,
    public var escape: String,
) {
    public companion object
}

public val METADATA: List<Metadata> =
    listOf(
        Metadata(name = "BOLD", escape = "\u001b[1m"),
        Metadata(name = "DIMMED", escape = "\u001b[2m"),
        Metadata(name = "ITALIC", escape = "\u001b[3m"),
        Metadata(name = "UNDERLINE", escape = "\u001b[4m"),
        Metadata(name = "DOUBLE_UNDERLINE", escape = "\u001b[21m"),
        Metadata(name = "CURLY_UNDERLINE", escape = "\u001b[4:3m"),
        Metadata(name = "DOTTED_UNDERLINE", escape = "\u001b[4:4m"),
        Metadata(name = "DASHED_UNDERLINE", escape = "\u001b[4:5m"),
        Metadata(name = "BLINK", escape = "\u001b[5m"),
        Metadata(name = "INVERT", escape = "\u001b[7m"),
        Metadata(name = "HIDDEN", escape = "\u001b[8m"),
        Metadata(name = "STRIKETHROUGH", escape = "\u001b[9m"),
    )

public open class EffectsDisplay(
    public var value: Effects,
) {
    public var field0: Effects
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): EffectsDisplay = EffectsDisplay(value)

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> {
        for (index in this.value.indexIter()) {
            f.append(METADATA[index].escape)
        }
        return Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<EffectsDisplay> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "EffectsDisplay",
                    fields =
                        listOf(
                            FieldSpec("value", 2L, 2L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    EffectsDisplay(
                        (Effects.typeLayout()).readNative(addr),
                    )
                },
                { addr, value ->
                    (Effects.typeLayout()).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<EffectsDisplay> = TYPE_LAYOUT

        public fun default(): EffectsDisplay = EffectsDisplay(Effects.default())
    }
}

/**
 * Enumerate each enabled value in [Effects]
 */
public open class EffectIter(
    public var index: Int,
    public var effects: Effects,
) : Iterable<Effects> {
    override fun iterator(): Iterator<Effects> =
        object : AbstractIterator<Effects>() {
            override fun computeNext() {
                when (val v = this@EffectIter.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Int, Int?> = Pair(0, null)

    public open fun clone(): EffectIter = EffectIter(index, effects)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EffectIter) return false
        if (this.index != other.index) return false
        if (this.effects != other.effects) return false
        return true
    }

    override fun hashCode(): Int {
        var result = this.index.hashCode()
        result = 31 * result + this.effects.hashCode()
        return result
    }

    override fun toString(): String = "EffectIter(index=$index, effects=$effects)"

    public open fun next(): Effects? {
        while (this.index < METADATA.size) {
            val index = this.index
            this.index += 1
            val effect = Effects(((1u.toUShort()).toUInt() shl index).toUShort())
            if (this.effects.contains(effect)) {
                return effect
            }
        }
        return null
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<EffectIter> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "EffectIter",
                    fields =
                        listOf(
                            FieldSpec("index", 4L, 4L),
                            FieldSpec("effects", 2L, 2L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    EffectIter(
                        (PrimitiveLayouts.USIZE32).readNative(addr),
                        (Effects.typeLayout()).readNative(addr + 4L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE32).writeNative(addr, value.index)
                    (Effects.typeLayout()).writeNative(addr + 4L, value.effects)
                },
            )

        public fun typeLayout(): StructTypeLayout<EffectIter> = TYPE_LAYOUT
    }
}

public open class EffectIndexIter(
    public var index: Int,
    public var effects: Effects,
) : Iterable<Int> {
    override fun iterator(): Iterator<Int> =
        object : AbstractIterator<Int>() {
            override fun computeNext() {
                when (val v = this@EffectIndexIter.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Int, Int?> = Pair(0, null)

    public open fun clone(): EffectIndexIter = EffectIndexIter(index, effects)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EffectIndexIter) return false
        if (this.index != other.index) return false
        if (this.effects != other.effects) return false
        return true
    }

    override fun hashCode(): Int {
        var result = this.index.hashCode()
        result = 31 * result + this.effects.hashCode()
        return result
    }

    override fun toString(): String = "EffectIndexIter(index=$index, effects=$effects)"

    public open fun next(): Int? {
        while (this.index < METADATA.size) {
            val index = this.index
            this.index += 1
            val effect = Effects(((1u.toUShort()).toUInt() shl index).toUShort())
            if (this.effects.contains(effect)) {
                return index
            }
        }
        return null
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<EffectIndexIter> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "EffectIndexIter",
                    fields =
                        listOf(
                            FieldSpec("index", 4L, 4L),
                            FieldSpec("effects", 2L, 2L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    EffectIndexIter(
                        (PrimitiveLayouts.USIZE32).readNative(addr),
                        (Effects.typeLayout()).readNative(addr + 4L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE32).writeNative(addr, value.index)
                    (Effects.typeLayout()).writeNative(addr + 4L, value.effects)
                },
            )

        public fun typeLayout(): StructTypeLayout<EffectIndexIter> = TYPE_LAYOUT
    }
}
