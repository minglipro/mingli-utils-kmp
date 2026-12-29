package com.mingliqiye.utils.buffer

import com.mingliqiye.utils.bytes.ByteOrder
import com.mingliqiye.utils.bytes.toJavaByteOrder
import com.mingliqiye.utils.bytes.toKotlinByteOrder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.math.BigDecimal
import java.math.BigInteger
import kotlin.io.readBytes
import kotlin.jvm.JvmOverloads
import java.nio.ByteBuffer as JByteBuffer

/**
 * 将当前剩余内容复制为 Java NIO ByteBuffer。
 *
 * 结果 position 为 0、limit 为当前剩余字节数，字节序与当前缓冲区一致；不消耗当前缓冲区。
 */
fun BaseByteBuffer<*>.toJavaByteBuffer(): JByteBuffer = JByteBuffer.wrap(toByteArray()).order(order().toJavaByteOrder())

/**
 * 将 Java NIO ByteBuffer 的剩余字节转换为当前 ByteBuffer。
 *
 * 读取 Java ByteBuffer 的全部剩余字节，并推进其 position 到 limit；结果字节序与源一致。
 */
fun JByteBuffer.toKotlinByteBuffer(): BaseByteBuffer<*> {
    val byteOrder = order().toKotlinByteOrder()
    val data = ByteArray(remaining())
    get(data)
    return ByteBuffer.wrap(data).order(byteOrder)
}

/**
 * 将当前剩余内容复制为 Java [ByteArrayInputStream]。
 *
 * 不消耗当前缓冲区。
 */
fun BaseByteBuffer<*>.toJavaInputStream(): ByteArrayInputStream = ByteArrayInputStream(toByteArray())

/**
 * 读取 Java [InputStream] 的全部剩余字节，创建新的 ByteBuffer。
 *
 * 该函数会把流读取到 EOF；调用方负责关闭流。
 */
fun InputStream.toKotlinByteBuffer(): BaseByteBuffer<*> = ByteBuffer.wrap(readBytes())

/**
 * 将当前剩余内容复制为 Java [ByteArrayOutputStream]。
 *
 * 不消耗当前缓冲区。
 */
fun BaseByteBuffer<*>.toJavaOutputStream(): ByteArrayOutputStream =
    ByteArrayOutputStream().also { it.write(toByteArray()) }

/**
 * 将 Java [ByteArrayOutputStream] 当前已写入的全部字节复制为新的 ByteBuffer。
 *
 * 不重置 [ByteArrayOutputStream]。
 */
fun ByteArrayOutputStream.toKotlinByteBuffer(): BaseByteBuffer<*> = ByteBuffer.wrap(toByteArray())

/**
 * 将当前剩余内容写入 Java [OutputStream]，不消耗当前缓冲区。
 */
fun BaseByteBuffer<*>.writeTo(output: OutputStream) {
    output.write(toByteArray())
}

/**
 * 将 [BigInteger] 编码为 `[varint 字节长度] + [大端补码字节]` 并创建新缓冲区。
 *
 * 正文使用 Java `BigInteger.toByteArray()` 的大端二进制补码格式。
 */
fun BigInteger.toByteBuffer(): ByteBuffer {
    val bytes = toByteArray()
    return ByteBuffer.empty().also {
        it.putVarInt(bytes.size)
        it.putByteArray(bytes)
    }
}

/**
 * 从当前缓冲区读取 `[varint 字节长度] + [大端补码字节]` 并转换为 [BigInteger]。
 *
 * 读取会消耗长度前缀和正文；长度必须大于 `0x0`。
 */
fun BaseByteBuffer<*>.toBigInteger(): BigInteger {
    val length = getVarInt()
    require(length > 0x0) { "非法的 BigInteger 长度: $length" }
    return BigInteger(getByteArray(length))
}

/**
 * 读取 `[varint 字节长度] + [大端补码字节]` 并转换为 [BigInteger]，等价于 [toBigInteger]。
 *
 * 读取会消耗长度前缀和正文。
 */
fun BaseByteBuffer<*>.getBigInteger(): BigInteger = toBigInteger()

/**
 * 写入 [BigInteger]，格式为 `[varint 字节长度] + [大端补码字节]`。
 */
fun <T : BaseByteBuffer<T>> T.putBigInteger(bigInteger: BigInteger): T = apply {
    val bytes = bigInteger.toByteArray()
    putVarInt(bytes.size)
    putByteArray(bytes)
}

/**
 * 将 [BigDecimal] 编码为 `[scale] + [BigInteger 编码]` 并创建新缓冲区。
 *
 * 格式与历史 JVM API 一致；[scale] 使用 [byteOrder]，[BigInteger] 正文始终为大端补码。
 */
@JvmOverloads
fun BigDecimal.toByteBuffer(byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteBuffer {
    val unscaledBytes = unscaledValue().toByteArray()
    return ByteBuffer.empty().order(byteOrder).also {
        it.putInt(scale())
        it.putVarInt(unscaledBytes.size)
        it.putByteArray(unscaledBytes)
    }
}

/**
 * 从当前缓冲区读取 `[scale] + [BigInteger 编码]` 并转换为 [BigDecimal]。
 *
 * [scale] 按当前字节序读取，读取会消耗对应字节。
 */
fun BaseByteBuffer<*>.toBigDecimal(): BigDecimal {
    val scale = getInt()
    return BigDecimal(toBigInteger(), scale)
}

/**
 * 读取 `[scale] + [BigInteger 编码]` 并转换为 [BigDecimal]，等价于 [toBigDecimal]。
 *
 * [scale] 按当前字节序读取，读取会消耗对应字节。
 */
fun BaseByteBuffer<*>.getBigDecimal(): BigDecimal = toBigDecimal()

/**
 * 写入 [BigDecimal]，格式为 `[scale] + [BigInteger 编码]`。
 */
fun <T : BaseByteBuffer<T>> T.putBigDecimal(bigDecimal: BigDecimal): T = apply {
    putInt(bigDecimal.scale())
    putBigInteger(bigDecimal.unscaledValue())
}
