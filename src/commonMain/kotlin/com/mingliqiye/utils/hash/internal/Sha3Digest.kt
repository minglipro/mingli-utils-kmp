@file:OptIn(ExperimentalUnsignedTypes::class)

package com.mingliqiye.utils.hash.internal

internal class Sha3Digest(private val rateBytes: Int, private val outputBytes: Int) : Digest {
    private val state = ULongArray(0x19)
    private val thetaC = ULongArray(0x5)
    private val thetaD = ULongArray(0x5)
    private val rotated = ULongArray(0x19)
    private val buffer = ByteArray(rateBytes)
    private var bufferLength = 0x0

    override fun update(data: ByteArray, offset: Int, length: Int) {
        var position = offset
        var remaining = length
        while (remaining > 0x0) {
            val chunk = minOf(rateBytes - bufferLength, remaining)
            data.copyInto(buffer, bufferLength, position, position + chunk)
            bufferLength += chunk
            position += chunk
            remaining -= chunk
            if (bufferLength == rateBytes) {
                absorb(buffer)
                bufferLength = 0x0
            }
        }
    }

    override fun finish(): ByteArray {
        for (index in bufferLength until rateBytes) {
            buffer[index] = 0x0
        }
        buffer[bufferLength] = (buffer[bufferLength].toInt() xor 0x06).toByte()
        buffer[rateBytes - 0x1] = (buffer[rateBytes - 0x1].toInt() xor 0x80).toByte()
        absorb(buffer)
        val result = ByteArray(outputBytes)
        for (index in 0x0 until outputBytes) {
            result[index] = (state[index ushr 0x3] shr ((index and 0x7) shl 0x3)).toByte()
        }
        return result
    }

    private fun absorb(block: ByteArray) {
        for (index in 0x0 until rateBytes) {
            val lane = index ushr 0x3
            val shift = (index and 0x7) shl 0x3
            state[lane] = state[lane] xor ((block[index].toULong() and 0xFFuL) shl shift)
        }
        keccakF1600()
    }

    private fun keccakF1600() {
        for (round in 0x0 until 0x18) {
            for (x in 0x0 until 0x5) {
                thetaC[x] = state[x] xor state[x + 0x5] xor state[x + 0xA] xor
                    state[x + 0xF] xor state[x + 0x14]
            }
            for (x in 0x0 until 0x5) {
                thetaD[x] = thetaC[(x + 0x4) % 0x5] xor rotateLeft(thetaC[(x + 0x1) % 0x5], 0x1)
            }
            for (y in 0x0 until 0x5) {
                for (x in 0x0 until 0x5) {
                    val index = x + 0x5 * y
                    state[index] = state[index] xor thetaD[x]
                }
            }
            for (y in 0x0 until 0x5) {
                for (x in 0x0 until 0x5) {
                    val newX = y
                    val newY = (0x2 * x + 0x3 * y) % 0x5
                    rotated[newX + 0x5 * newY] =
                        rotateLeft(state[x + 0x5 * y], SHA3_RHO[x + 0x5 * y])
                }
            }
            for (y in 0x0 until 0x5) {
                for (x in 0x0 until 0x5) {
                    val x1 = (x + 0x1) % 0x5
                    val x2 = (x + 0x2) % 0x5
                    state[x + 0x5 * y] = rotated[x + 0x5 * y] xor
                        (rotated[x1 + 0x5 * y].inv() and rotated[x2 + 0x5 * y])
                }
            }
            state[0x0] = state[0x0] xor SHA3_RC[round]
        }
    }
}

private val SHA3_RHO = intArrayOf(
    0x0, 0x1, 0x3E, 0x1C, 0x1B,
    0x24, 0x2C, 0x6, 0x37, 0x14,
    0x3, 0xA, 0x2B, 0x19, 0x27,
    0x29, 0x2D, 0xF, 0x15, 0x8,
    0x12, 0x2, 0x3D, 0x38, 0xE,
)

private val SHA3_RC = ulongArrayOf(
    0x0000000000000001uL, 0x0000000000008082uL, 0x800000000000808AuL, 0x8000000080008000uL,
    0x000000000000808BuL, 0x0000000080000001uL, 0x8000000080008081uL, 0x8000000000008009uL,
    0x000000000000008AuL, 0x0000000000000088uL, 0x0000000080008009uL, 0x000000008000000AuL,
    0x000000008000808BuL, 0x800000000000008BuL, 0x8000000000008089uL, 0x8000000000008003uL,
    0x8000000000008002uL, 0x8000000000000080uL, 0x000000000000800AuL, 0x800000008000000AuL,
    0x8000000080008081uL, 0x8000000000008080uL, 0x0000000080000001uL, 0x8000000080008008uL,
)
