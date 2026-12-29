package com.mingliqiye.utils.hash.internal

internal class Md5Digest : Digest {
    private val state = intArrayOf(0x67452301, 0xEFCDAB89u.toInt(), 0x98BADCFEu.toInt(), 0x10325476)
    private val buffer = ByteArray(0x40)
    private var bufferLength = 0x0
    private var totalBytes = 0x0L

    override fun update(data: ByteArray, offset: Int, length: Int) {
        totalBytes += length.toLong()
        var position = offset
        var remaining = length
        while (remaining > 0x0) {
            val chunk = minOf(0x40 - bufferLength, remaining)
            data.copyInto(buffer, bufferLength, position, position + chunk)
            bufferLength += chunk
            position += chunk
            remaining -= chunk
            if (bufferLength == 0x40) {
                processBlock(buffer)
                bufferLength = 0x0
            }
        }
    }

    override fun finish(): ByteArray {
        val bitLength = totalBytes shl 0x3
        buffer[bufferLength++] = 0x80.toByte()
        if (bufferLength > 0x38) {
            while (bufferLength < 0x40) buffer[bufferLength++] = 0x0
            processBlock(buffer)
            bufferLength = 0x0
        }
        while (bufferLength < 0x38) buffer[bufferLength++] = 0x0
        for (index in 0x0 until 0x8) {
            buffer[0x38 + index] = (bitLength ushr (index shl 0x3)).toByte()
        }
        processBlock(buffer)
        val result = ByteArray(0x10)
        for (index in state.indices) {
            writeIntLittleEndian(result, index shl 0x2, state[index])
        }
        return result
    }

    private fun processBlock(block: ByteArray) {
        val words = IntArray(0x10) { index -> readIntLittleEndian(block, index shl 0x2) }
        var a = state[0x0]
        var b = state[0x1]
        var c = state[0x2]
        var d = state[0x3]
        for (round in 0x0 until 0x40) {
            val stage = round ushr 0x4
            val f = when (stage) {
                0x0 -> (b and c) or (b.inv() and d)
                0x1 -> (b and d) or (c and d.inv())
                0x2 -> b xor c xor d
                else -> c xor (b or d.inv())
            }
            val g = when (stage) {
                0x0 -> round
                0x1 -> (0x5 * round + 0x1) and 0xF
                0x2 -> (0x3 * round + 0x5) and 0xF
                else -> (0x7 * round) and 0xF
            }
            val shift = MD5_SHIFT[(stage shl 0x2) or (round and 0x3)]
            val next = rotateLeft(a + f + MD5_K[round] + words[g], shift)
            a = d
            d = c
            c = b
            b += next
        }
        state[0x0] += a
        state[0x1] += b
        state[0x2] += c
        state[0x3] += d
    }
}

private val MD5_SHIFT = intArrayOf(
    0x7, 0xC, 0x11, 0x16,
    0x5, 0x9, 0xE, 0x14,
    0x4, 0xB, 0x10, 0x17,
    0x6, 0xA, 0xF, 0x15,
)

private val MD5_K = intArrayOf(
    0xD76AA478u.toInt(), 0xE8C7B756u.toInt(), 0x242070DB, 0xC1BDCEEEu.toInt(),
    0xF57C0FAFu.toInt(), 0x4787C62A, 0xA8304613u.toInt(), 0xFD469501u.toInt(),
    0x698098D8, 0x8B44F7AFu.toInt(), 0xFFFF5BB1u.toInt(), 0x895CD7BEu.toInt(),
    0x6B901122, 0xFD987193u.toInt(), 0xA679438Eu.toInt(), 0x49B40821,
    0xF61E2562u.toInt(), 0xC040B340u.toInt(), 0x265E5A51, 0xE9B6C7AAu.toInt(),
    0xD62F105Du.toInt(), 0x02441453, 0xD8A1E681u.toInt(), 0xE7D3FBC8u.toInt(),
    0x21E1CDE6, 0xC33707D6u.toInt(), 0xF4D50D87u.toInt(), 0x455A14ED,
    0xA9E3E905u.toInt(), 0xFCEFA3F8u.toInt(), 0x676F02D9, 0x8D2A4C8Au.toInt(),
    0xFFFA3942u.toInt(), 0x8771F681u.toInt(), 0x6D9D6122, 0xFDE5380Cu.toInt(),
    0xA4BEEA44u.toInt(), 0x4BDECFA9, 0xF6BB4B60u.toInt(), 0xBEBFBC70u.toInt(),
    0x289B7EC6, 0xEAA127FAu.toInt(), 0xD4EF3085u.toInt(), 0x04881D05,
    0xD9D4D039u.toInt(), 0xE6DB99E5u.toInt(), 0x1FA27CF8, 0xC4AC5665u.toInt(),
    0xF4292244u.toInt(), 0x432AFF97, 0xAB9423A7u.toInt(), 0xFC93A039u.toInt(),
    0x655B59C3, 0x8F0CCC92u.toInt(), 0xFFEFF47Du.toInt(), 0x85845DD1u.toInt(),
    0x6FA87E4F, 0xFE2CE6E0u.toInt(), 0xA3014314u.toInt(), 0x4E0811A1,
    0xF7537E82u.toInt(), 0xBD3AF235u.toInt(), 0x2AD7D2BB, 0xEB86D391u.toInt(),
)
