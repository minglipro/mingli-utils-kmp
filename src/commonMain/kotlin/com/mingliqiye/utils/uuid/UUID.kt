package com.mingliqiye.utils.uuid

import com.mingliqiye.utils.annotation.SwaggerSchema
import com.mingliqiye.utils.base.BaseCodec
import com.mingliqiye.utils.base.BaseType
import com.mingliqiye.utils.hash.HashType
import com.mingliqiye.utils.platform.Serializable
import com.mingliqiye.utils.random.SystemSecureRandom
import com.mingliqiye.utils.system.macAddressBytesNull
import com.mingliqiye.utils.time.DateTime
import kotlinx.io.bytestring.ByteString
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic
import kotlin.time.Clock
import kotlin.time.Instant

@SwaggerSchema(
    name = "UUID",
    description = "UUID",
    type = "string",
    format = "uuid",
)
class UUID private constructor(internal val byteArray: ByteArray, val mostSigBits: Long, val leastSigBits: Long) :
    Comparable<UUID>,
    Serializable {

    val version: Int = (this.mostSigBits ushr 0xC and 0xF).toInt()

    override fun compareTo(other: UUID): Int {
        val cmp = mostSigBits.compareTo(other.mostSigBits)
        return if (cmp != 0x0) cmp else leastSigBits.compareTo(other.leastSigBits)
    }

    override fun equals(other: Any?): Boolean = this === other ||
        (other is UUID && mostSigBits == other.mostSigBits && leastSigBits == other.leastSigBits)

    override fun hashCode(): Int =
        ((mostSigBits ushr 0x20) xor mostSigBits xor (leastSigBits ushr 0x20) xor leastSigBits).toInt()

    fun toByteArray() = byteArray.copyOf()

    @JvmOverloads
    fun getMac(spec: String = ":"): String = buildString(0x11) {
        if (version != 0x1) {
            throw IllegalArgumentException("UUID version is $version not v1 : not supported")
        }
        val mac = leastSigBits and 0xFFFFFFFFFFFFL
        for (i in 0x5 downTo 0x0) {
            val value = ((mac ushr (i shl 0x3)) and 0xFF).toInt()
            append(HEX_UPPER[value ushr 0x4]).append(HEX_UPPER[value and 0xF])
            if (i > 0x0) {
                append(spec)
            }
        }
    }

    override fun toString(): String = when (version) {
        0x1 -> "UUID(uuid=${getString(
            upper = true,
            dash = false,
        )},version=$version,datetime=${getDateTime()},mac=${getMac()})"

        0x6, 0x7 -> "UUID(uuid=${getString(
            upper = true,
            dash = false,
        )},version=$version,datetime=${getDateTime()})"

        else -> "UUID(uuid=${getString(
            upper = true,
            dash = false,
        )},version=$version)"
    }

    fun getDateTime(): DateTime = DateTime.of(
        when (version) {
            0x1 -> {
                val timestamp =
                    ((mostSigBits and 0x0FFFL) shl 0x30) or
                        (((mostSigBits ushr 0x10) and 0x0FFFFL) shl 0x20) or
                        (mostSigBits ushr 0x20)
                fromUuidTimestamp(timestamp)
            }

            0x6 -> {
                val timestamp = ((mostSigBits ushr 0x10) shl 0xC) or (mostSigBits and 0x0FFFL)
                fromUuidTimestamp(timestamp)
            }

            0x7 -> Instant.fromEpochMilliseconds(mostSigBits ushr 0x10)

            else -> throw IllegalArgumentException("UUID version is $version not v1 or v6 or v7 : not supported")
        },
    )

    private fun fromUuidTimestamp(timestamp: Long): Instant {
        val seconds = timestamp / TICKS_PER_SECOND - UUID_EPOCH_SECONDS
        val nanos = timestamp % TICKS_PER_SECOND * 0x64L
        return Instant.fromEpochSeconds(seconds, nanos)
    }

    @JvmOverloads
    fun getString(upper: Boolean = false, dash: Boolean = true): String {
        val hex = if (upper) HEX_UPPER else HEX_LOWER
        val result = CharArray(if (dash) 0x24 else 0x20)
        var position = 0x0
        for (index in 0x0 until 0x10) {
            if (dash && (index == 0x4 || index == 0x6 || index == 0x8 || index == 0xA)) {
                result[position++] = '-'
            }
            val value = byteArray[index].toInt() and 0xFF
            result[position++] = hex[value ushr 0x4]
            result[position++] = hex[value and 0xF]
        }
        return result.concatToString()
    }

    fun getString(uuidFormatType: UUIDFormatType) = getString(uuidFormatType.isUpper, !uuidFormatType.isnotSpace)

    fun getBaseCodeString(baseCodec: BaseCodec): String = baseCodec.encode(byteArray)

    fun getBase2String(): String = getBaseCodeString(BaseType.BASE2)

    fun getBase16String(): String = getBaseCodeString(BaseType.BASE16)

    fun getBase64String(): String = getBaseCodeString(BaseType.BASE64)

    fun getBase256String(): String = getBaseCodeString(BaseType.BASE256)

    @OptIn(ExperimentalAtomicApi::class)
    companion object {
        @JvmStatic
        val MIN_VALUE: UUID = generatorUUID(ByteArray(SIZE_BYTES))

        @JvmStatic
        val MAX_VALUE: UUID = generatorUUID(ByteArray(SIZE_BYTES) { 0xFF.toByte() })

        const val SIZE_BYTES: Int = 0x10

        const val SIZE_BITS: Int = 0x20

        private const val UUID_EPOCH_SECONDS = 0x2D8539C80

        private const val UUID_EPOCH_100NS = 0x1B21DD213814000

        private const val TICKS_PER_SECOND = 0x989680

        private val HEX_LOWER =
            charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f')

        private val HEX_UPPER =
            charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F')

        private val EXPECTED_HYPHEN_POSITIONS = intArrayOf(0x8, 0xD, 0x12, 0x17)

        private val LAST_TIMESTAMP = AtomicLong(0x0L)

        private val CLOCK_SEQUENCE = AtomicInt(SystemSecureRandom.nextInt(0x4000))

        private fun testByteSize(size: Int) {
            require(size == SIZE_BYTES) { "UUID 必须是 16 字节, 当前 $size 字节" }
        }

        @JvmStatic
        fun fromByteArray(byteArray: ByteArray): UUID = generatorUUID(byteArray.copyOf())

        @JvmStatic
        fun fromByteString(byteString: ByteString): UUID = generatorUUID(byteString.toByteArray())

        /**
         * 解析 36 位带连字符或 32 位纯十六进制 UUID 字符串。
         *
         * @param uuidString 待解析的字符串，大小写均可
         * @return UUID 实例
         * @throws IllegalArgumentException 长度、连字符位置或十六进制字符不合法
         */
        @JvmStatic
        fun fromString(uuidString: String): UUID {
            val dashed = when (uuidString.length) {
                0x20 -> false
                0x24 -> true
                else -> throw IllegalArgumentException("Invalid UUID string: $uuidString")
            }
            if (dashed) {
                for (position in EXPECTED_HYPHEN_POSITIONS) {
                    if (uuidString[position] != '-') {
                        throw IllegalArgumentException("Invalid UUID string: $uuidString at index $position")
                    }
                }
            }
            val bytes = ByteArray(SIZE_BYTES)
            var stringIndex = 0x0
            var byteIndex = 0x0
            while (stringIndex < uuidString.length) {
                if (dashed && EXPECTED_HYPHEN_POSITIONS.contains(stringIndex)) {
                    stringIndex++
                    continue
                }
                val high = hexValue(uuidString[stringIndex])
                val low = hexValue(uuidString[stringIndex + 0x1])
                bytes[byteIndex++] = ((high shl 0x4) or low).toByte()
                stringIndex += 0x2
            }
            return generatorUUID(bytes)
        }

        private fun hexValue(char: Char): Int = when (char) {
            in '0'..'9' -> char - '0'
            in 'a'..'f' -> char - 'a' + 0xA
            in 'A'..'F' -> char - 'A' + 0xA
            else -> throw IllegalArgumentException("Invalid hex character: '$char'")
        }

        internal fun generatorUUID(byteArray: ByteArray): UUID {
            testByteSize(byteArray.size)
            return UUID(byteArray, readLong(byteArray, 0x0), readLong(byteArray, 0x8))
        }

        @JvmStatic
        fun fromBase2String(data: String, codec: BaseCodec): UUID = fromBaseCodeString(data, codec)

        @JvmStatic
        fun fromBase16String(data: String, codec: BaseCodec): UUID = fromBaseCodeString(data, codec)

        @JvmStatic
        fun fromBase64String(data: String, codec: BaseCodec): UUID = fromBaseCodeString(data, codec)

        @JvmStatic
        fun fromBase256String(data: String, codec: BaseCodec): UUID = fromBaseCodeString(data, codec)

        @JvmStatic
        fun fromBaseCodeString(data: String, codec: BaseCodec): UUID = generatorUUID(codec.decode(data))

        @JvmStatic
        fun fromSigBits(mostSigBits: Long, leastSigBits: Long): UUID {
            val bytes = ByteArray(SIZE_BYTES)
            writeLong(bytes, 0x0, mostSigBits)
            writeLong(bytes, 0x8, leastSigBits)
            return UUID(bytes, mostSigBits, leastSigBits)
        }

        private fun readLong(bytes: ByteArray, offset: Int): Long {
            var value = 0x0L
            for (index in 0x0 until 0x8) {
                value = (value shl 0x8) or (bytes[offset + index].toLong() and 0xFFL)
            }
            return value
        }

        private fun writeLong(bytes: ByteArray, offset: Int, value: Long) {
            for (index in 0x0 until 0x8) {
                bytes[offset + index] = (value ushr (0x38 - (index shl 0x3))).toByte()
            }
        }

        private fun applyVersionAndVariant(byteArray: ByteArray, version: Int) {
            byteArray[0x6] = (byteArray[0x6].toInt() and 0x0F or (version shl 0x04)).toByte()
            byteArray[0x8] = (byteArray[0x8].toInt() and 0x3F or 0x80).toByte()
        }

        private fun nextTimestamp(): Long {
            while (true) {
                val instant = Clock.System.now()
                val now =
                    instant.epochSeconds * TICKS_PER_SECOND +
                        instant.nanosecondsOfSecond / 0x64L +
                        UUID_EPOCH_100NS
                val last = LAST_TIMESTAMP.load()
                val next =
                    if (now > last) {
                        now
                    } else {
                        if (now < last) {
                            CLOCK_SEQUENCE.store((CLOCK_SEQUENCE.load() + 0x01) and 0x3FFF)
                        }
                        last + 0x01
                    }
                if (LAST_TIMESTAMP.compareAndSet(last, next)) return next
            }
        }

        private fun randomByte(size: Int): ByteArray = SystemSecureRandom.nextBytes(size)

        private fun randomNode(): ByteArray = randomByte(0x6).also { bytes ->
            bytes[0x0] = (bytes[0x0].toInt() or 0x01).toByte()
        }

        private fun buildV1(node: ByteArray): UUID {
            require(node.size == 0x6) { "节点必须是6字节" }
            val timestamp = nextTimestamp()
            val sequence = CLOCK_SEQUENCE.load()
            val bytes = ByteArray(0x10)
            bytes[0x0] = (timestamp ushr 0x18).toByte()
            bytes[0x1] = (timestamp ushr 0x10).toByte()
            bytes[0x2] = (timestamp ushr 0x8).toByte()
            bytes[0x3] = timestamp.toByte()
            bytes[0x4] = (timestamp ushr 0x28).toByte()
            bytes[0x5] = (timestamp ushr 0x20).toByte()
            val timeHighAndVersion = (((timestamp ushr 0x30) and 0x0FFFL) or 0x1000L).toInt()
            bytes[0x6] = (timeHighAndVersion ushr 0x8).toByte()
            bytes[0x7] = timeHighAndVersion.toByte()
            val clock = 0x8000 or sequence
            bytes[0x8] = (clock ushr 0x8).toByte()
            bytes[0x9] = clock.toByte()
            node.copyInto(bytes, 0xA, 0x0, 0x6)
            return generatorUUID(bytes)
        }

        @JvmStatic
        fun getV1(): UUID = buildV1(macAddressBytesNull ?: randomNode())

        @JvmStatic
        fun getV1RandomMac(): UUID = buildV1(randomNode())

        /**
         * 生成一个 UUID V3 版本，基于命名空间和名称的 MD5 哈希值。
         *
         * @param namepath 命名空间 UUID
         * @param user 用户提供的字符串
         * @return UUID V3 实例
         */
        @JvmStatic
        fun getV3(namepath: UUID, user: String): UUID {
            val bytes = HashType.MD5.hash(namepath.byteArray + user.encodeToByteArray())
            applyVersionAndVariant(bytes, version = 0x3)
            return generatorUUID(bytes)
        }

        @JvmStatic
        fun getV4(): UUID = randomByte(0x10).let {
            applyVersionAndVariant(it, version = 0x4)
            generatorUUID(it)
        }

        /**
         * 生成一个 UUID V5 版本，基于命名空间和名称的 SHA-1 哈希值。
         *
         * SHA-1 结果为 20 字节，按规范截取前 16 字节。
         *
         * @param namepath 命名空间 UUID
         * @param user 用户提供的字符串
         * @return UUID V5 实例
         */
        @JvmStatic
        fun getV5(namepath: UUID, user: String): UUID {
            val bytes = HashType.SHA1.hash(namepath.byteArray + user.encodeToByteArray()).copyOf(0x10)
            applyVersionAndVariant(bytes, version = 0x5)
            return generatorUUID(bytes)
        }

        /**
         * 生成一个 UUID V6 版本，使用 100 纳秒时间戳（高位在前，可按字符串排序）。
         *
         * @return UUID V6 实例
         */
        @JvmStatic
        fun getV6(): UUID {
            val timestamp = nextTimestamp() and 0x0FFFFFFFFFFFFFFFL
            val sequence = CLOCK_SEQUENCE.load()
            val node = randomNode()
            val bytes = ByteArray(SIZE_BYTES)
            writeLong(
                bytes,
                0x0,
                (timestamp ushr 0xC shl 0x10) or 0x6000L or (timestamp and 0x0FFFL),
            )
            val clock = 0x8000 or sequence
            bytes[0x8] = (clock ushr 0x8).toByte()
            bytes[0x9] = clock.toByte()
            node.copyInto(bytes, 0xA, 0x0, 0x6)
            return generatorUUID(bytes)
        }

        /**
         * 生成一个 UUID V7 版本，使用毫秒级时间戳（高位在前，可按字符串排序）。
         *
         * @return UUID V7 实例
         */
        @JvmStatic
        fun getV7(): UUID {
            val bytes = randomByte(SIZE_BYTES)
            val millis = Clock.System.now().toEpochMilliseconds()
            for (index in 0x0 until 0x6) {
                bytes[index] = (millis ushr ((0x5 - index) shl 0x3)).toByte()
            }
            applyVersionAndVariant(bytes, version = 0x7)
            return generatorUUID(bytes)
        }
    }
}
