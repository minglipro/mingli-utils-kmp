package com.mingliqiye.utils.buffer

import com.mingliqiye.utils.bytes.ByteOrder
import com.mingliqiye.utils.bytes.Charsets
import com.mingliqiye.utils.bytes.toJavaByteOrder
import com.mingliqiye.utils.bytes.toJavaCharset
import com.mingliqiye.utils.bytes.toKotlinByteOrder
import com.mingliqiye.utils.bytes.toKotlinCharset
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigDecimal
import java.math.BigInteger
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import java.nio.ByteBuffer as JByteBuffer
import java.nio.ByteOrder as JByteOrder
import java.nio.charset.Charset as JCharset

class ByteBufferJvmInteropTest {

    @Test
    fun javaNioByteBufferConversionsPreserveOrder() {
        val source = ByteBuffer.empty().order(ByteOrder.LITTLE_ENDIAN)
        source.putInt(0x01020304)

        val javaBuffer = source.toJavaByteBuffer()
        assertEquals(JByteOrder.LITTLE_ENDIAN, javaBuffer.order())
        assertEquals(0x4, javaBuffer.remaining())
        assertEquals(0x01020304, javaBuffer.getInt())
        assertEquals(0x4L, source.size)

        val javaSource = JByteBuffer.wrap(byteArrayOf(0x4, 0x3, 0x2, 0x1))
            .order(JByteOrder.LITTLE_ENDIAN)
        val converted = javaSource.toKotlinByteBuffer()
        assertEquals(ByteOrder.LITTLE_ENDIAN, converted.order())
        assertEquals(0x01020304, converted.getInt())
        assertEquals(0x0, javaSource.remaining())
    }

    @Test
    fun streamConversions() {
        val source = ByteBuffer.empty().apply { putByteArray(byteArrayOf(0x1, 0x2, 0x3)) }
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3), source.toJavaInputStream().readBytes())
        assertEquals(0x3L, source.size)

        val output = ByteArrayOutputStream()
        source.writeTo(output)
        assertContentEquals(byteArrayOf(0x1, 0x2, 0x3), output.toByteArray())
        assertContentEquals(
            byteArrayOf(0x1, 0x2, 0x3),
            source.toJavaOutputStream().toByteArray(),
        )

        val fromInput = ByteArrayInputStream(byteArrayOf(0x4, 0x5)).toKotlinByteBuffer()
        assertContentEquals(byteArrayOf(0x4, 0x5), fromInput.toByteArray())

        val byteArrayOutput = ByteArrayOutputStream().apply { write(byteArrayOf(0x6)) }
        val fromOutput = byteArrayOutput.toKotlinByteBuffer()
        assertContentEquals(byteArrayOf(0x6), fromOutput.toByteArray())
        assertEquals(0x1, byteArrayOutput.toByteArray().size)
    }

    @Test
    fun bigIntegerConversions() {
        val values = listOf(
            BigInteger.ZERO,
            BigInteger.ONE,
            BigInteger.valueOf(0x7FFFFFFFFFFFFFFFL),
            BigInteger("-123456789012345678901234567890"),
        )
        for (value in values) {
            val buffer = value.toByteBuffer()
            assertEquals(value, ByteBuffer.wrap(buffer.toByteArray()).toBigInteger())
            assertEquals(value, buffer.toBigInteger())
        }

        val wire = BigInteger.valueOf(0x1234L).toByteBuffer()
        val reader = ByteBuffer.wrap(wire.toByteArray())
        val length = reader.getVarInt()
        assertEquals(0x2, length)
        assertContentEquals(byteArrayOf(0x12, 0x34), reader.getByteArray(length))

        assertFailsWith<IllegalArgumentException> {
            ByteBuffer.wrap(byteArrayOf(0x0)).toBigInteger()
        }
    }

    @Test
    fun bigDecimalConversions() {
        val values = listOf(
            BigDecimal("0"),
            BigDecimal("123.45"),
            BigDecimal("-0.0001"),
            BigDecimal("12345678901234567890.123456789"),
        )
        for (value in values) {
            assertEquals(value, ByteBuffer.wrap(value.toByteBuffer().toByteArray()).toBigDecimal())

            val little = ByteBuffer.wrap(
                value.toByteBuffer(ByteOrder.LITTLE_ENDIAN).toByteArray(),
            ).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(value, little.toBigDecimal())
        }
    }

    @Test
    fun byteOrderConversions() {
        assertEquals(JByteOrder.BIG_ENDIAN, ByteOrder.BIG_ENDIAN.toJavaByteOrder())
        assertEquals(JByteOrder.LITTLE_ENDIAN, ByteOrder.LITTLE_ENDIAN.toJavaByteOrder())
        assertEquals(ByteOrder.BIG_ENDIAN, JByteOrder.BIG_ENDIAN.toKotlinByteOrder())
        assertEquals(ByteOrder.LITTLE_ENDIAN, JByteOrder.LITTLE_ENDIAN.toKotlinByteOrder())
    }

    @Test
    fun charsetConversions() {
        assertEquals(JCharset.forName("UTF-8"), Charsets.UTF_8.toJavaCharset())
        assertEquals(JCharset.forName("UTF-16LE"), Charsets.UTF_16LE.toJavaCharset())
        assertEquals(Charsets.UTF_8, JCharset.forName("UTF-8").toKotlinCharset())
        assertEquals(Charsets.UTF_16LE, JCharset.forName("UTF-16LE").toKotlinCharset())
    }
}
