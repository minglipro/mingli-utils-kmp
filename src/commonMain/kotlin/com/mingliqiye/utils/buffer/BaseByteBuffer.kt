/*
 * Copyright 2026 mingliqiye
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ProjectName mingli-utils
 * ModuleName mingli-utils.main
 * CurrentFile BaseByteBuffer.kt
 * LastUpdate 2026-12-24 14:55:51
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.buffer

import com.mingliqiye.utils.bytes.ByteFlags
import com.mingliqiye.utils.bytes.ByteOrder
import com.mingliqiye.utils.bytes.Charset
import com.mingliqiye.utils.bytes.Charsets
import com.mingliqiye.utils.bytes.toVarByteArray
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.uuid.UUID
import kotlinx.datetime.TimeZone
import kotlinx.io.Sink
import kotlin.reflect.KClass
import kotlin.time.Instant

/**
 * 字节缓冲区接口。
 *
 * 统一提供缓冲区状态、基础类型/数组/字符串/时间/UUID/对象读写，以及 position/limit/mark 等控制能力；
 * 写入方法、读取控制方法和字节序/清空方法均返回当前实现类型 [T]，便于链式调用。
 * 实现不支持某操作时应抛出 [UnsupportedOperationException]。
 *
 * 支持读写切换、链式调用，以及基础类型、数组、字符串、时间、UUID、标志位等数据读写。
 * 数组按原始字节读写、不带长度前缀；字符串带 varint 长度前缀。
 * 实例由各实现的 `allocate`、`wrap` 或 `empty` 工厂创建。
 *
 * @param T 具体实现类型（self type），使链式方法返回实际实现类型
 */
interface BaseByteBuffer<T : BaseByteBuffer<T>> {
    /**
     * 缓冲区总容量。
     */
    val capacity: Int

    /**
     * 当前读写位置。
     */
    val position: Int

    /**
     * 返回缓冲区总容量，等价于 [capacity] 属性。
     */
    fun capacity(): Int = capacity

    /**
     * 返回当前读写位置，等价于 [position] 属性。
     */
    fun position(): Int = position

    /**
     * 缓冲区是否为空：没有剩余可读字节。
     */
    val isEmpty: Boolean
        get() = !hasRemaining

    /**
     * 当前字节序。
     */
    val byteOrder: ByteOrder

    /**
     * 是否为大端字节序。
     */
    val isBigEndian: Boolean
        get() = byteOrder == ByteOrder.BIG_ENDIAN

    /**
     * 是否为小端字节序。
     */
    val isLittleEndian: Boolean
        get() = byteOrder == ByteOrder.LITTLE_ENDIAN

    /**
     * 返回当前字节序。
     *
     * 与 [byteOrder] 属性等价；保留该方法便于与旧接口及 Java 调用方兼容。
     */
    fun order(): ByteOrder = byteOrder

    /**
     * 返回使用指定字节序的对象。
     *
     * 缓冲区实现通常直接修改当前对象并返回自身；字节序不可变的流实现会返回共享底层流的新实例。
     *
     * @param byteOrder 新的字节序
     * @return 使用指定字节序的对象
     */
    fun order(byteOrder: ByteOrder): T

    /**
     * 切换为大端字节序。
     *
     * @return 当前对象，支持链式调用
     */
    fun asBigEndian(): T = order(ByteOrder.BIG_ENDIAN)

    /**
     * 切换为小端字节序。
     *
     * @return 当前对象，支持链式调用
     */
    fun asLittleEndian(): T = order(ByteOrder.LITTLE_ENDIAN)

    /**
     * 清空缓冲区，恢复到可重新写入的初始状态。
     *
     * 通常等价于 `position = 0`、`limit = capacity`，并按实现清除标记。
     *
     * @return 当前对象，支持链式调用
     */
    fun clear(): T

    /**
     * 返回当前位置到 limit 之间内容的字节数组副本，不改变 position。
     *
     * 写入完成后如需提取全部已写内容，请先调用 [flip] 或设置 limit。
     *
     * @return 新字节数组；修改返回值不应影响缓冲区
     */
    fun toByteArray(): ByteArray

    /**
     * 返回包含当前位置到 limit 之间内容的 [ByteBuffer]，不改变当前 position；
     * 字节序与当前缓冲区一致。
     *
     * @return 包含剩余内容的 ByteBuffer 副本
     */
    fun toByteBuffer(): ByteBuffer

    // -------------------------------------------------------------------------
    // 读取状态
    // -------------------------------------------------------------------------

    /**
     * 剩余可读字节数。
     */
    val remaining: Long
        get() = limit.toLong() - position.toLong()

    /**
     * 是否还有可读字节。
     */
    val hasRemaining: Boolean
        get() = remaining > 0x0L

    /**
     * 返回剩余可读字节数，等价于 [remaining] 属性。
     */
    fun remaining(): Long = remaining

    /**
     * 返回是否还有可读字节，等价于 [hasRemaining] 属性。
     */
    fun hasRemaining(): Boolean = hasRemaining

    /**
     * 读取上限位置。
     */
    val limit: Int

    /**
     * 返回读取上限位置，等价于 [limit] 属性。
     */
    fun limit(): Int = limit

    /**
     * 当前标记位置；未设置标记时返回 `-1`。
     *
     * 标记由各实现维护，[mark] / [resetMark] / [position] / [limit] / [clear] / [flip] / [rewind] / [compact]
     * 等操作会同步更新该属性。直接操作底层存储可能导致属性与实际标记不同步。
     */
    val mark: Int
        get() = -1

    /**
     * 是否具有可访问的底层数组。
     */
    val hasArray: Boolean

    /**
     * 返回是否具有可访问的底层数组，等价于 [hasArray] 属性。
     */
    fun hasArray(): Boolean = hasArray

    /**
     * 底层数组；仅在 [hasArray] 为 `true` 时可用。
     */
    val array: ByteArray

    /**
     * 返回底层数组，等价于 [array] 属性。
     */
    fun array(): ByteArray = array

    /**
     * 底层数组中的起始偏移量。
     */
    val arrayOffset: Int

    /**
     * 返回底层数组中的起始偏移量，等价于 [arrayOffset] 属性。
     */
    fun arrayOffset(): Int = arrayOffset

    /**
     * 是否只读。
     */
    val isReadOnly: Boolean

    /**
     * 是否直接缓冲区。
     */
    val isDirect: Boolean

    /**
     * 缓冲区是否已写满（`position == capacity`）。
     */
    val isFull: Boolean
        get() = position == capacity

    /**
     * 当前位置是否处于 limit 之前。
     */
    val isWithinLimit: Boolean
        get() = position < limit

    /**
     * 当前位置是否恰好到达 limit。
     */
    val isAtLimit: Boolean
        get() = position == limit

    /**
     * 读取一个字节。
     */
    fun getByte(): Byte

    /**
     * 读取一个布尔值（1 字节）。
     */
    fun getBoolean(): Boolean

    /**
     * 读取一个字符（2 字节）。
     */
    fun getChar(): Char

    /**
     * 读取一个短整数（2 字节）。
     */
    fun getShort(): Short

    /**
     * 读取一个整数（4 字节）。
     */
    fun getInt(): Int

    /**
     * 读取一个长整数（8 字节）。
     */
    fun getLong(): Long

    /**
     * 读取一个单精度浮点数（4 字节）。
     */
    fun getFloat(): Float

    /**
     * 读取一个双精度浮点数（8 字节）。
     */
    fun getDouble(): Double

    /**
     * 读取标志位对象（1 字节）。
     */
    fun getFlag(): ByteFlags

    /**
     * 读取指定长度的原始字节数组（不读取长度前缀）。
     *
     * @param size 要读取的字节数
     */
    fun getByteArray(size: Int): ByteArray

    /**
     * 读取指定长度的字符数组（每个字符 2 字节，不读取长度前缀）。
     *
     * @param size 要读取的字符个数
     */
    fun getCharArray(size: Int): CharArray

    /**
     * 读取指定长度的短整数数组（不读取长度前缀）。
     *
     * @param size 要读取的元素个数
     */
    fun getShortArray(size: Int): ShortArray

    /**
     * 读取指定长度的整数数组（不读取长度前缀）。
     *
     * @param size 要读取的元素个数
     */
    fun getIntArray(size: Int): IntArray

    /**
     * 读取指定长度的长整数数组（不读取长度前缀）。
     *
     * @param size 要读取的元素个数
     */
    fun getLongArray(size: Int): LongArray

    /**
     * 读取指定长度的单精度浮点数数组（不读取长度前缀）。
     *
     * @param size 要读取的元素个数
     */
    fun getFloatArray(size: Int): FloatArray

    /**
     * 读取指定长度的双精度浮点数数组（不读取长度前缀）。
     *
     * @param size 要读取的元素个数
     */
    fun getDoubleArray(size: Int): DoubleArray

    /**
     * 读取指定长度的布尔数组（不读取长度前缀）。
     *
     * @param size 要读取的元素个数
     */
    fun getBooleanArray(size: Int): BooleanArray

    /**
     * 读取字符串（UTF-8，格式为 `[varint 字节长度] + [UTF-8 字节]`）。
     *
     * @return 读取到的字符串
     */
    fun getString(): String = getString(Charsets.UTF_8)

    /**
     * 读取指定字符集的字符串（格式为 `[varint 字节长度] + [字符集字节]`）。
     *
     * @param charset 字符集
     * @return 读取到的字符串
     */
    fun getString(charset: Charset): String

    /**
     * 读取可变长度短整数。
     */
    fun getVarShort(): Short

    /**
     * 读取可变长度整数。
     */
    fun getVarInt(): Int

    /**
     * 读取可变长度长整数。
     */
    fun getVarLong(): Long

    /**
     * 读取时间戳（8 字节秒 + 4 字节纳秒）。
     */
    fun getInstant(): Instant

    /**
     * 读取当前系统时区的 [com.mingliqiye.utils.time.DateTime]。
     *
     * @return 读取到的时间
     */
    fun getDateTime(): DateTime = getDateTime(DateTime.systemDefaultZone)

    /**
     * 读取指定时区的 [DateTime]。
     *
     * @param zoneId 时区
     * @return 读取到的时间
     */
    fun getDateTime(zoneId: TimeZone): DateTime

    /**
     * 读取项目自定义 UUID（原始 16 字节）。
     *
     * @return 读取到的 UUID
     */
    fun getUUID(): UUID

    /**
     * 复制当前缓冲区视图，position、limit、mark 等内容互相独立。
     *
     * @return 新的读取视图
     */
    fun duplicate(): T

    /**
     * 以当前 position 为起点创建切片视图。
     *
     * @return 新的读取视图
     */
    fun slice(): T

    /**
     * 创建只读视图。
     *
     * @return 只读的读取视图
     */
    fun asReadOnly(): T

    /**
     * 设置读取位置。
     *
     * @param newPosition 新位置
     * @return 当前对象，支持链式调用
     */
    fun position(newPosition: Int): T

    /**
     * 设置读取上限。
     *
     * @param newLimit 新 limit
     * @return 当前对象，支持链式调用
     */
    fun limit(newLimit: Int): T

    /**
     * 在当前 position 处设置标记。
     *
     * @return 当前对象，支持链式调用
     */
    fun mark(): T

    /**
     * 恢复到 [mark] 设置的位置。
     *
     * 标记恢复方法命名为 `resetMark`，避免与部分实现的 `reset` 语义冲突。
     *
     * @return 当前对象，支持链式调用
     * @throws com.mingliqiye.utils.exception.InvalidMarkException 如果没有标记
     */
    fun resetMark(): T

    /**
     * 切换到读取模式：`limit = position`，然后 `position = 0`。
     *
     * @return 当前对象，支持链式调用
     */
    fun flip(): T

    /**
     * 重置读取位置为 0，limit 保持不变。
     *
     * @return 当前对象，支持链式调用
     */
    fun rewind(): T

    /**
     * 压缩缓冲区：把未读数据移动到开头，position 设为剩余字节数，limit 设为容量。
     *
     * @return 当前对象，支持链式调用
     */
    fun compact(): T

    /**
     * 跳过指定字节数，相当于 `position += bytes`。
     *
     * @param bytes 要跳过的字节数
     * @return 当前对象，支持链式调用
     */
    fun skip(bytes: Int): T

    /**
     * 跳转到指定位置。
     *
     * @param newPosition 目标位置
     * @return 当前对象，支持链式调用
     */
    fun jumpTo(newPosition: Int): T

    /**
     * 回到开头（position = 0）。
     *
     * @return 当前对象，支持链式调用
     */
    fun rewindToStart(): T

    /**
     * 跳到末尾（position = limit）。
     *
     * @return 当前对象，支持链式调用
     */
    fun jumpToEnd(): T

    // -------------------------------------------------------------------------
    // 写入能力
    // -------------------------------------------------------------------------

    /**
     * 当前已写入的字节数，等价于 [position]。
     */
    val size: Long
        get() = position.toLong()

    /**
     * 返回当前已写入的字节数，等价于 [size] 属性。
     */
    fun size(): Long = size

    /**
     * 写入一个字节。
     *
     * @param byte 要写入的字节
     * @return 当前对象，支持链式调用
     */
    fun putByte(byte: Byte): T

    /**
     * 写入一个布尔值（1 字节，`0` 表示 `false`，`1` 表示 `true`）。
     *
     * @param boolean 要写入的布尔值
     * @return 当前对象，支持链式调用
     */
    fun putBoolean(boolean: Boolean): T

    /**
     * 写入一个字符（2 字节）。
     *
     * @param char 要写入的字符
     * @return 当前对象，支持链式调用
     */
    fun putChar(char: Char): T

    /**
     * 写入一个短整数（2 字节）。
     *
     * @param short 要写入的短整数
     * @return 当前对象，支持链式调用
     */
    fun putShort(short: Short): T

    /**
     * 写入一个整数（4 字节）。
     *
     * @param int 要写入的整数
     * @return 当前对象，支持链式调用
     */
    fun putInt(int: Int): T

    /**
     * 写入一个长整数（8 字节）。
     *
     * @param long 要写入的长整数
     * @return 当前对象，支持链式调用
     */
    fun putLong(long: Long): T

    /**
     * 写入一个单精度浮点数（4 字节）。
     *
     * @param float 要写入的浮点数
     * @return 当前对象，支持链式调用
     */
    fun putFloat(float: Float): T

    /**
     * 写入一个双精度浮点数（8 字节）。
     *
     * @param double 要写入的浮点数
     * @return 当前对象，支持链式调用
     */
    fun putDouble(double: Double): T

    /**
     * 写入标志位对象（1 字节）。
     *
     * @param flags 要写入的标志位
     * @return 当前对象，支持链式调用
     */
    fun putFlag(flags: ByteFlags): T

    /**
     * 写入字节数组的指定区间（原始字节，不写长度前缀）。
     *
     * @param byteArray 要写入的字节数组
     * @param offset 起始偏移量
     * @param length 写入长度
     * @return 当前对象，支持链式调用
     */
    fun putByteArray(byteArray: ByteArray, offset: Int, length: Int): T

    /**
     * 写入完整字节数组（原始字节，不写长度前缀）。
     *
     * @param byteArray 要写入的字节数组
     * @return 当前对象，支持链式调用
     */
    fun putByteArray(byteArray: ByteArray): T = putByteArray(byteArray, 0, byteArray.size)

    /**
     * 从指定偏移写入到字节数组末尾（原始字节，不写长度前缀）。
     *
     * @param byteArray 要写入的字节数组
     * @param offset 起始偏移量
     * @return 当前对象，支持链式调用
     */
    fun putByteArray(byteArray: ByteArray, offset: Int): T = putByteArray(byteArray, offset, byteArray.size - offset)

    /**
     * 按初始化函数生成指定长度的字节数组并写入（原始字节，不写长度前缀）。
     *
     * @param size 要生成的字节数
     * @param init 初始化函数，根据索引生成每个字节
     * @return 当前对象，支持链式调用
     */
    fun putByteArray(size: Int, init: (Int) -> Byte): T = putByteArray(ByteArray(size, init))

    /**
     * 写入字符数组（每个字符 2 字节，不写长度前缀）。
     *
     * @param charArray 要写入的字符数组
     * @return 当前对象，支持链式调用
     */
    fun putCharArray(charArray: CharArray): T

    /**
     * 写入短整数数组（不写长度前缀）。
     *
     * @param shortArray 要写入的短整数数组
     * @return 当前对象，支持链式调用
     */
    fun putShortArray(shortArray: ShortArray): T

    /**
     * 写入整数数组（不写长度前缀）。
     *
     * @param intArray 要写入的整数数组
     * @return 当前对象，支持链式调用
     */
    fun putIntArray(intArray: IntArray): T

    /**
     * 写入长整数数组（不写长度前缀）。
     *
     * @param longArray 要写入的长整数数组
     * @return 当前对象，支持链式调用
     */
    fun putLongArray(longArray: LongArray): T

    /**
     * 写入单精度浮点数数组（不写长度前缀）。
     *
     * @param floatArray 要写入的单精度浮点数数组
     * @return 当前对象，支持链式调用
     */
    fun putFloatArray(floatArray: FloatArray): T

    /**
     * 写入双精度浮点数数组（不写长度前缀）。
     *
     * @param doubleArray 要写入的双精度浮点数数组
     * @return 当前对象，支持链式调用
     */
    fun putDoubleArray(doubleArray: DoubleArray): T

    /**
     * 写入布尔数组（每个布尔值 1 字节，不写长度前缀）。
     *
     * @param booleanArray 要写入的布尔数组
     * @return 当前对象，支持链式调用
     */
    fun putBooleanArray(booleanArray: BooleanArray): T

    /**
     * 写入字符串，格式为 `[varint 字节长度] + [字符集字节]`。
     *
     * @param string 要写入的字符串
     * @param charset 字符集
     * @return 当前对象，支持链式调用
     */
    fun putString(string: String, charset: Charset): T

    /**
     * 以 UTF-8 写入字符串。
     *
     * @param string 要写入的字符串
     * @return 当前对象，支持链式调用
     */
    fun putString(string: String): T = putString(string, Charsets.UTF_8)

    /**
     * 写入可变长度短整数。
     *
     * @param varShort 要写入的值
     * @return 当前对象，支持链式调用
     */
    fun putVarShort(varShort: Short): T

    /**
     * 写入可变长度整数。
     *
     * @param varInt 要写入的值
     * @return 当前对象，支持链式调用
     */
    fun putVarInt(varInt: Int): T

    /**
     * 写入可变长度长整数。
     *
     * @param varLong 要写入的值
     * @return 当前对象，支持链式调用
     */
    fun putVarLong(varLong: Long): T

    /**
     * 写入时间戳（8 字节秒 + 4 字节纳秒）。
     *
     * @param instant 要写入的时间戳
     * @return 当前对象，支持链式调用
     */
    fun putInstant(instant: Instant): T

    /**
     * 写入 [DateTime]。
     *
     * @param dateTime 要写入的时间
     * @return 当前对象，支持链式调用
     */
    fun putDateTime(dateTime: DateTime): T

    /**
     * 写入项目自定义 UUID（原始 16 字节）。
     *
     * @param uuid 要写入的 UUID
     * @return 当前对象，支持链式调用
     */
    fun putUUID(uuid: UUID): T

    /**
     * 写入枚举值。
     *
     * 枚举实现 [ByteEnumInf] 时，按其 [ByteEnumInf.byteEnumValue] 的实际类型写入固定宽度数值：
     * `Byte`/`UByte` 1 字节、`Short`/`UShort` 2 字节、`Int`/`UInt` 4 字节、`Long`/`ULong` 8 字节，
     * 多字节值受当前字节序影响；未实现 [ByteEnumInf] 的普通枚举按 [Enum.ordinal] 写入 4 字节整数。
     *
     * 读取时可按对应宽度调用 `getByte` / `getShort` / `getInt` / `getLong`。
     *
     * @param enumValue 要写入的枚举值
     * @return 当前对象，支持链式调用
     */
    fun putEnum(enumValue: Enum<*>): T {
        if (enumValue is ByteEnumInf<*>) {
            return when (val value = enumValue.byteEnumValue) {
                is Byte -> putByte(value)

                is UByte -> putByte(value.toByte())

                is Short -> putShort(value)

                is UShort -> putShort(value.toShort())

                is Int -> putInt(value)

                is UInt -> putInt(value.toInt())

                is Long -> putLong(value)

                is ULong -> putLong(value.toLong())

                else -> throw IllegalArgumentException(
                    "不支持的 ByteEnumInf 值类型: ${value?.let { it::class.simpleName } ?: "null"}",
                )
            }
        }
        return putInt(enumValue.ordinal)
    }

    /**
     * 使用枚举常量数组读取枚举值。
     *
     * 读取宽度和格式与 [putEnum] 对称；实现应按照 [ByteEnumInf] 的首个常量值类型读取固定宽度数值，
     * 普通枚举按 4 字节 [Enum.ordinal] 读取。
     *
     * @param enumConstants 枚举常量数组
     * @param E 枚举类型
     * @return 读取到的枚举常量
     */
    fun <E : Enum<E>> getEnum(enumConstants: Array<E>): E

    /**
     * 读取枚举值。
     *
     * 默认实现需要完整的平台反射能力；跨平台实现请使用 [getEnum] 的枚举常量数组重载。
     *
     * @param enumClass 枚举类型
     * @param E 枚举类型
     * @return 读取到的枚举常量
     * @throws UnsupportedOperationException 当前实现不支持按 KClass 反射读取枚举时抛出
     */
    fun <E : Enum<E>> getEnum(enumClass: KClass<E>): E =
        throw UnsupportedOperationException("当前缓冲区不支持按 KClass 读取枚举: $enumClass")

    /**
     * 写入 [ByteBuffer] 中从当前位置到 limit 的全部字节，不改变源缓冲区位置。
     *
     * @param src 源字节缓冲区
     * @return 当前对象，支持链式调用
     */
    fun put(src: BaseByteBuffer<*>): T = putByteArray(src.toByteArray())

    /**
     * 将当前位置到 limit 之间的内容编码为 `[varint 字节长度] + [内容]` 的字节数组。
     *
     * 写入完成后如需提取全部已写内容，请先调用 [flip] 或设置 limit。
     *
     * @return 带长度前缀的字节数组
     */
    fun toByteArrayWithSize(): ByteArray {
        val content = toByteArray()
        return content.size.toVarByteArray() + content
    }

    fun writeTo(outputStream: Sink) {
        outputStream.write(toByteArray())
    }

    /**
     * [putByte] 的别名。
     */
    fun put(byte: Byte): T = putByte(byte)

    /**
     * [putBoolean] 的别名。
     */
    fun put(boolean: Boolean): T = putBoolean(boolean)

    /**
     * [putChar] 的别名。
     */
    fun put(char: Char): T = putChar(char)

    /**
     * [putShort] 的别名。
     */
    fun put(short: Short): T = putShort(short)

    /**
     * [putInt] 的别名。
     */
    fun put(int: Int): T = putInt(int)

    /**
     * [putLong] 的别名。
     */
    fun put(long: Long): T = putLong(long)

    /**
     * [putFloat] 的别名。
     */
    fun put(float: Float): T = putFloat(float)

    /**
     * [putDouble] 的别名。
     */
    fun put(double: Double): T = putDouble(double)

    /**
     * [putByteArray] 的别名。
     */
    fun put(byteArray: ByteArray): T = putByteArray(byteArray)

    /**
     * [putByteArray] 的别名。
     */
    fun put(byteArray: ByteArray, offset: Int, length: Int): T = putByteArray(byteArray, offset, length)

    /**
     * [putCharArray] 的别名。
     */
    fun put(charArray: CharArray): T = putCharArray(charArray)

    /**
     * [putShortArray] 的别名。
     */
    fun put(shortArray: ShortArray): T = putShortArray(shortArray)

    /**
     * [putIntArray] 的别名。
     */
    fun put(intArray: IntArray): T = putIntArray(intArray)

    /**
     * [putLongArray] 的别名。
     */
    fun put(longArray: LongArray): T = putLongArray(longArray)

    /**
     * [putFloatArray] 的别名。
     */
    fun put(floatArray: FloatArray): T = putFloatArray(floatArray)

    /**
     * [putDoubleArray] 的别名。
     */
    fun put(doubleArray: DoubleArray): T = putDoubleArray(doubleArray)

    /**
     * [putBooleanArray] 的别名。
     */
    fun put(booleanArray: BooleanArray): T = putBooleanArray(booleanArray)

    /**
     * [putString] 的别名。
     */
    fun put(string: String): T = putString(string)

    /**
     * [putDateTime] 的别名。
     */
    fun put(dateTime: DateTime): T = putDateTime(dateTime)

    /**
     * [putFlag] 的别名。
     */
    fun put(byteFlags: ByteFlags): T = putFlag(byteFlags)
}
