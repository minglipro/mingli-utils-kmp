package com.mingliqiye.utils.hash.internal

internal class Sha1Digest : Digest {
    private val state = intArrayOf(
        0x67452301,
        0xEFCDAB89u.toInt(),
        0x98BADCFEu.toInt(),
        0x10325476,
        0xC3D2E1F0u.toInt(),
    )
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
        writeLongBigEndian(buffer, 0x38, bitLength)
        processBlock(buffer)
        val result = ByteArray(0x14)
        for (index in state.indices) {
            writeIntBigEndian(result, index shl 0x2, state[index])
        }
        return result
    }

    private fun processBlock(block: ByteArray) {
        val words = IntArray(0x50)
        for (index in 0x0 until 0x10) {
            words[index] = readIntBigEndian(block, index shl 0x2)
        }
        for (index in 0x10 until 0x50) {
            words[index] = rotateLeft(
                words[index - 0x3] xor words[index - 0x8] xor words[index - 0xE] xor words[index - 0x10],
                0x1,
            )
        }
        var a = state[0x0]
        var b = state[0x1]
        var c = state[0x2]
        var d = state[0x3]
        var e = state[0x4]
        for (round in 0x0 until 0x50) {
            val f = when {
                round < 0x14 -> (b and c) or (b.inv() and d)
                round < 0x28 -> b xor c xor d
                round < 0x3C -> (b and c) or (b and d) or (c and d)
                else -> b xor c xor d
            }
            val k = when {
                round < 0x14 -> 0x5A827999
                round < 0x28 -> 0x6ED9EBA1
                round < 0x3C -> 0x8F1BBCDCu.toInt()
                else -> 0xCA62C1D6u.toInt()
            }
            val temp = rotateLeft(a, 0x5) + f + e + k + words[round]
            e = d
            d = c
            c = rotateLeft(b, 0x1E)
            b = a
            a = temp
        }
        state[0x0] += a
        state[0x1] += b
        state[0x2] += c
        state[0x3] += d
        state[0x4] += e
    }
}
