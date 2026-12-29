package com.mingliqiye.utils.buffer

import kotlin.reflect.KClass

/**
 * 实体与字节缓冲区之间的映射器。
 *
 * 可序列化的实体通常实现 [BufferEntity]，并在伴生对象中继承本类提供 [write] 与 [read]。
 * 配合顶层扩展 [toByteArray] 与 [toByteArrayWithSize] 可直接编码实体；解码通过
 * 映射器上的 [decode] 与 [decodeWithSize] 完成：
 *
 * ```kotlin
 * data class TransportQuery(val pic: String) : BufferEntity {
 *     companion object Mapper : BufferEntityMapper<TransportQuery>(TransportQuery::class) {
 *         override fun write(data: TransportQuery, buffer: BaseByteBuffer<*>) {
 *             buffer.putString(data.pic)
 *         }
 *
 *         override fun read(buffer: BaseByteBuffer<*>): TransportQuery =
 *             TransportQuery(buffer.getString())
 *     }
 * }
 *
 * val bytes = TransportQuery("x").toByteArray()
 * val entity = TransportQuery.Mapper.decode(bytes)
 * ```
 *
 * 带 `WithSize` 的方法会在正文前附加 varint 长度前缀，格式为 `varint(正文长度) + 正文`。
 *
 * 传入 `T::class` 的构造函数会自动注册到顶层扩展的映射器注册表；无参构造函数仅用于直接调用
 * [encode] / [decode]，不会自动注册。
 *
 * @param T 实体类型；顶层编码扩展要求 [T] 实现 [BufferEntity]
 * @see BufferEntity
 */
abstract class BufferEntityMapper<T : BufferEntity> {

    constructor(kClass: KClass<T>) {
        registerBufferEntityMapper(kClass, this)
    }

    constructor() {
        // 无参构造仅保留直接调用 encode/decode 的兼容性，不会自动注册映射器。
    }

    /**
     * 将 [data] 按本映射器的格式写入 [buffer]。
     *
     * 实现应与 [read] 严格对称：写入的字段顺序、类型和编码方式必须能被 [read] 按相同顺序还原。
     * 本方法不写入长度前缀；需要长度前缀时请使用 [writeWithSize]。
     *
     * @param data 要写入的实体
     * @param buffer 目标缓冲区，正文追加到缓冲区尾部
     */
    abstract fun write(data: T, buffer: BaseByteBuffer<*>)

    /**
     * 将 [data] 写入 [buffer]，并在正文前写入 varint 长度前缀。
     *
     * 默认实现先把正文写入临时缓冲区，再向 [buffer] 依次写入 `varint(正文长度)` 和正文，
     * 最终格式为 `varint(正文长度) + 正文`。子类可以重写以调整格式或减少临时分配，
     * 但重写后需要同步重写 [readWithSize]。
     *
     * @param data 要写入的实体
     * @param buffer 目标缓冲区
     */
    open fun writeWithSize(data: T, buffer: BaseByteBuffer<*>) {
        val body = ByteBuffer.empty().also { write(data, it) }
        require(body.size <= Int.MAX_VALUE) { "实体正文过长: ${body.size}" }
        buffer.putVarInt(body.size.toInt())
        buffer.put(body)
    }

    /**
     * 从 [buffer] 读取并构造实体。
     *
     * 实现应与 [write] 严格对称，按相同顺序读取对应字段。本方法不处理长度前缀；
     * 读取带长度前缀的数据时请使用 [readWithSize]。
     *
     * @param buffer 源缓冲区
     * @return 读取到的实体
     */
    abstract fun read(buffer: BaseByteBuffer<*>): T

    /**
     * 从 [buffer] 读取带 varint 长度前缀的实体。
     *
     * 默认实现读取长度前缀，并把恰好 [ByteBuffer.size] 个字节交给 [read]；
     * 正文长度不足时由 [ByteBuffer.getByteArray] 抛出读取越界异常。
     *
     * @param buffer 源缓冲区
     * @return 读取到的实体
     */
    open fun readWithSize(buffer: BaseByteBuffer<*>): T {
        val length = buffer.getVarInt()
        require(length >= 0x0) { "非法的实体长度: $length" }
        return read(ByteBuffer.wrap(buffer.getByteArray(length)))
    }

    /**
     * 使用 [write] 将实体编码为不带长度前缀的字节数组。
     *
     * @param data 要编码的实体
     * @return 编码后的字节数组
     * @see encodeWithSize
     * @see decode
     */
    fun encode(data: T): ByteArray = ByteBuffer.empty().also { write(data, it) }.toByteArray()

    /**
     * 将实体编码为带 varint 长度前缀的字节数组。
     *
     * 输出格式为 `varint(正文长度) + 正文`，对应解码入口为 [decodeWithSize]。
     *
     * @param data 要编码的实体
     * @return 带长度前缀的编码结果
     * @see decodeWithSize
     */
    fun encodeWithSize(data: T): ByteArray = ByteBuffer.empty().also { writeWithSize(data, it) }.toByteArray()

    /**
     * 从 [byteArray] 解码由 [encode] 生成的实体。
     *
     * 输入不应包含 varint 长度前缀；带长度前缀的数据请使用 [decodeWithSize]。
     *
     * @param byteArray 编码后的字节数组
     * @return 解码得到的实体
     * @see encode
     */
    fun decode(byteArray: ByteArray): T = read(ByteBuffer.wrap(byteArray))

    /**
     * 从 [buffer] 解码由 [encode] 生成的实体。
     *
     * 输入不应包含 varint 长度前缀；带长度前缀的数据请使用 [decodeWithSize]。
     *
     * @param buffer 编码后的缓冲区，从当前位置开始读取
     * @return 解码得到的实体
     * @see encode
     */
    fun decode(buffer: BaseByteBuffer<*>): T = read(buffer)

    /**
     * 从 [byteArray] 解码由 [encodeWithSize] 生成的实体。
     *
     * 内部调用 [readWithSize] 处理 varint 长度前缀。
     *
     * @param byteArray 带长度前缀的编码结果
     * @return 解码得到的实体
     * @see encodeWithSize
     */
    fun decodeWithSize(byteArray: ByteArray): T = readWithSize(ByteBuffer.wrap(byteArray))

    /**
     * 从 [buffer] 解码由 [encodeWithSize] 生成的实体。
     *
     * 内部调用 [readWithSize] 处理 varint 长度前缀。
     *
     * @param buffer 带长度前缀的编码缓冲区，从当前位置开始读取
     * @return 解码得到的实体
     * @see encodeWithSize
     */
    fun decodeWithSize(buffer: BaseByteBuffer<*>): T = readWithSize(buffer)
}
