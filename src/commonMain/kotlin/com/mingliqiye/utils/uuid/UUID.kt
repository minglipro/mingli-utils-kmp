package com.mingliqiye.utils.uuid

import com.mingliqiye.utils.io.SIO.println
import com.mingliqiye.utils.platform.Serializable
import kotlinx.io.bytestring.ByteString
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.experimental.and
import kotlin.random.Random

class UUID
private constructor(private val byteArray: ByteArray) :
    Comparable<UUID>,
    Serializable {

    override fun compareTo(other: UUID): Int {
        val cmp = mostSigBits.compareTo(other.mostSigBits)
        return if (cmp != 0) cmp else leastSigBits.compareTo(other.leastSigBits)
    }

    private fun readLong(offset: Int): Long {
        var value = 0L
        for (i in 0 until 8) {
            value = (value shl 8) or (byteArray[offset + i].toLong() and 0xFF)
        }
        return value
    }

    val mostSigBits: Long = readLong(0)
    val leastSigBits: Long = readLong(8)

    fun toByteArray() = byteArray.copyOf()

    val version = (byteArray[8] and 0xff.toByte()).toInt()

    override fun toString(): String = when (version) {
        1 -> "UUID(uuid=${getString()},version=$version,datetime=${getDateTime()},mac=${getMac()})"
        6, 7 -> "UUID(uuid=${getString()},version=$version,datetime=${getDateTime()})"
        else -> "UUID(uuid=${getString()},version=$version)"
    }

    fun getDateTime(): String = "date"

    fun getMac(): String = "mac"

    fun getString(upper: Boolean = false, dash: Boolean = true): String {
        val hex = if (upper) HEX_UPPER else HEX_LOWER
        return buildString(if (dash) 36 else 32) {
            for (i in 0 until 16) {
                if (dash && (i == 4 || i == 6 || i == 8 || i == 10)) append('-')
                val v = byteArray[i].toInt() and 0xFF
                append(hex[v ushr 4])
                append(hex[v and 0x0F])
            }
        }
    }

    @OptIn(ExperimentalAtomicApi::class)
    companion object {
        val MIN_VALUE: UUID = UUID(ByteArray(SIZE_BYTES))
        val MAX_VALUE: UUID = UUID(ByteArray(SIZE_BYTES) { 0xFF.toByte() })
        const val SIZE_BYTES: Int = 0x10
        const val SIZE_BITS: Int = 0x20
        private const val UUID_EPOCH_OFFSET = 0x22873
        private const val UUID_EPOCH_SECONDS = 0x2D8539C80
        private const val UUID_EPOCH_100NS = 0x1B21DD213814000
        private const val TICKS_PER_SECOND = 0x989680
        private const val HEX_LOWER = "0123456789abcdef"
        private const val HEX_UPPER = "0123456789ABCDEF"
        private val EXPECTED_HYPHEN_POSITIONS = byteArrayOf(0x8, 0xD, 0x12, 0x17)
        private val LAST_TIMESTAMP = AtomicLong(0x0L)
        private val CLOCK_SEQUENCE = AtomicInt(Random.nextInt(0x4000))

        private fun testByteSize(size: Int) {
            require(size == SIZE_BYTES) { "UUID 必须是 16 字节, 当前 $size 字节" }
        }

        fun fromByteArray(byteArray: ByteArray): UUID {
            testByteSize(byteArray.size)
            return UUID(byteArray.copyOf())
        }

        fun fromByteString(byteString: ByteString): UUID = fromByteArray(byteString.toByteArray())

        private fun applyVersionAndVariant(byteArray: ByteArray, version: Int) {
            byteArray[6] = (byteArray[6].toInt() and 0x0F or (version shl 4)).toByte()
            byteArray[8] = (byteArray[8].toInt() and 0x3F or 0x80).toByte()
        }
    }
}

fun main() {
    arrayOf(
        UUID.MIN_VALUE,
        UUID.MAX_VALUE,
    ).println()
}