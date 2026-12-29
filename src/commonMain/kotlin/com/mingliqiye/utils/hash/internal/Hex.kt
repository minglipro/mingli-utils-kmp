package com.mingliqiye.utils.hash.internal

private const val HEX_DIGITS = "0123456789abcdef"

internal fun encodeHex(bytes: ByteArray): String {
    val result = CharArray(bytes.size shl 0x1)
    var index = 0x0
    for (byte in bytes) {
        val value = byte.toInt() and 0xFF
        result[index++] = HEX_DIGITS[value ushr 0x4]
        result[index++] = HEX_DIGITS[value and 0xF]
    }
    return result.concatToString()
}

internal fun decodeHex(string: String): ByteArray {
    if ((string.length and 0x1) != 0x0) {
        throw IllegalArgumentException("Base16字符串长度必须是2的倍数，当前长度: ${string.length}")
    }
    val result = ByteArray(string.length ushr 0x1)
    for (index in result.indices) {
        val high = hexValue(string[index shl 0x1])
        val low = hexValue(string[(index shl 0x1) + 0x1])
        result[index] = ((high shl 0x4) or low).toByte()
    }
    return result
}

private fun hexValue(char: Char): Int = when (char) {
    in '0'..'9' -> char - '0'
    in 'a'..'f' -> char - 'a' + 0xA
    in 'A'..'F' -> char - 'A' + 0xA
    else -> throw IllegalArgumentException("非法十六进制字符: '$char'")
}

internal fun constantTimeEquals(first: ByteArray, second: ByteArray): Boolean {
    var difference = first.size xor second.size
    val length = maxOf(first.size, second.size)
    for (index in 0x0 until length) {
        val firstByte = if (index < first.size) first[index].toInt() else 0x0
        val secondByte = if (index < second.size) second[index].toInt() else 0x0
        difference = difference or (firstByte xor secondByte)
    }
    return difference == 0x0
}
