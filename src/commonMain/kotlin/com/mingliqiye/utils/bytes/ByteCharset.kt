package com.mingliqiye.utils.bytes

/**
 * 跨平台字符集。
 *
 * 提供缓冲区字符串编解码所需的常用字符集，不依赖 `java.nio.charset`：
 * UTF-8、US-ASCII、ISO-8859-1、UTF-16、UTF-16BE、UTF-16LE。
 * UTF-16 系列按 UTF-16 code unit 编码，保留代理对。
 */
class Charset internal constructor(
    val name: String,
    private val encoder: (String) -> ByteArray,
    private val decoder: (ByteArray) -> String,
) {
    /** 将字符串编码为字节数组。 */
    fun encode(value: String): ByteArray = encoder(value)

    /** 将字节数组解码为字符串。 */
    fun decode(bytes: ByteArray): String = decoder(bytes)

    override fun toString(): String = name

    companion object {
        val UTF_8: Charset = Charset("UTF-8", { it.encodeToByteArray() }, { it.decodeToString() })

        val US_ASCII: Charset = Charset("US-ASCII", ::encodeAscii, ::decodeAscii)

        val ISO_8859_1: Charset = Charset("ISO-8859-1", ::encodeLatin1, ::decodeLatin1)

        val UTF_16: Charset = Charset(
            "UTF-16",
            ::encodeUtf16WithBom,
            ::decodeUtf16WithBom,
        )

        val UTF_16BE: Charset = Charset(
            "UTF-16BE",
            { encodeUtf16(it, littleEndian = false) },
            { decodeUtf16(it, littleEndian = false) },
        )

        val UTF_16LE: Charset = Charset(
            "UTF-16LE",
            { encodeUtf16(it, littleEndian = true) },
            { decodeUtf16(it, littleEndian = true) },
        )

        /**
         * 按名称查找字符集（大小写不敏感）。
         *
         * @throws IllegalArgumentException 名称不受支持时抛出
         */
        fun forName(name: String): Charset = when (name.uppercase()) {
            "UTF-8", "UTF8" -> UTF_8
            "US-ASCII", "ASCII" -> US_ASCII
            "ISO-8859-1", "ISO8859-1", "LATIN1" -> ISO_8859_1
            "UTF-16" -> UTF_16
            "UTF-16BE", "UTF16BE" -> UTF_16BE
            "UTF-16LE", "UTF16LE" -> UTF_16LE
            else -> throw IllegalArgumentException("不支持的字符集: $name")
        }
    }
}

/** 常用字符集常量，命名与平台字符集保持一致。 */
object Charsets {
    val UTF_8: Charset get() = Charset.UTF_8
    val US_ASCII: Charset get() = Charset.US_ASCII
    val ISO_8859_1: Charset get() = Charset.ISO_8859_1
    val UTF_16: Charset get() = Charset.UTF_16
    val UTF_16BE: Charset get() = Charset.UTF_16BE
    val UTF_16LE: Charset get() = Charset.UTF_16LE
}

private fun encodeAscii(value: String): ByteArray = ByteArray(value.length) { index ->
    val code = value[index].code
    if (code <= 0x7F) code.toByte() else 0x3F
}

private fun decodeAscii(bytes: ByteArray): String = buildString(bytes.size) {
    for (byte in bytes) {
        val code = byte.toInt() and 0xFF
        append(if (code <= 0x7F) code.toChar() else '\uFFFD')
    }
}

private fun encodeLatin1(value: String): ByteArray = ByteArray(value.length) { index ->
    val code = value[index].code
    if (code <= 0xFF) code.toByte() else 0x3F
}

private fun decodeLatin1(bytes: ByteArray): String = buildString(bytes.size) {
    for (byte in bytes) {
        append((byte.toInt() and 0xFF).toChar())
    }
}

private fun encodeUtf16(value: String, littleEndian: Boolean): ByteArray {
    val result = ByteArray(value.length shl 0x1)
    var index = 0x0
    for (char in value) {
        val code = char.code
        val high = (code ushr 0x8) and 0xFF
        val low = code and 0xFF
        if (littleEndian) {
            result[index++] = low.toByte()
            result[index++] = high.toByte()
        } else {
            result[index++] = high.toByte()
            result[index++] = low.toByte()
        }
    }
    return result
}

private fun decodeUtf16(bytes: ByteArray, littleEndian: Boolean): String {
    val chars = CharArray(bytes.size ushr 0x1)
    var output = 0x0
    var index = 0x0
    while (index + 0x1 < bytes.size) {
        val first = bytes[index].toInt() and 0xFF
        val second = bytes[index + 0x1].toInt() and 0xFF
        val code = if (littleEndian) (second shl 0x8) or first else (first shl 0x8) or second
        chars[output++] = code.toChar()
        index += 0x2
    }
    return chars.concatToString()
}

private fun encodeUtf16WithBom(value: String): ByteArray =
    byteArrayOf(0xFE.toByte(), 0xFF.toByte()) + encodeUtf16(value, littleEndian = false)

private fun decodeUtf16WithBom(bytes: ByteArray): String {
    if (bytes.size >= 0x2) {
        val first = bytes[0x0].toInt() and 0xFF
        val second = bytes[0x1].toInt() and 0xFF
        if (first == 0xFE && second == 0xFF) {
            return decodeUtf16(bytes.copyOfRange(0x2, bytes.size), littleEndian = false)
        }
        if (first == 0xFF && second == 0xFE) {
            return decodeUtf16(bytes.copyOfRange(0x2, bytes.size), littleEndian = true)
        }
    }
    return decodeUtf16(bytes, littleEndian = false)
}
