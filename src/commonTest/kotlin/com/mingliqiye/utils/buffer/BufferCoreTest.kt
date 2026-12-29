package com.mingliqiye.utils.buffer

import com.mingliqiye.utils.bytes.ByteFlags
import com.mingliqiye.utils.bytes.ByteOrder
import com.mingliqiye.utils.bytes.Charset
import com.mingliqiye.utils.bytes.Charsets
import com.mingliqiye.utils.exception.BufferUnderflowException
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.uuid.UUID
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.io.Buffer as IoBuffer

private enum class IntEnum(override val byteEnumValue: Int) : ByteEnumInt {
    FIRST(0x1),
    SECOND(0x2FF),
}

private enum class LongEnum(override val byteEnumValue: ULong) : ByteEnumULong {
    LOW(0x1UL),
    FULL(0xFFFFFFFFFFFFFFFFuL),
}

private enum class PlainEnum {
    ALPHA,
    BETA,
}

private fun dynamicBuffer(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteBuffer =
    ByteBuffer.empty().order(byteOrder).apply { putByteArray(bytes) }

private data class SampleEntity(val value: Int, val name: String) : BufferEntity {
    companion object Mapper : BufferEntityMapper<SampleEntity>() {
        override fun write(data: SampleEntity, buffer: BaseByteBuffer<*>) {
            buffer.putInt(data.value)
            buffer.putString(data.name)
        }

        override fun read(buffer: BaseByteBuffer<*>): SampleEntity = SampleEntity(buffer.getInt(), buffer.getString())
    }
}

class BufferCoreTest {

    @Test
    fun primitivesRespectByteOrder() {
        val big = ByteBuffer.empty()
        big.putChar('中')
        big.putShort(0x1234.toShort())
        big.putInt(0x12345678)
        big.putLong(0x123456789ABCDEF0L)
        big.putFloat(Float.fromBits(0x3FC00000))
        big.putDouble(Double.fromBits(0x4004000000000000L))

        assertEquals('中', big.getChar())
        assertEquals(0x1234.toShort(), big.getShort())
        assertEquals(0x12345678, big.getInt())
        assertEquals(0x123456789ABCDEF0L, big.getLong())
        assertEquals(Float.fromBits(0x3FC00000), big.getFloat())
        assertEquals(Double.fromBits(0x4004000000000000L), big.getDouble())
        assertTrue(big.isEmpty)

        val little = ByteBuffer.empty().order(ByteOrder.LITTLE_ENDIAN)
        little.putInt(0x01020304)
        assertContentEquals(byteArrayOf(0x04, 0x03, 0x02, 0x01), little.toByteArray())

        val decoded = ByteBuffer.wrap(little.toByteArray()).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(0x01020304, decoded.getInt())
    }

    @Test
    fun usesKotlinxIoBufferAsUnderlyingStorage() {
        val raw = IoBuffer()
        val buffer = ByteBuffer.wrap(raw)
        buffer.putByteArray(byteArrayOf(0x10, 0x20, 0x30))

        assertEquals(0x3L, raw.size)
        assertEquals(0x3L, buffer.size)
        raw.skip(0x1)
        assertEquals(0x2L, buffer.size)
        assertContentEquals(byteArrayOf(0x20, 0x30), buffer.toByteArray())
    }

    @Test
    fun clearSkipCopyAndEmptyState() {
        val buffer = dynamicBuffer(byteArrayOf(0x1, 0x2, 0x3, 0x4))
        val copy = buffer.copy()

        assertEquals(0x4L, buffer.size)
        assertEquals(0x4L, buffer.remaining)
        assertTrue(buffer.hasRemaining)
        assertFalse(buffer.isEmpty)
        assertTrue(buffer.isNotEmpty)
        assertTrue(buffer.isBigEndian)
        assertFalse(buffer.isLittleEndian)

        buffer.skip(0x2)
        assertContentEquals(byteArrayOf(0x3, 0x4), buffer.toByteArray())
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3, 0x4), copy.toByteArray())

        buffer.clear()
        assertTrue(buffer.isEmpty)
        assertEquals(0x0L, buffer.size)
        assertFailsWith<BufferUnderflowException> { buffer.getByte() }
    }

    @Test
    fun booleanValidation() {
        assertTrue(ByteBuffer.wrap(byteArrayOf(0x1)).getBoolean())
        assertFalse(ByteBuffer.wrap(byteArrayOf(0x0)).getBoolean())
        assertFailsWith<IllegalArgumentException> { ByteBuffer.wrap(byteArrayOf(0x2)).getBoolean() }
    }

    @Test
    fun allTypesRoundTrip() {
        val instant = Instant.fromEpochSeconds(0x621537EEL, 0x75BCD15)
        val dateTime = DateTime.of(instant, TimeZone.UTC)
        val uuid = UUID.fromByteArray(ByteArray(0x10) { index -> (index + 0x1).toByte() })

        val output = ByteBuffer.empty()
        output.putByte(0x7F.toByte())
        output.putBoolean(true)
        output.putChar('中')
        output.putShort(0x1234.toShort())
        output.putInt(0x12345678)
        output.putLong(0x123456789ABCDEF0L)
        output.putFloat(Float.fromBits(0x3FC00000))
        output.putDouble(Double.fromBits(0x4004000000000000L))
        output.putFlag(ByteFlags(0xA5.toByte()))
        output.putByteArray(byteArrayOf(0x1, 0x2, 0x3))
        output.putCharArray(charArrayOf('a', '中'))
        output.putShortArray(shortArrayOf(0x10.toShort(), (-0x2).toShort()))
        output.putIntArray(intArrayOf(0x1020304, -0x1))
        output.putLongArray(longArrayOf(0x1020304050607L, -0x2L))
        output.putFloatArray(floatArrayOf(Float.fromBits(0x3F800000), Float.fromBits(0x40000000)))
        output.putDoubleArray(
            doubleArrayOf(
                Double.fromBits(0x3FF0000000000000L),
                Double.fromBits(0x4000000000000000L),
            ),
        )
        output.putBooleanArray(booleanArrayOf(true, false))
        output.putString("A中")
        output.putString("A中", Charsets.UTF_16LE)
        output.putString("")
        output.putVarByte((-0x1).toByte())
        output.putVarUByte(0xFFu)
        output.putVarShort(0x1234.toShort())
        output.putVarUShort(0xABCDu)
        output.putVarInt(-0x1)
        output.putVarUInt(0x89ABCDEFu)
        output.putVarLong(-0x2L)
        output.putVarULong(0xFFFFFFFFFFFFFFFFuL)
        output.putInstant(instant)
        output.putDateTime(dateTime)
        output.putUUID(uuid)
        output.putEnum(IntEnum.SECOND)
        output.putEnum(LongEnum.FULL)
        output.putEnum(PlainEnum.BETA)

        val input = ByteBuffer.wrap(output.toByteArray())
        assertEquals(0x7F.toByte(), input.getByte())
        assertTrue(input.getBoolean())
        assertEquals('中', input.getChar())
        assertEquals(0x1234.toShort(), input.getShort())
        assertEquals(0x12345678, input.getInt())
        assertEquals(0x123456789ABCDEF0L, input.getLong())
        assertEquals(Float.fromBits(0x3FC00000), input.getFloat())
        assertEquals(Double.fromBits(0x4004000000000000L), input.getDouble())
        assertEquals(0xA5.toByte(), input.getFlag().toByte())
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3), input.getByteArray(0x3))
        assertContentEquals(charArrayOf('a', '中'), input.getCharArray(0x2))
        assertContentEquals(shortArrayOf(0x10.toShort(), (-0x2).toShort()), input.getShortArray(0x2))
        assertContentEquals(intArrayOf(0x1020304, -0x1), input.getIntArray(0x2))
        assertContentEquals(longArrayOf(0x1020304050607L, -0x2L), input.getLongArray(0x2))
        assertContentEquals(
            floatArrayOf(Float.fromBits(0x3F800000), Float.fromBits(0x40000000)),
            input.getFloatArray(0x2),
        )
        assertContentEquals(
            doubleArrayOf(
                Double.fromBits(0x3FF0000000000000L),
                Double.fromBits(0x4000000000000000L),
            ),
            input.getDoubleArray(0x2),
        )
        assertContentEquals(booleanArrayOf(true, false), input.getBooleanArray(0x2))
        assertEquals("A中", input.getString())
        assertEquals("A中", input.getString(Charsets.UTF_16LE))
        assertEquals("", input.getString())
        assertEquals((-0x1).toByte(), input.getVarByte())
        assertEquals(0xFFu, input.getVarUByte())
        assertEquals(0x1234.toShort(), input.getVarShort())
        assertEquals(0xABCDu, input.getVarUShort())
        assertEquals(-0x1, input.getVarInt())
        assertEquals(0x89ABCDEFu, input.getVarUInt())
        assertEquals(-0x2L, input.getVarLong())
        assertEquals(0xFFFFFFFFFFFFFFFFuL, input.getVarULong())
        assertEquals(instant, input.getInstant())
        assertEquals(dateTime, input.getDateTime(TimeZone.UTC))
        assertContentEquals(uuid.toByteArray(), input.getUUID().toByteArray())
        assertEquals(IntEnum.SECOND, input.getEnum<IntEnum>())
        assertEquals(LongEnum.FULL, input.getEnum<LongEnum>())
        assertEquals(PlainEnum.BETA, input.getEnum<PlainEnum>())
        assertTrue(input.isEmpty)
    }

    @Test
    fun localDateTimeUsesTimeZone() {
        val local = LocalDateTime(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0)

        val utc = ByteBuffer.empty()
        utc.putDateTime(DateTime.of(local, TimeZone.UTC))
        assertEquals(local, utc.getLocalDateTime(TimeZone.UTC))

        val systemZone = ByteBuffer.empty()
        systemZone.putLocalDateTime(local)
        assertEquals(local, systemZone.getLocalDateTime())
    }

    @Test
    fun stringsRespectCharsetAndLengthPrefix() {
        val buffer = ByteBuffer.empty()
        buffer.putString("A中", Charsets.UTF_16LE)
        assertContentEquals(
            byteArrayOf(0x4, 0x41, 0x0, 0x2D, 0x4E),
            buffer.toByteArray(),
        )

        val encoded = Charset.forName("utf-16le").encode("A中")
        assertContentEquals(byteArrayOf(0x41, 0x0, 0x2D, 0x4E), encoded)
        assertEquals("A中", Charsets.UTF_16LE.decode(encoded))
        assertEquals("A中", Charsets.UTF_8.decode("A中".encodeToByteArray()))
        assertContentEquals(byteArrayOf(0x41, 0x3F), Charsets.US_ASCII.encode("Aé"))
        assertContentEquals(byteArrayOf(0xE9.toByte()), Charsets.ISO_8859_1.encode("é"))
    }

    @Test
    fun underflowIsWrappedAsBufferUnderflowException() {
        assertFailsWith<BufferUnderflowException> { ByteBuffer.empty().getInt() }
        assertFailsWith<BufferUnderflowException> { ByteBuffer.wrap(byteArrayOf(0x1)).getByteArray(0x2) }
        assertFailsWith<BufferUnderflowException> {
            ByteBuffer.wrap(byteArrayOf(0x2, 0x41)).getString()
        }
        assertFailsWith<BufferUnderflowException> {
            ByteBuffer.wrap(byteArrayOf(0x1)).skip(0x2)
        }
    }

    @Test
    fun transfersWithKotlinxIoSourceAndSink() {
        val buffer = dynamicBuffer(byteArrayOf(0x1, 0x2, 0x3))
        val sink = IoBuffer()

        buffer.writeTo(sink)
        assertEquals(0x3L, sink.size)
        assertEquals(0x3L, buffer.size)
        assertEquals(0x3L, buffer.transferTo(sink))
        assertEquals(0x6L, sink.size)
        assertTrue(buffer.isEmpty)

        val source = IoBuffer().apply { write(byteArrayOf(0x4, 0x5)) }
        val target = ByteBuffer.empty()
        assertEquals(0x2L, target.transferFrom(source))
        assertContentEquals(byteArrayOf(0x4, 0x5), target.toByteArray())
    }

    @Test
    fun dynamicBufferImplementsBaseAndRejectsNioStateOperations() {
        val buffer: BaseByteBuffer<ByteBuffer> = ByteBuffer.empty()
        buffer.putInt(0x01020304)
        assertEquals(0x4L, buffer.size)
        assertEquals(0x01020304, buffer.getInt())
        assertFalse(buffer.isReadOnly)
        assertFailsWith<UnsupportedOperationException> { buffer.position }
        assertFailsWith<UnsupportedOperationException> { buffer.limit }
        assertFailsWith<UnsupportedOperationException> { buffer.flip() }
        assertFailsWith<UnsupportedOperationException> { buffer.duplicate() }
    }

    @Test
    fun entityMapperEncodesAndDecodes() {
        val entity = SampleEntity(0x2A, "实体")
        val mapper = SampleEntity.Mapper

        val encoded = mapper.encode(entity)
        assertEquals(entity, mapper.decode(encoded))

        val encodedWithSize = mapper.encodeWithSize(entity)
        assertEquals(entity, mapper.decodeWithSize(encodedWithSize))

        val buffer = ByteBuffer.empty()
        buffer.put(mapper.encode(entity))
        buffer.putByte(0x7F.toByte())
        assertEquals(entity, mapper.decode(buffer))
        assertEquals(0x7F.toByte(), buffer.getByte())
    }

    @Test
    fun byteFlagsRoundTrip() {
        val flags = ByteFlags(0xAA.toByte())
        val buffer = ByteBuffer.empty()
        buffer.putFlag(flags)
        assertEquals(flags, buffer.getFlag())
        assertEquals(0xA5.toByte(), ByteFlags(0xA5.toByte()).toByte())
    }
}
