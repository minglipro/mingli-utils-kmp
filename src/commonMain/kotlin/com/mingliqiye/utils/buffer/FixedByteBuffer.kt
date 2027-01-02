package com.mingliqiye.utils.buffer

import com.mingliqiye.utils.bytes.ByteFlags
import com.mingliqiye.utils.bytes.ByteOrder
import com.mingliqiye.utils.bytes.Charset
import com.mingliqiye.utils.bytes.readVarByte
import com.mingliqiye.utils.bytes.readVarInt
import com.mingliqiye.utils.bytes.readVarLong
import com.mingliqiye.utils.bytes.readVarShort
import com.mingliqiye.utils.bytes.readVarUByte
import com.mingliqiye.utils.bytes.readVarUInt
import com.mingliqiye.utils.bytes.readVarULong
import com.mingliqiye.utils.bytes.readVarUShort
import com.mingliqiye.utils.bytes.toVarByteArray
import com.mingliqiye.utils.exception.BufferOverflowException
import com.mingliqiye.utils.exception.BufferUnderflowException
import com.mingliqiye.utils.exception.InvalidMarkException
import com.mingliqiye.utils.exception.ReadOnlyBufferException
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.uuid.UUID
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

/**
 * 固定容量、直接由 [ByteArray] 支撑的跨平台字节缓冲区。
 *
 * 采用类似 `java.nio.ByteBuffer` 的 capacity / position / limit 语义：
 * 读取和写入都会推进 [position]，读不能超过 [limit]，写不能超过 [limit]。
 * 通过 [wrap] 包装外部数组时不会复制数据，修改会直接反映到外部数组。
 *
 * 与动态扩容的 [ByteBuffer] 不同，本类的容量在创建后固定不变，也不使用 kotlinx.io Buffer。
 * 实现了 [BaseByteBuffer]，支持完整的 position/limit/mark/duplicate/slice/只读视图语义。
 */
class FixedByteBuffer private constructor(
    /** 完整底层数组；窗口 [backingOffset] 之外的内容不属于本缓冲区。 */
    val backingArray: ByteArray,
    /** 当前缓冲区在 [backingArray] 中的起始偏移。 */
    val backingOffset: Int,
    /** 固定容量。 */
    override val capacity: Int,
    /** 多字节数值的字节序，默认大端。 */
    override var byteOrder: ByteOrder,
    /** 是否为只读视图。 */
    private val readOnly: Boolean = false,
) : BaseByteBuffer<FixedByteBuffer> {

    private var positionValue: Int = 0x0
    private var limitValue: Int = capacity
    private var markValue: Int = -0x1

    /** 当前读写位置。 */
    override val position: Int
        get() = positionValue

    /** 当前读写上限。 */
    override val limit: Int
        get() = limitValue

    /** 剩余可读或可写字节数。 */
    override val remaining: Long
        get() = limitValue.toLong() - positionValue.toLong()

    /** 是否还有剩余字节。 */
    override val hasRemaining: Boolean
        get() = remaining > 0x0L

    /** 是否为空。 */
    override val isEmpty: Boolean
        get() = remaining == 0x0L

    /** 当前标记位置；未设置时为 `-1`。 */
    override val mark: Int
        get() = markValue

    override val hasArray: Boolean
        get() = true

    override val array: ByteArray
        get() = backingArray

    override val arrayOffset: Int
        get() = backingOffset

    override val isReadOnly: Boolean
        get() = readOnly

    override val isDirect: Boolean
        get() = false

    /** 是否大端序。 */
    override val isBigEndian: Boolean
        get() = byteOrder == ByteOrder.BIG_ENDIAN

    /** 是否小端序。 */
    override val isLittleEndian: Boolean
        get() = byteOrder == ByteOrder.LITTLE_ENDIAN

    /** 返回当前字节序。 */
    override fun order(): ByteOrder = byteOrder

    /** 设置字节序并返回当前实例。 */
    override fun order(byteOrder: ByteOrder): FixedByteBuffer = apply { this.byteOrder = byteOrder }

    /**
     * 设置读取位置。
     *
     * @throws IllegalArgumentException 新位置不在 `0..limit` 范围时抛出
     */
    override fun position(newPosition: Int): FixedByteBuffer {
        require(newPosition in 0x0..limitValue) { "position 越界: $newPosition, limit=$limitValue" }
        positionValue = newPosition
        if (markValue > newPosition) {
            markValue = -0x1
        }
        return this
    }

    /**
     * 设置读取上限。
     *
     * @throws IllegalArgumentException 新上限不在 `0..capacity` 范围时抛出
     */
    override fun limit(newLimit: Int): FixedByteBuffer {
        require(newLimit in 0x0..capacity) { "limit 越界: $newLimit, capacity=$capacity" }
        limitValue = newLimit
        if (positionValue > newLimit) {
            positionValue = newLimit
        }
        if (markValue > newLimit) {
            markValue = -0x1
        }
        return this
    }

    /** 清空缓冲区：position=0、limit=capacity，并丢弃标记。 */
    override fun clear(): FixedByteBuffer {
        positionValue = 0x0
        limitValue = capacity
        markValue = -0x1
        return this
    }

    /** 翻转缓冲区：limit=原 position、position=0，并丢弃标记。 */
    override fun flip(): FixedByteBuffer {
        limitValue = positionValue
        positionValue = 0x0
        markValue = -0x1
        return this
    }

    /** 回到开头：position=0，并丢弃标记。 */
    override fun rewind(): FixedByteBuffer {
        positionValue = 0x0
        markValue = -0x1
        return this
    }

    /** 在当前位置设置标记。 */
    override fun mark(): FixedByteBuffer {
        markValue = positionValue
        return this
    }

    /**
     * 恢复到标记位置。
     *
     * @throws InvalidMarkException 尚未设置标记或标记已失效时抛出
     */
    fun reset(): FixedByteBuffer {
        if (markValue < 0x0) {
            throw InvalidMarkException("未设置标记或标记已失效")
        }
        positionValue = markValue
        return this
    }

    override fun resetMark(): FixedByteBuffer = reset()

    override fun duplicate(): FixedByteBuffer {
        val copy = FixedByteBuffer(backingArray, backingOffset, capacity, byteOrder, readOnly)
        copy.positionValue = positionValue
        copy.limitValue = limitValue
        copy.markValue = markValue
        return copy
    }

    override fun slice(): FixedByteBuffer = FixedByteBuffer(
        backingArray = backingArray,
        backingOffset = backingOffset + positionValue,
        capacity = limitValue - positionValue,
        byteOrder = byteOrder,
        readOnly = readOnly,
    )

    override fun asReadOnly(): FixedByteBuffer {
        val view = FixedByteBuffer(backingArray, backingOffset, capacity, byteOrder, readOnly = true)
        view.positionValue = positionValue
        view.limitValue = limitValue
        view.markValue = markValue
        return view
    }

    override fun skip(bytes: Int): FixedByteBuffer {
        require(bytes >= 0x0) { "bytes 不能为负数: $bytes" }
        ensureReadable(bytes.toLong())
        positionValue += bytes
        return this
    }

    override fun jumpTo(newPosition: Int): FixedByteBuffer = position(newPosition)

    override fun rewindToStart(): FixedByteBuffer = position(0x0)

    override fun jumpToEnd(): FixedByteBuffer = position(limitValue)

    override fun toByteBuffer(): ByteBuffer = ByteBuffer.empty().also { it.putByteArray(toByteArray()) }

    /** 把未读内容搬到窗口开头：position=剩余字节数、limit=capacity，并丢弃标记。 */
    override fun compact(): FixedByteBuffer {
        ensureWritable(0x0L)
        val remaining = limitValue - positionValue
        if (remaining > 0x0) {
            backingArray.copyInto(
                backingArray,
                destinationOffset = backingOffset,
                startIndex = backingOffset + positionValue,
                endIndex = backingOffset + limitValue,
            )
        }
        positionValue = remaining
        limitValue = capacity
        markValue = -0x1
        return this
    }

    /** 返回当前位置到 limit 之间内容的字节数组副本，不改变 position。 */
    override fun toByteArray(): ByteArray =
        backingArray.copyOfRange(backingOffset + positionValue, backingOffset + limitValue)

    /** 读取一个 Byte。 */
    override fun getByte(): Byte = readUnsigned(0x1).toByte()

    /**
     * 读取一个 Boolean（`0x00` 为 false，`0x01` 为 true）。
     *
     * @throws IllegalArgumentException 字节不是 `0x00` 或 `0x01` 时抛出
     */
    override fun getBoolean(): Boolean = when (val value = getByte()) {
        0x0.toByte() -> false
        0x1.toByte() -> true
        else -> throw IllegalArgumentException("Not a boolean: $value")
    }

    /** 读取一个 Char（2 字节，受 [byteOrder] 影响）。 */
    override fun getChar(): Char = (readUnsigned(0x2).toInt() and 0xFFFF).toChar()

    /** 读取一个 Short（2 字节，受 [byteOrder] 影响）。 */
    override fun getShort(): Short = readUnsigned(0x2).toShort()

    /** 读取一个 Int（4 字节，受 [byteOrder] 影响）。 */
    override fun getInt(): Int = readUnsigned(0x4).toInt()

    /** 读取一个 Long（8 字节，受 [byteOrder] 影响）。 */
    override fun getLong(): Long = readUnsigned(0x8)

    /** 读取一个 Float（4 字节，按 IEEE 754 位模式）。 */
    override fun getFloat(): Float = Float.fromBits(getInt())

    /** 读取一个 Double（8 字节，按 IEEE 754 位模式）。 */
    override fun getDouble(): Double = Double.fromBits(getLong())

    /** 读取一个 [ByteFlags]（1 字节）。 */
    override fun getFlag(): ByteFlags = ByteFlags(getByte())

    /** 读取 [size] 个字节。 */
    override fun getByteArray(size: Int): ByteArray {
        requireSize(size)
        ensureReadable(size.toLong())
        val start = backingOffset + positionValue
        val result = backingArray.copyOfRange(start, start + size)
        positionValue += size
        return result
    }

    /** 读取 [size] 个 Char。 */
    override fun getCharArray(size: Int): CharArray {
        requireSize(size)
        ensureReadable(size.toLong() * 0x2)
        return CharArray(size) { getChar() }
    }

    /** 读取 [size] 个 Short。 */
    override fun getShortArray(size: Int): ShortArray {
        requireSize(size)
        ensureReadable(size.toLong() * 0x2)
        return ShortArray(size) { getShort() }
    }

    /** 读取 [size] 个 Int。 */
    override fun getIntArray(size: Int): IntArray {
        requireSize(size)
        ensureReadable(size.toLong() * 0x4)
        return IntArray(size) { getInt() }
    }

    /** 读取 [size] 个 Long。 */
    override fun getLongArray(size: Int): LongArray {
        requireSize(size)
        ensureReadable(size.toLong() * 0x8)
        return LongArray(size) { getLong() }
    }

    /** 读取 [size] 个 Float。 */
    override fun getFloatArray(size: Int): FloatArray {
        requireSize(size)
        ensureReadable(size.toLong() * 0x4)
        return FloatArray(size) { getFloat() }
    }

    /** 读取 [size] 个 Double。 */
    override fun getDoubleArray(size: Int): DoubleArray {
        requireSize(size)
        ensureReadable(size.toLong() * 0x8)
        return DoubleArray(size) { getDouble() }
    }

    /** 读取 [size] 个 Boolean。 */
    override fun getBooleanArray(size: Int): BooleanArray {
        requireSize(size)
        ensureReadable(size.toLong())
        return BooleanArray(size) { getBoolean() }
    }

    /**
     * 读取字符串（默认 UTF-8），格式为 `[varint 字节长度] + [字符集字节]`。
     *
     * @throws IllegalArgumentException 长度前缀为负数时抛出
     */
    override fun getString(charset: Charset): String {
        val length = getVarInt()
        require(length >= 0x0) { "非法的字符串长度: $length" }
        if (length == 0x0) {
            return ""
        }
        return charset.decode(getByteArray(length))
    }

    /** 读取 8 位 VarByte。 */
    fun getVarByte(): Byte = readVarByte { getByte() }

    /** 读取 8 位 VarUByte。 */
    fun getVarUByte(): UByte = readVarUByte { getByte() }

    /** 读取 VarShort。 */
    override fun getVarShort(): Short = readVarShort { getByte() }

    /** 读取 VarUShort。 */
    fun getVarUShort(): UShort = readVarUShort { getByte() }

    /** 读取 VarInt。 */
    override fun getVarInt(): Int = readVarInt { getByte() }

    /** 读取 VarUInt。 */
    fun getVarUInt(): UInt = readVarUInt { getByte() }

    /** 读取 VarLong。 */
    override fun getVarLong(): Long = readVarLong { getByte() }

    /** 读取 VarULong。 */
    fun getVarULong(): ULong = readVarULong { getByte() }

    /** 读取 [Instant]：`epochSeconds`（Long）+ `nanosecondsOfSecond`（Int）。 */
    override fun getInstant(): Instant = Instant.fromEpochSeconds(getLong(), getInt())

    /** 读取 [DateTime]，使用系统默认时区。 */
    override fun getDateTime(): DateTime = getDateTime(DateTime.systemDefaultZone)

    /** 读取 [DateTime]，使用指定时区。 */
    override fun getDateTime(zoneId: TimeZone): DateTime = DateTime.of(getInstant(), zoneId)

    /** 读取 [LocalDateTime]，使用系统默认时区。 */
    fun getLocalDateTime(): LocalDateTime = getLocalDateTime(DateTime.systemDefaultZone)

    /** 读取 [LocalDateTime]，使用指定时区。 */
    fun getLocalDateTime(zone: TimeZone): LocalDateTime = getDateTime(zone).toLocalDateTime()

    /** 读取项目自定义 UUID（原始 16 字节）。 */
    override fun getUUID(): UUID = UUID.fromByteArray(getByteArray(0x10))

    /**
     * 读取枚举值。
     *
     * 枚举实现 [ByteEnumInf] 时按首个枚举常量的值类型读取固定宽度数值；
     * 普通枚举按 4 字节 [Enum.ordinal] 读取。
     */
    override fun <E : Enum<E>> getEnum(enumConstants: Array<E>): E {
        if (enumConstants.isEmpty()) {
            throw IllegalArgumentException("枚举没有可用的枚举常量")
        }
        val firstEnum = enumConstants.first()
        return when (firstEnum) {
            is EnumByte -> {
                val value = getByte()
                enumConstants.firstOrNull { it is EnumByte && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is EnumUByte -> {
                val value = getByte().toUByte()
                enumConstants.firstOrNull { it is EnumUByte && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumShort -> {
                val value = getShort()
                enumConstants.firstOrNull { it is ByteEnumShort && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumUShort -> {
                val value = getShort().toUShort()
                enumConstants.firstOrNull { it is ByteEnumUShort && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumInt -> {
                val value = getInt()
                enumConstants.firstOrNull { it is ByteEnumInt && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumUInt -> {
                val value = getInt().toUInt()
                enumConstants.firstOrNull { it is ByteEnumUInt && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumLong -> {
                val value = getLong()
                enumConstants.firstOrNull { it is ByteEnumLong && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumULong -> {
                val value = getLong().toULong()
                enumConstants.firstOrNull { it is ByteEnumULong && it.byteEnumValue == value }
                    ?: throw IllegalArgumentException("未知的枚举值: $value")
            }

            is ByteEnumInf<*> -> {
                val rawValue: Any = when (val value = firstEnum.byteEnumValue) {
                    is Byte -> getByte()

                    is UByte -> getByte().toUByte()

                    is Short -> getShort()

                    is UShort -> getShort().toUShort()

                    is Int -> getInt()

                    is UInt -> getInt().toUInt()

                    is Long -> getLong()

                    is ULong -> getLong().toULong()

                    else -> throw IllegalArgumentException(
                        "不支持的 ByteEnumInf 值类型: ${value?.toString() ?: "null"}",
                    )
                }
                enumConstants.firstOrNull { it is ByteEnumInf<*> && it.byteEnumValue == rawValue }
                    ?: throw IllegalArgumentException("未知的枚举值: $rawValue")
            }

            else -> {
                val ordinal = getInt()
                if (ordinal !in enumConstants.indices) {
                    throw IllegalArgumentException("非法的枚举序号: $ordinal")
                }
                enumConstants[ordinal]
            }
        }
    }

    /** 写入一个 Byte。 */
    override fun putByte(byte: Byte): FixedByteBuffer = apply {
        ensureWritable(0x1)
        writeUnsigned(byte.toLong(), 0x1)
    }

    /** 写入一个 Boolean（`0x00` 或 `0x01`）。 */
    override fun putBoolean(boolean: Boolean): FixedByteBuffer = putByte(if (boolean) 0x1.toByte() else 0x0.toByte())

    /** 写入一个 Char（2 字节，受 [byteOrder] 影响）。 */
    override fun putChar(char: Char): FixedByteBuffer = apply {
        ensureWritable(0x2)
        writeUnsigned(char.code.toLong(), 0x2)
    }

    /** 写入一个 Short（2 字节，受 [byteOrder] 影响）。 */
    override fun putShort(short: Short): FixedByteBuffer = apply {
        ensureWritable(0x2)
        writeUnsigned(short.toLong(), 0x2)
    }

    /** 写入一个 Int（4 字节，受 [byteOrder] 影响）。 */
    override fun putInt(int: Int): FixedByteBuffer = apply {
        ensureWritable(0x4)
        writeUnsigned(int.toLong(), 0x4)
    }

    /** 写入一个 Long（8 字节，受 [byteOrder] 影响）。 */
    override fun putLong(long: Long): FixedByteBuffer = apply {
        ensureWritable(0x8)
        writeUnsigned(long, 0x8)
    }

    /** 写入一个 Float（4 字节，按 IEEE 754 位模式）。 */
    override fun putFloat(float: Float): FixedByteBuffer = putInt(float.toRawBits())

    /** 写入一个 Double（8 字节，按 IEEE 754 位模式）。 */
    override fun putDouble(double: Double): FixedByteBuffer = putLong(double.toRawBits())

    /** 写入一个 [ByteFlags]（1 字节）。 */
    override fun putFlag(flags: ByteFlags): FixedByteBuffer = putByte(flags.toByte())

    /** 写入字节数组。 */
    override fun putByteArray(byteArray: ByteArray): FixedByteBuffer = apply {
        ensureWritable(byteArray.size.toLong())
        byteArray.copyInto(backingArray, backingOffset + positionValue)
        positionValue += byteArray.size
    }

    /** 写入字节数组的 [offset, offset + length) 区间。 */
    override fun putByteArray(byteArray: ByteArray, offset: Int, length: Int): FixedByteBuffer = apply {
        require(offset >= 0x0 && length >= 0x0 && length <= byteArray.size - offset) {
            "offset=$offset, length=$length, size=${byteArray.size}"
        }
        ensureWritable(length.toLong())
        byteArray.copyInto(
            backingArray,
            destinationOffset = backingOffset + positionValue,
            startIndex = offset,
            endIndex = offset + length,
        )
        positionValue += length
    }

    /** 写入 [charArray]。 */
    override fun putCharArray(charArray: CharArray): FixedByteBuffer = apply {
        ensureWritable(charArray.size.toLong() * 0x2)
        charArray.forEach { putChar(it) }
    }

    /** 写入 [shortArray]。 */
    override fun putShortArray(shortArray: ShortArray): FixedByteBuffer = apply {
        ensureWritable(shortArray.size.toLong() * 0x2)
        shortArray.forEach { putShort(it) }
    }

    /** 写入 [intArray]。 */
    override fun putIntArray(intArray: IntArray): FixedByteBuffer = apply {
        ensureWritable(intArray.size.toLong() * 0x4)
        intArray.forEach { putInt(it) }
    }

    /** 写入 [longArray]。 */
    override fun putLongArray(longArray: LongArray): FixedByteBuffer = apply {
        ensureWritable(longArray.size.toLong() * 0x8)
        longArray.forEach { putLong(it) }
    }

    /** 写入 [floatArray]。 */
    override fun putFloatArray(floatArray: FloatArray): FixedByteBuffer = apply {
        ensureWritable(floatArray.size.toLong() * 0x4)
        floatArray.forEach { putFloat(it) }
    }

    /** 写入 [doubleArray]。 */
    override fun putDoubleArray(doubleArray: DoubleArray): FixedByteBuffer = apply {
        ensureWritable(doubleArray.size.toLong() * 0x8)
        doubleArray.forEach { putDouble(it) }
    }

    /** 写入 [booleanArray]。 */
    override fun putBooleanArray(booleanArray: BooleanArray): FixedByteBuffer = apply {
        ensureWritable(booleanArray.size.toLong())
        booleanArray.forEach { putBoolean(it) }
    }

    /** 写入字符串，格式为 `[varint 字节长度] + [字符集字节]`，默认 UTF-8。 */
    override fun putString(string: String, charset: Charset): FixedByteBuffer {
        val content = charset.encode(string)
        val lengthPrefix = content.size.toVarByteArray()
        ensureWritable(lengthPrefix.size.toLong() + content.size)
        putByteArray(lengthPrefix)
        putByteArray(content)
        return this
    }

    /** 写入 8 位 VarByte。 */
    fun putVarByte(value: Byte): FixedByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 8 位 VarUByte。 */
    fun putVarUByte(value: UByte): FixedByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 VarShort。 */
    override fun putVarShort(varShort: Short): FixedByteBuffer = putByteArray(varShort.toVarByteArray())

    /** 写入 VarUShort。 */
    fun putVarUShort(value: UShort): FixedByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 VarInt。 */
    override fun putVarInt(varInt: Int): FixedByteBuffer = putByteArray(varInt.toVarByteArray())

    /** 写入 VarUInt。 */
    fun putVarUInt(value: UInt): FixedByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 VarLong。 */
    override fun putVarLong(varLong: Long): FixedByteBuffer = putByteArray(varLong.toVarByteArray())

    /** 写入 VarULong。 */
    fun putVarULong(value: ULong): FixedByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 [Instant]：`epochSeconds`（Long）+ `nanosecondsOfSecond`（Int）。 */
    override fun putInstant(instant: Instant): FixedByteBuffer {
        putLong(instant.epochSeconds)
        putInt(instant.nanosecondsOfSecond)
        return this
    }

    /** 写入 [DateTime] 对应的瞬时时间。 */
    override fun putDateTime(dateTime: DateTime): FixedByteBuffer = putInstant(dateTime.toInstant())

    /** 写入 [LocalDateTime]（按系统默认时区转换为瞬时时间）。 */
    fun putLocalDateTime(localDateTime: LocalDateTime): FixedByteBuffer =
        putDateTime(DateTime.of(localDateTime, DateTime.systemDefaultZone))

    /** 写入项目自定义 UUID（原始 16 字节）。 */
    override fun putUUID(uuid: UUID): FixedByteBuffer = putByteArray(uuid.toByteArray())

    /**
     * 写入枚举值。
     *
     * 枚举实现 [ByteEnumInf] 时按其值类型写入固定宽度数值；普通枚举按 [Enum.ordinal] 写入 4 字节整数。
     */
    override fun putEnum(enumValue: Enum<*>): FixedByteBuffer = when (enumValue) {
        is EnumByte -> putByte(enumValue.byteEnumValue)

        is EnumUByte -> putByte(enumValue.byteEnumValue.toByte())

        is ByteEnumShort -> putShort(enumValue.byteEnumValue)

        is ByteEnumUShort -> putShort(enumValue.byteEnumValue.toShort())

        is ByteEnumInt -> putInt(enumValue.byteEnumValue)

        is ByteEnumUInt -> putInt(enumValue.byteEnumValue.toInt())

        is ByteEnumLong -> putLong(enumValue.byteEnumValue)

        is ByteEnumULong -> putLong(enumValue.byteEnumValue.toLong())

        is ByteEnumInf<*> -> when (val value = enumValue.byteEnumValue) {
            is Byte -> putByte(value)
            is UByte -> putByte(value.toByte())
            is Short -> putShort(value)
            is UShort -> putShort(value.toShort())
            is Int -> putInt(value)
            is UInt -> putInt(value.toInt())
            is Long -> putLong(value)
            is ULong -> putLong(value.toLong())
            else -> throw IllegalArgumentException("不支持的 ByteEnumInf 值类型: ${value?.toString() ?: "null"}")
        }

        else -> putInt(enumValue.ordinal)
    }

    /** 写入 [byteArray]，等价于 [putByteArray]。 */
    override fun put(byteArray: ByteArray): FixedByteBuffer = putByteArray(byteArray)

    override fun toString(): String =
        "FixedByteBuffer(capacity=$capacity, position=$position, limit=$limit, order=$byteOrder)"

    private fun requireSize(size: Int) {
        require(size >= 0x0) { "size 不能为负数: $size" }
    }

    private fun ensureReadable(byteCount: Long) {
        if (byteCount < 0x0L || byteCount > remaining) {
            throw BufferUnderflowException("剩余字节不足: 需要 $byteCount，实际 $remaining")
        }
    }

    private fun ensureWritable(byteCount: Long) {
        if (readOnly) {
            throw ReadOnlyBufferException("只读缓冲区不支持写入")
        }
        if (byteCount < 0x0L || byteCount > remaining) {
            throw BufferOverflowException("剩余空间不足: 需要 $byteCount，实际 $remaining")
        }
    }

    private fun readUnsigned(byteCount: Int): Long {
        ensureReadable(byteCount.toLong())
        val offset = backingOffset + positionValue
        var result = 0x0L
        if (byteOrder == ByteOrder.BIG_ENDIAN) {
            for (index in 0x0 until byteCount) {
                result = (result shl 0x8) or (backingArray[offset + index].toLong() and 0xFFL)
            }
        } else {
            for (index in byteCount - 0x1 downTo 0x0) {
                result = (result shl 0x8) or (backingArray[offset + index].toLong() and 0xFFL)
            }
        }
        positionValue += byteCount
        return result
    }

    private fun writeUnsigned(value: Long, byteCount: Int) {
        val offset = backingOffset + positionValue
        if (byteOrder == ByteOrder.BIG_ENDIAN) {
            for (index in 0x0 until byteCount) {
                val shift = 0x8 * (byteCount - 0x1 - index)
                backingArray[offset + index] = (value ushr shift).toByte()
            }
        } else {
            for (index in 0x0 until byteCount) {
                val shift = 0x8 * index
                backingArray[offset + index] = (value ushr shift).toByte()
            }
        }
        positionValue += byteCount
    }

    companion object {
        /** 分配固定容量的新缓冲区。 */
        fun allocate(capacity: Int, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): FixedByteBuffer {
            require(capacity >= 0x0) { "capacity 不能为负数: $capacity" }
            return FixedByteBuffer(ByteArray(capacity), 0x0, capacity, byteOrder)
        }

        /**
         * 零拷贝包装整个外部字节数组。
         *
         * 位置为 0、limit 为数组长度；读写的字节直接作用于 [array]。
         */
        fun wrap(array: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): FixedByteBuffer =
            FixedByteBuffer(array, 0x0, array.size, byteOrder)

        /**
         * 零拷贝包装外部字节数组的 `[offset, offset + length)` 窗口。
         *
         * 新缓冲区的 capacity 为 [length]，position 为 0，limit 为 [length]；
         * [backingArray] 返回完整数组，[backingOffset] 返回 [offset]。
         */
        fun wrap(
            array: ByteArray,
            offset: Int,
            length: Int,
            byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN,
        ): FixedByteBuffer {
            require(offset >= 0x0 && length >= 0x0 && length <= array.size - offset) {
                "offset=$offset, length=$length, size=${array.size}"
            }
            return FixedByteBuffer(array, offset, length, byteOrder)
        }
    }
}
