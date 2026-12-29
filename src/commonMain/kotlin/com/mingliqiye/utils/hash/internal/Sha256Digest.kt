package com.mingliqiye.utils.hash.internal

internal class Sha256Digest(initialState: IntArray, private val outputSize: Int) : Digest {
    private val state = initialState.copyOf()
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
        val result = ByteArray(outputSize)
        repeat(outputSize ushr 0x2) { index ->
            writeIntBigEndian(result, index shl 0x2, state[index])
        }
        return result
    }

    private fun processBlock(block: ByteArray) {
        val words = IntArray(0x40)
        for (index in 0x0 until 0x10) {
            words[index] = readIntBigEndian(block, index shl 0x2)
        }
        for (index in 0x10 until 0x40) {
            val previous = words[index - 0xF]
            val recent = words[index - 0x2]
            val smallSigma0 = rotateRight(previous, 0x7) xor rotateRight(previous, 0x12) xor (previous ushr 0x3)
            val smallSigma1 = rotateRight(recent, 0x11) xor rotateRight(recent, 0x13) xor (recent ushr 0xA)
            words[index] = words[index - 0x10] + smallSigma0 + words[index - 0x7] + smallSigma1
        }
        var a = state[0x0]
        var b = state[0x1]
        var c = state[0x2]
        var d = state[0x3]
        var e = state[0x4]
        var f = state[0x5]
        var g = state[0x6]
        var h = state[0x7]
        for (round in 0x0 until 0x40) {
            val bigSigma1 = rotateRight(e, 0x6) xor rotateRight(e, 0xB) xor rotateRight(e, 0x19)
            val choose = (e and f) xor (e.inv() and g)
            val temporary1 = h + bigSigma1 + choose + SHA256_K[round] + words[round]
            val bigSigma0 = rotateRight(a, 0x2) xor rotateRight(a, 0xD) xor rotateRight(a, 0x16)
            val majority = (a and b) xor (a and c) xor (b and c)
            val temporary2 = bigSigma0 + majority
            h = g
            g = f
            f = e
            e = d + temporary1
            d = c
            c = b
            b = a
            a = temporary1 + temporary2
        }
        state[0x0] += a
        state[0x1] += b
        state[0x2] += c
        state[0x3] += d
        state[0x4] += e
        state[0x5] += f
        state[0x6] += g
        state[0x7] += h
    }
}

internal val SHA256_IV = intArrayOf(
    0x6A09E667,
    0xBB67AE85u.toInt(),
    0x3C6EF372,
    0xA54FF53Au.toInt(),
    0x510E527F,
    0x9B05688Cu.toInt(),
    0x1F83D9AB,
    0x5BE0CD19,
)

internal val SHA224_IV = intArrayOf(
    0xC1059ED8u.toInt(),
    0x367CD507,
    0x3070DD17,
    0xF70E5939u.toInt(),
    0xFFC00B31u.toInt(),
    0x68581511,
    0x64F98FA7,
    0xBEFA4FA4u.toInt(),
)

private val SHA256_K = intArrayOf(
    0x428A2F98, 0x71374491, 0xB5C0FBCFu.toInt(), 0xE9B5DBA5u.toInt(),
    0x3956C25B, 0x59F111F1, 0x923F82A4u.toInt(), 0xAB1C5ED5u.toInt(),
    0xD807AA98u.toInt(), 0x12835B01, 0x243185BE, 0x550C7DC3,
    0x72BE5D74, 0x80DEB1FEu.toInt(), 0x9BDC06A7u.toInt(), 0xC19BF174u.toInt(),
    0xE49B69C1u.toInt(), 0xEFBE4786u.toInt(), 0x0FC19DC6, 0x240CA1CC,
    0x2DE92C6F, 0x4A7484AA, 0x5CB0A9DC, 0x76F988DA,
    0x983E5152u.toInt(), 0xA831C66Du.toInt(), 0xB00327C8u.toInt(), 0xBF597FC7u.toInt(),
    0xC6E00BF3u.toInt(), 0xD5A79147u.toInt(), 0x06CA6351, 0x14292967,
    0x27B70A85, 0x2E1B2138, 0x4D2C6DFC, 0x53380D13,
    0x650A7354, 0x766A0ABB, 0x81C2C92Eu.toInt(), 0x92722C85u.toInt(),
    0xA2BFE8A1u.toInt(), 0xA81A664Bu.toInt(), 0xC24B8B70u.toInt(), 0xC76C51A3u.toInt(),
    0xD192E819u.toInt(), 0xD6990624u.toInt(), 0xF40E3585u.toInt(), 0x106AA070,
    0x19A4C116, 0x1E376C08, 0x2748774C, 0x34B0BCB5,
    0x391C0CB3, 0x4ED8AA4A, 0x5B9CCA4F, 0x682E6FF3,
    0x748F82EE, 0x78A5636F, 0x84C87814u.toInt(), 0x8CC70208u.toInt(),
    0x90BEFFFAu.toInt(), 0xA4506CEBu.toInt(), 0xBEF9A3F7u.toInt(), 0xC67178F2u.toInt(),
)
