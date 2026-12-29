package com.mingliqiye.utils.buffer

import com.mingliqiye.utils.bytes.ByteFlags
import com.mingliqiye.utils.bytes.ByteOrder
import com.mingliqiye.utils.bytes.Charsets
import com.mingliqiye.utils.exception.BufferOverflowException
import com.mingliqiye.utils.exception.BufferUnderflowException
import com.mingliqiye.utils.exception.InvalidMarkException
import com.mingliqiye.utils.exception.ReadOnlyBufferException
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.uuid.UUID
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Instant

private enum class FixedIntEnum(override val byteEnumValue: Int) : ByteEnumInt {
    FIRST(0x1),
    SECOND(0x2FF),
}

private enum class FixedLongEnum(override val byteEnumValue: ULong) : ByteEnumULong {
    LOW(0x1UL),
    FULL(0xFFFFFFFFFFFFFFFFuL),
}

private enum class FixedPlainEnum {
    ALPHA,
    BETA,
}

class FixedByteBufferTest {

    @Test
    fun implementsBaseByteBufferAndNioOperations() {
        val base: BaseByteBuffer<FixedByteBuffer> = FixedByteBuffer.allocate(0x8)
        base.putInt(0x01020304)
        assertEquals(0x4, base.position)
        assertEquals(0x4L, base.size)
        assertEquals(0x8, base.capacity)
        val duplicate = base.duplicate()
        duplicate.position(0x0)
        assertEquals(0x01020304, duplicate.getInt())
        base.flip()
        val slice = base.slice()
        assertEquals(0x4, slice.capacity)
        assertEquals(0x4, slice.limit)
        assertEquals(0x0, slice.position)
        val readOnly = base.asReadOnly()
        assertTrue(readOnly.isReadOnly)
        assertFailsWith<ReadOnlyBufferException> { readOnly.putByte(0x1) }
    }

    @Test
    fun wrapExternalArrayIsZeroCopy() {
        val external = ByteArray(0x8)
        val buffer = FixedByteBuffer.wrap(external, ByteOrder.BIG_ENDIAN)

        assertSame(external, buffer.backingArray)
        assertEquals(0x0, buffer.backingOffset)
        assertEquals(0x8, buffer.capacity)
        assertEquals(0x0, buffer.position)
        assertEquals(0x8, buffer.limit)

        buffer.putInt(0x01020304)
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3, 0x4), external.copyOfRange(0x0, 0x4))
        assertEquals(0x4, buffer.position)

        external[0x4] = 0x7F.toByte()
        buffer.position(0x4)
        assertEquals(0x7F.toByte(), buffer.getByte())
        assertEquals(0x5, buffer.position)
    }

    @Test
    fun wrapWindowUsesOffsetAndLengthWithoutCopy() {
        val external = ByteArray(0x8) { 0x55.toByte() }
        val buffer = FixedByteBuffer.wrap(external, 0x2, 0x4)

        assertSame(external, buffer.backingArray)
        assertEquals(0x2, buffer.backingOffset)
        assertEquals(0x4, buffer.capacity)
        assertEquals(0x4, buffer.limit)

        buffer.putInt(0x01020304)
        assertEquals(0x55.toByte(), external[0x0])
        assertEquals(0x55.toByte(), external[0x1])
        assertContentEquals(
            byteArrayOf(0x1, 0x2, 0x3, 0x4),
            external.copyOfRange(0x2, 0x6),
        )
        assertEquals(0x55.toByte(), external[0x6])
        assertEquals(0x55.toByte(), external[0x7])
        assertFailsWith<BufferOverflowException> { buffer.putByte(0x1) }
    }

    @Test
    fun allocateIsFixedCapacity() {
        val buffer = FixedByteBuffer.allocate(0x4)
        assertEquals(0x4, buffer.capacity)
        assertEquals(0x4, buffer.limit)
        assertEquals(0x0, buffer.position)

        buffer.putInt(0x01020304)
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3, 0x4), buffer.backingArray)
        assertFailsWith<BufferOverflowException> { buffer.putByte(0x5) }
        assertEquals(0x4, buffer.position)

        buffer.flip()
        assertEquals(0x01020304, buffer.getInt())
        assertTrue(buffer.isEmpty)
        assertFailsWith<BufferUnderflowException> { buffer.getByte() }
    }

    @Test
    fun positionLimitMarkAndCompact() {
        val buffer = FixedByteBuffer.allocate(0x4)
        buffer.putByteArray(byteArrayOf(0x11, 0x22, 0x33, 0x44))
        buffer.flip()

        assertEquals(0x11.toByte(), buffer.getByte())
        buffer.mark()
        assertEquals(0x22.toByte(), buffer.getByte())
        buffer.reset()
        assertEquals(0x1, buffer.position)
        assertEquals(0x22.toByte(), buffer.getByte())
        buffer.rewind()
        assertEquals(0x0, buffer.position)

        buffer.position(0x2)
        buffer.limit(0x3)
        assertFailsWith<IllegalArgumentException> { buffer.position(0x4) }
        assertFailsWith<IllegalArgumentException> { buffer.limit(0x5) }

        buffer.limit(0x4)
        buffer.position(0x2)
        buffer.compact()
        assertEquals(0x2, buffer.position)
        assertEquals(0x4, buffer.limit)
        buffer.flip()
        assertContentEquals(byteArrayOf(0x33, 0x44), buffer.getByteArray(0x2))
    }

    @Test
    fun primitivesRespectByteOrder() {
        val big = FixedByteBuffer.allocate(0x40)
        big.putChar('中')
        big.putShort(0x1234.toShort())
        big.putInt(0x12345678)
        big.putLong(0x123456789ABCDEF0L)
        big.putFloat(Float.fromBits(0x3FC00000))
        big.putDouble(Double.fromBits(0x4004000000000000L))
        big.flip()

        assertEquals('中', big.getChar())
        assertEquals(0x1234.toShort(), big.getShort())
        assertEquals(0x12345678, big.getInt())
        assertEquals(0x123456789ABCDEF0L, big.getLong())
        assertEquals(Float.fromBits(0x3FC00000), big.getFloat())
        assertEquals(Double.fromBits(0x4004000000000000L), big.getDouble())
        assertTrue(big.isEmpty)

        val little = FixedByteBuffer.allocate(0x4, ByteOrder.LITTLE_ENDIAN)
        little.putInt(0x01020304)
        assertContentEquals(byteArrayOf(0x4, 0x3, 0x2, 0x1), little.backingArray)
        little.flip()
        assertEquals(0x01020304, little.getInt())
    }

    @Test
    fun allTypesRoundTrip() {
        val instant = Instant.fromEpochSeconds(0x621537EEL, 0x75BCD15)
        val dateTime = DateTime.of(instant, TimeZone.UTC)
        val uuid = UUID.fromByteArray(ByteArray(0x10) { index -> (index + 0x1).toByte() })

        val output = FixedByteBuffer.allocate(0x200)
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
        output.putByteArray(byteArrayOf(0x9, 0x8, 0x7, 0x6), 0x1, 0x2)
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
        output.putEnum(FixedIntEnum.SECOND)
        output.putEnum(FixedLongEnum.FULL)
        output.putEnum(FixedPlainEnum.BETA)

        output.flip()
        assertEquals(0x7F.toByte(), output.getByte())
        assertTrue(output.getBoolean())
        assertEquals('中', output.getChar())
        assertEquals(0x1234.toShort(), output.getShort())
        assertEquals(0x12345678, output.getInt())
        assertEquals(0x123456789ABCDEF0L, output.getLong())
        assertEquals(Float.fromBits(0x3FC00000), output.getFloat())
        assertEquals(Double.fromBits(0x4004000000000000L), output.getDouble())
        assertEquals(0xA5.toByte(), output.getFlag().toByte())
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3), output.getByteArray(0x3))
        assertContentEquals(byteArrayOf(0x8, 0x7), output.getByteArray(0x2))
        assertContentEquals(charArrayOf('a', '中'), output.getCharArray(0x2))
        assertContentEquals(shortArrayOf(0x10.toShort(), (-0x2).toShort()), output.getShortArray(0x2))
        assertContentEquals(intArrayOf(0x1020304, -0x1), output.getIntArray(0x2))
        assertContentEquals(longArrayOf(0x1020304050607L, -0x2L), output.getLongArray(0x2))
        assertContentEquals(
            floatArrayOf(Float.fromBits(0x3F800000), Float.fromBits(0x40000000)),
            output.getFloatArray(0x2),
        )
        assertContentEquals(
            doubleArrayOf(
                Double.fromBits(0x3FF0000000000000L),
                Double.fromBits(0x4000000000000000L),
            ),
            output.getDoubleArray(0x2),
        )
        assertContentEquals(booleanArrayOf(true, false), output.getBooleanArray(0x2))
        assertEquals("A中", output.getString())
        assertEquals("A中", output.getString(Charsets.UTF_16LE))
        assertEquals("", output.getString())
        assertEquals((-0x1).toByte(), output.getVarByte())
        assertEquals(0xFFu, output.getVarUByte())
        assertEquals(0x1234.toShort(), output.getVarShort())
        assertEquals(0xABCDu, output.getVarUShort())
        assertEquals(-0x1, output.getVarInt())
        assertEquals(0x89ABCDEFu, output.getVarUInt())
        assertEquals(-0x2L, output.getVarLong())
        assertEquals(0xFFFFFFFFFFFFFFFFuL, output.getVarULong())
        assertEquals(instant, output.getInstant())
        assertEquals(dateTime, output.getDateTime(TimeZone.UTC))
        assertContentEquals(uuid.toByteArray(), output.getUUID().toByteArray())
        assertEquals(FixedIntEnum.SECOND, output.getEnum<FixedIntEnum>())
        assertEquals(FixedLongEnum.FULL, output.getEnum<FixedLongEnum>())
        assertEquals(FixedPlainEnum.BETA, output.getEnum<FixedPlainEnum>())
        assertTrue(output.isEmpty)
    }

    @Test
    fun localDateTimeUsesTimeZone() {
        val local = LocalDateTime(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0)

        val utc = FixedByteBuffer.allocate(0x20)
        utc.putDateTime(DateTime.of(local, TimeZone.UTC))
        utc.flip()
        assertEquals(local, utc.getLocalDateTime(TimeZone.UTC))

        val systemZone = FixedByteBuffer.allocate(0x20)
        systemZone.putLocalDateTime(local)
        systemZone.flip()
        assertEquals(local, systemZone.getLocalDateTime())
    }

    @Test
    fun invalidReadsAndWrites() {
        val empty = FixedByteBuffer.wrap(byteArrayOf())
        assertFalse(empty.hasRemaining)
        assertFailsWith<BufferUnderflowException> { empty.getByte() }
        assertFailsWith<BufferUnderflowException> { empty.getInt() }

        val one = FixedByteBuffer.allocate(0x1)
        one.putByte(0x1)
        assertFailsWith<BufferOverflowException> { one.putShort(0x2) }
        assertEquals(0x1, one.position)

        assertFailsWith<IllegalArgumentException> {
            FixedByteBuffer.wrap(byteArrayOf(0x2)).getBoolean()
        }
        assertFailsWith<InvalidMarkException> { empty.reset() }
    }

    @Test
    fun toByteArrayReturnsRemainingCopy() {
        val external = byteArrayOf(0x1, 0x2, 0x3, 0x4)
        val buffer = FixedByteBuffer.wrap(external)
        buffer.position(0x1)
        buffer.limit(0x3)

        val remaining = buffer.toByteArray()
        assertContentEquals(byteArrayOf(0x2, 0x3), remaining)
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3, 0x4), external)

        remaining[0x0] = 0x7F
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3, 0x4), external)
        assertEquals(0x1, buffer.position)
        assertEquals(0x3, buffer.limit)
    }
}
