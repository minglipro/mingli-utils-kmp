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
import com.mingliqiye.utils.exception.BufferUnderflowException
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.uuid.UUID
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.io.Buffer
import kotlinx.io.EOFException
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.bytestring.ByteString
import kotlinx.io.readByteArray
import kotlinx.io.readIntLe
import kotlinx.io.readLongLe
import kotlinx.io.readShortLe
import kotlinx.io.snapshot
import kotlinx.io.writeIntLe
import kotlinx.io.writeLongLe
import kotlinx.io.writeShortLe
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic
import kotlin.time.Instant

/**
 * 基于 [kotlinx.io.Buffer] 的跨平台字节缓冲区包装。
 *
 * 本类采用队列语义：读取从缓冲区头部消耗字节，写入追加到尾部。
 * [buffer] 是底层 kotlinx.io 缓冲区，可直接交给 kotlinx.io 的 Source/Sink API 使用。
 *
 * 实现了 [BaseByteBuffer]，但本类仍是队列语义：`capacity`、`position`、`limit`、`mark`、`duplicate`、
 * `slice` 等 `java.nio` 风格视图操作不受支持，访问时会抛出 [UnsupportedOperationException]。
 * 多字节数值的读写遵循 [byteOrder]；字符串格式为 `[varint 字节长度] + [字符集字节]`。
 *
 * @param buffer 底层 kotlinx.io 缓冲区
 */
class ByteBuffer private constructor(
    /** 底层 kotlinx.io 缓冲区；直接操作它会绕过本类的字节序和读入越界包装。 */
    private val buffer: Buffer = Buffer(),
    /** 多字节数组和数值的字节序，默认大端。 */
    override var byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN,
) : BaseByteBuffer<ByteBuffer> {

    /** 使用给定字节数组创建缓冲区，数组内容会被复制到 kotlinx.io 缓冲区。 */
    private constructor(
        data: ByteArray,
        byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN,
    ) : this(Buffer().apply { write(data) })

    /** 使用给定不可变字节串创建缓冲区。 */
    private constructor(
        byteString: ByteString,
        byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN,
    ) : this(byteString.toByteArray())

    /** 当前剩余可读字节数。 */
    override val size: Long
        get() = buffer.size

    /** [size] 的别名，表示剩余可读字节数。 */
    override val remaining: Long
        get() = buffer.size

    /** 是否还有可读字节。 */
    override val hasRemaining: Boolean
        get() = buffer.size > 0x0L

    /** 是否为空。 */
    override val isEmpty: Boolean
        get() = buffer.size == 0x0L

    /** 是否非空。 */
    val isNotEmpty: Boolean
        get() = buffer.size > 0x0L

    override val capacity: Int
        get() = unsupported("capacity")

    override val position: Int
        get() = unsupported("position")

    override val limit: Int
        get() = unsupported("limit")

    override val mark: Int
        get() = unsupported("mark")

    override val hasArray: Boolean
        get() = false

    override val array: ByteArray
        get() = unsupported("array")

    override val arrayOffset: Int
        get() = unsupported("arrayOffset")

    override val isReadOnly: Boolean
        get() = false

    override val isDirect: Boolean
        get() = false

    override fun duplicate(): ByteBuffer = unsupported("duplicate")

    override fun slice(): ByteBuffer = unsupported("slice")

    override fun asReadOnly(): ByteBuffer = unsupported("asReadOnly")

    override fun position(newPosition: Int): ByteBuffer = unsupported("position")

    override fun limit(newLimit: Int): ByteBuffer = unsupported("limit")

    override fun mark(): ByteBuffer = unsupported("mark")

    override fun resetMark(): ByteBuffer = unsupported("resetMark")

    override fun flip(): ByteBuffer = unsupported("flip")

    override fun rewind(): ByteBuffer = unsupported("rewind")

    override fun compact(): ByteBuffer = unsupported("compact")

    override fun skip(bytes: Int): ByteBuffer = skip(bytes.toLong())

    override fun jumpTo(newPosition: Int): ByteBuffer = unsupported("jumpTo")

    override fun rewindToStart(): ByteBuffer = unsupported("rewindToStart")

    override fun jumpToEnd(): ByteBuffer = unsupported("jumpToEnd")

    override fun toByteBuffer(): ByteBuffer = copy()

    /** 是否大端序。 */
    override val isBigEndian: Boolean
        get() = byteOrder == ByteOrder.BIG_ENDIAN

    /** 是否小端序。 */
    override val isLittleEndian: Boolean
        get() = byteOrder == ByteOrder.LITTLE_ENDIAN

    /** 返回当前字节序。 */
    override fun order(): ByteOrder = byteOrder

    /** 设置字节序并返回当前实例。 */
    override fun order(byteOrder: ByteOrder): ByteBuffer = apply { this.byteOrder = byteOrder }

    /** 丢弃所有剩余字节。 */
    override fun clear(): ByteBuffer = apply { buffer.clear() }

    /**
     * 跳过 [byteCount] 个字节。
     *
     * @throws BufferUnderflowException 剩余字节不足时抛出
     */
    fun skip(byteCount: Long): ByteBuffer = apply { readBuffer { this.skip(byteCount) } }

    /** 返回当前剩余内容的独立副本，不消耗当前缓冲区。 */
    fun copy(): ByteBuffer = ByteBuffer(buffer.copy()).also { it.byteOrder = byteOrder }

    /** 返回当前剩余内容的字节数组副本，不消耗当前缓冲区。 */
    override fun toByteArray(): ByteArray = buffer.snapshot().toByteArray()

    /** 返回当前剩余内容的 [ByteString] 快照，不消耗当前缓冲区。 */
    fun toByteString(): ByteString = buffer.snapshot()

    /**
     * 将当前内容写入 [sink]，不消耗当前缓冲区。
     *
     * 如需写入后清空当前缓冲区，请使用 [transferTo]。
     */
    fun writeTo(sink: RawSink) {
        if (buffer.size == 0x0L) {
            return
        }
        sink.write(buffer.copy(), buffer.size)
    }

    /** 将当前缓冲区内容全部写入 [sink]，并消耗当前缓冲区的全部字节。 */
    fun transferTo(sink: RawSink): Long = buffer.transferTo(sink)

    /** 从 [source] 读取全部内容并追加到当前缓冲区，返回读取的字节数。 */
    fun transferFrom(source: RawSource): Long = buffer.transferFrom(source)

    /**
     * 读取一个 Byte。
     *
     * @throws BufferUnderflowException 剩余字节不足时抛出
     */
    override fun getByte(): Byte = readBuffer { readByte() }

    /**
     * 读取一个 Boolean（`0x00` 为 false，`0x01` 为 true）。
     *
     * @throws IllegalArgumentException 字节不是 `0x00` 或 `0x01` 时抛出
     * @throws BufferUnderflowException 剩余字节不足时抛出
     */
    override fun getBoolean(): Boolean = when (val value = getByte()) {
        0x0.toByte() -> false
        0x1.toByte() -> true
        else -> throw IllegalArgumentException("Not a boolean: $value")
    }

    /** 读取一个 Char（2 字节，受 [byteOrder] 影响）。 */
    override fun getChar(): Char = (getShort().toInt() and 0xFFFF).toChar()

    /** 读取一个 Short（2 字节，受 [byteOrder] 影响）。 */
    override fun getShort(): Short = readBuffer {
        when (byteOrder) {
            ByteOrder.BIG_ENDIAN -> readShort()
            ByteOrder.LITTLE_ENDIAN -> readShortLe()
        }
    }

    /** 读取一个 Int（4 字节，受 [byteOrder] 影响）。 */
    override fun getInt(): Int = readBuffer {
        when (byteOrder) {
            ByteOrder.BIG_ENDIAN -> readInt()
            ByteOrder.LITTLE_ENDIAN -> readIntLe()
        }
    }

    /** 读取一个 Long（8 字节，受 [byteOrder] 影响）。 */
    override fun getLong(): Long = readBuffer {
        when (byteOrder) {
            ByteOrder.BIG_ENDIAN -> readLong()
            ByteOrder.LITTLE_ENDIAN -> readLongLe()
        }
    }

    /** 读取一个 Float（4 字节，按 IEEE 754 位模式）。 */
    override fun getFloat(): Float = Float.fromBits(getInt())

    /** 读取一个 Double（8 字节，按 IEEE 754 位模式）。 */
    override fun getDouble(): Double = Double.fromBits(getLong())

    /** 读取一个 [ByteFlags]（1 字节）。 */
    override fun getFlag(): ByteFlags = ByteFlags(getByte())

    /**
     * 读取 [size] 个字节。
     *
     * @throws IllegalArgumentException [size] 为负数时抛出
     * @throws BufferUnderflowException 剩余字节不足时抛出
     */
    override fun getByteArray(size: Int): ByteArray {
        require(size >= 0x0) { "size 不能为负数: $size" }
        return readBuffer { readByteArray(size) }
    }

    /** 读取 [size] 个 Char。 */
    override fun getCharArray(size: Int): CharArray = CharArray(requireSize(size)) { getChar() }

    /** 读取 [size] 个 Short。 */
    override fun getShortArray(size: Int): ShortArray = ShortArray(requireSize(size)) { getShort() }

    /** 读取 [size] 个 Int。 */
    override fun getIntArray(size: Int): IntArray = IntArray(requireSize(size)) { getInt() }

    /** 读取 [size] 个 Long。 */
    override fun getLongArray(size: Int): LongArray = LongArray(requireSize(size)) { getLong() }

    /** 读取 [size] 个 Float。 */
    override fun getFloatArray(size: Int): FloatArray = FloatArray(requireSize(size)) { getFloat() }

    /** 读取 [size] 个 Double。 */
    override fun getDoubleArray(size: Int): DoubleArray = DoubleArray(requireSize(size)) { getDouble() }

    /** 读取 [size] 个 Boolean。 */
    override fun getBooleanArray(size: Int): BooleanArray = BooleanArray(requireSize(size)) { getBoolean() }

    /**
     * 读取字符串（默认 UTF-8），格式为 `[varint 字节长度] + [字符集字节]`。
     *
     * @throws IllegalArgumentException 长度前缀为负数时抛出
     * @throws BufferUnderflowException 剩余字节不足时抛出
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
     * 枚举实现 [ByteEnumInf] 时，按首个枚举常量的 `byteEnumValue` 实际类型读取固定宽度数值；
     * 未实现 [ByteEnumInf] 的普通枚举按 4 字节 [Enum.ordinal] 读取。
     *
     * @throws IllegalArgumentException 枚举为空、值或序号非法时抛出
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
    override fun putByte(byte: Byte): ByteBuffer = apply { buffer.writeByte(byte) }

    /** 写入一个 Boolean（`0x00` 或 `0x01`）。 */
    override fun putBoolean(boolean: Boolean): ByteBuffer = putByte(if (boolean) 0x1.toByte() else 0x0.toByte())

    /** 写入一个 Char（2 字节，受 [byteOrder] 影响）。 */
    override fun putChar(char: Char): ByteBuffer = putShort(char.code.toShort())

    /** 写入一个 Short（2 字节，受 [byteOrder] 影响）。 */
    override fun putShort(short: Short): ByteBuffer = apply {
        when (byteOrder) {
            ByteOrder.BIG_ENDIAN -> buffer.writeShort(short)
            ByteOrder.LITTLE_ENDIAN -> buffer.writeShortLe(short)
        }
    }

    /** 写入一个 Int（4 字节，受 [byteOrder] 影响）。 */
    override fun putInt(int: Int): ByteBuffer = apply {
        when (byteOrder) {
            ByteOrder.BIG_ENDIAN -> buffer.writeInt(int)
            ByteOrder.LITTLE_ENDIAN -> buffer.writeIntLe(int)
        }
    }

    /** 写入一个 Long（8 字节，受 [byteOrder] 影响）。 */
    override fun putLong(long: Long): ByteBuffer = apply {
        when (byteOrder) {
            ByteOrder.BIG_ENDIAN -> buffer.writeLong(long)
            ByteOrder.LITTLE_ENDIAN -> buffer.writeLongLe(long)
        }
    }

    /** 写入一个 Float（4 字节，按 IEEE 754 位模式）。 */
    override fun putFloat(float: Float): ByteBuffer = putInt(float.toRawBits())

    /** 写入一个 Double（8 字节，按 IEEE 754 位模式）。 */
    override fun putDouble(double: Double): ByteBuffer = putLong(double.toRawBits())

    /** 写入一个 [ByteFlags]（1 字节）。 */
    override fun putFlag(flags: ByteFlags): ByteBuffer = putByte(flags.toByte())

    /** 写入字节数组。 */
    override fun putByteArray(byteArray: ByteArray): ByteBuffer = apply { buffer.write(byteArray) }

    /** 写入字节数组的 [offset, offset + length) 区间。 */
    override fun putByteArray(byteArray: ByteArray, offset: Int, length: Int): ByteBuffer = apply {
        require(offset >= 0x0 && length >= 0x0 && length <= byteArray.size - offset) {
            "offset=$offset, length=$length, size=${byteArray.size}"
        }
        buffer.write(byteArray, offset, offset + length)
    }

    /** 写入 [size] 个 Char。 */
    override fun putCharArray(charArray: CharArray): ByteBuffer {
        charArray.forEach { putChar(it) }
        return this
    }

    /** 写入 [shortArray]。 */
    override fun putShortArray(shortArray: ShortArray): ByteBuffer {
        shortArray.forEach { putShort(it) }
        return this
    }

    /** 写入 [intArray]。 */
    override fun putIntArray(intArray: IntArray): ByteBuffer {
        intArray.forEach { putInt(it) }
        return this
    }

    /** 写入 [longArray]。 */
    override fun putLongArray(longArray: LongArray): ByteBuffer {
        longArray.forEach { putLong(it) }
        return this
    }

    /** 写入 [floatArray]。 */
    override fun putFloatArray(floatArray: FloatArray): ByteBuffer {
        floatArray.forEach { putFloat(it) }
        return this
    }

    /** 写入 [doubleArray]。 */
    override fun putDoubleArray(doubleArray: DoubleArray): ByteBuffer {
        doubleArray.forEach { putDouble(it) }
        return this
    }

    /** 写入 [booleanArray]，每个元素占 1 字节。 */
    override fun putBooleanArray(booleanArray: BooleanArray): ByteBuffer {
        booleanArray.forEach { putBoolean(it) }
        return this
    }

    /** 写入字符串，格式为 `[varint 字节长度] + [字符集字节]`，默认 UTF-8。 */
    override fun putString(string: String, charset: Charset): ByteBuffer {
        val content = charset.encode(string)
        putVarInt(content.size)
        putByteArray(content)
        return this
    }

    /** 写入 8 位 VarByte。 */
    fun putVarByte(value: Byte): ByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 8 位 VarUByte。 */
    fun putVarUByte(value: UByte): ByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 VarShort。 */
    override fun putVarShort(varShort: Short): ByteBuffer = putByteArray(varShort.toVarByteArray())

    /** 写入 VarUShort。 */
    fun putVarUShort(value: UShort): ByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 VarInt。 */
    override fun putVarInt(varInt: Int): ByteBuffer = putByteArray(varInt.toVarByteArray())

    /** 写入 VarUInt。 */
    fun putVarUInt(value: UInt): ByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 VarLong。 */
    override fun putVarLong(varLong: Long): ByteBuffer = putByteArray(varLong.toVarByteArray())

    /** 写入 VarULong。 */
    fun putVarULong(value: ULong): ByteBuffer = putByteArray(value.toVarByteArray())

    /** 写入 [Instant]：`epochSeconds`（Long）+ `nanosecondsOfSecond`（Int）。 */
    override fun putInstant(instant: Instant): ByteBuffer {
        putLong(instant.epochSeconds)
        putInt(instant.nanosecondsOfSecond)
        return this
    }

    /** 写入 [DateTime] 对应的瞬时时间。 */
    override fun putDateTime(dateTime: DateTime): ByteBuffer = putInstant(dateTime.toInstant())

    /** 写入 [LocalDateTime]（按系统默认时区转换为瞬时时间）。 */
    fun putLocalDateTime(localDateTime: LocalDateTime): ByteBuffer =
        putDateTime(DateTime.of(localDateTime, DateTime.systemDefaultZone))

    /** 写入项目自定义 UUID（原始 16 字节）。 */
    override fun putUUID(uuid: UUID): ByteBuffer = putByteArray(uuid.toByteArray())

    /**
     * 写入枚举值。
     *
     * 枚举实现 [ByteEnumInf] 时，按其 `byteEnumValue` 的实际类型写入固定宽度数值；
     * 未实现 [ByteEnumInf] 的普通枚举按 [Enum.ordinal] 写入 4 字节整数。
     */
    override fun putEnum(enumValue: Enum<*>): ByteBuffer = when (enumValue) {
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

    /**
     * 将 [source] 的当前全部内容复制到当前缓冲区尾部，不消耗 [source]。
     */
    fun put(source: ByteBuffer): ByteBuffer = apply {
        val sourceCopy = source.buffer.copy()
        buffer.write(sourceCopy, sourceCopy.size)
    }

    /** 写入 [byteArray]，等价于 [putByteArray]。 */
    override fun put(byteArray: ByteArray): ByteBuffer = putByteArray(byteArray)

    override fun toString(): String = "ByteBuffer(size=$size, byteOrder=$byteOrder)"

    private fun unsupported(name: String): Nothing = throw UnsupportedOperationException("ByteBuffer 不支持 $name")

    private fun requireSize(size: Int): Int {
        require(size >= 0x0) { "size 不能为负数: $size" }
        return size
    }

    /**
     * 执行底层 kotlinx.io 读取，并将 EOFException 转换为 [BufferUnderflowException]。
     */
    private inline fun <T> readBuffer(block: Buffer.() -> T): T = try {
        buffer.block()
    } catch (error: EOFException) {
        throw BufferUnderflowException(error.message)
    }

    companion object {
        /** 创建空缓冲区。 */
        @JvmStatic
        @JvmOverloads
        fun empty(byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteBuffer = ByteBuffer(Buffer(), byteOrder)

        /** 使用字节数组创建缓冲区，零拷贝。 */
        @JvmOverloads
        fun wrap(byteArray: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): FixedByteBuffer =
            FixedByteBuffer.wrap(byteArray, byteOrder)

        /** 创建固定大小的Buffer。 */
        @JvmOverloads
        fun allocate(capacity: Int, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): FixedByteBuffer =
            FixedByteBuffer.allocate(capacity, byteOrder)

        /** 包装已有 kotlinx.io 缓冲区。 */
        @JvmOverloads
        fun wrap(buffer: Buffer, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteBuffer =
            ByteBuffer(buffer, byteOrder)

        /** 使用字节数组创建缓冲区，数组内容会被复制。 */
        @JvmOverloads
        fun wrap(byteString: ByteString, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteBuffer =
            ByteBuffer(byteString, byteOrder)
    }
}
