package com.mingliqiye.utils.uuid

import com.mingliqiye.utils.base.BaseCodec
import com.mingliqiye.utils.base.BaseType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class UUIDTest {

    private val dnsNamespace = UUID.fromString("6ba7b810-9dad-11d1-80b4-00c04fd430c8")

    @Test
    fun v3AndV5MatchRfcVectors() {
        val v3 = UUID.getV3(dnsNamespace, "www.example.com")
        val v5 = UUID.getV5(dnsNamespace, "www.example.com")

        assertEquals("5df41881-3aed-3515-88a7-2f4a814cf09e", v3.getString())
        assertEquals("2ed6657d-e927-568b-95e1-2665a8aea6a2", v5.getString())
        assertEquals(0x3, v3.version)
        assertEquals(0x5, v5.version)
        assertTrue(v3.toString().contains("version=3"))
        assertTrue(v5.toString().contains("version=5"))
    }

    @Test
    fun v1AndV6TimestampDecodingMatchesKnownValues() {
        val expected = Instant.fromEpochSeconds(0x32F623B0L, 0xCED3FF8)
        val v1 = UUID.fromString("f81d4fae-7dec-11d0-a765-00a0c91e6bf6")
        val v6 = UUID.fromString("1d07decf-81d4-6fae-9234-00a0c91e6bf6")

        assertEquals(0x1, v1.version)
        assertEquals(0x6, v6.version)
        assertEquals(expected, v1.getDateTime().toInstant())
        assertEquals(expected, v6.getDateTime().toInstant())
        assertEquals("00:A0:C9:1E:6B:F6", v1.getMac())
        assertNotEquals(v1.getMac(), v1.getMac("-"))
    }

    @Test
    fun v7TimestampDecodingMatchesKnownValue() {
        val v7 = UUID.fromString("018f5a3c-9d20-7e8b-9c0d-1e2f3a4b5c6d")

        assertEquals(0x7, v7.version)
        assertEquals(0x18F5A3C9D20L, v7.getDateTime().toInstant().toEpochMilliseconds())
    }

    @Test
    fun generatedUuidsHaveValidVersionVariantAndTimestamp() {
        val before = Clock.System.now().toEpochMilliseconds()
        val v4 = UUID.getV4()
        val v1 = UUID.getV1RandomMac()
        val v6 = UUID.getV6()
        val v7 = UUID.getV7()
        val after = Clock.System.now().toEpochMilliseconds()

        assertEquals(0x4, v4.version)
        assertEquals(0x1, v1.version)
        assertEquals(0x6, v6.version)
        assertEquals(0x7, v7.version)
        for (uuid in listOf(v1, v4, v6, v7)) {
            assertVariant(uuid)
        }
        assertMulticastNode(v1)
        assertMulticastNode(v6)

        val beforeSeconds = before / 0x3E8
        val afterSeconds = after / 0x3E8
        assertTrue(v1.getDateTime().toInstant().epochSeconds in (beforeSeconds - 0x1)..(afterSeconds + 0x1))
        assertTrue(v6.getDateTime().toInstant().epochSeconds in (beforeSeconds - 0x1)..(afterSeconds + 0x1))
        assertTrue(v7.getDateTime().toInstant().toEpochMilliseconds() in before..after)
    }

    @Test
    fun v6IsLexicographicallyMonotonic() {
        val first = UUID.getV6()
        val second = UUID.getV6()
        assertTrue(first.getString() < second.getString())
    }

    @Test
    fun stringFormattingAndParsing() {
        val value = UUID.fromString("01234567-89ab-cdef-8123-456789abcdef")

        assertEquals("01234567-89ab-cdef-8123-456789abcdef", value.getString())
        assertEquals("0123456789ABCDEF8123456789ABCDEF", value.getString(upper = true, dash = false))
        assertEquals(value, UUID.fromString(value.getString()))
        assertEquals(value, UUID.fromString(value.getString(upper = true, dash = false)))
        assertFailsWith<IllegalArgumentException> {
            UUID.fromString("01234567-89ab-cdef-8123-456789abcde")
        }
        assertFailsWith<IllegalArgumentException> {
            UUID.fromString("01234567=89ab-cdef-8123-456789abcdef")
        }
        assertFailsWith<IllegalArgumentException> {
            UUID.fromString("01234567-89ab-cdef-8123-456789abcdeg")
        }
        assertFailsWith<IllegalArgumentException> { value.getMac() }
        assertFailsWith<IllegalArgumentException> { value.getDateTime() }
    }

    @Test
    fun byteArraysAreDefensivelyCopied() {
        val source = ByteArray(0x10) { index -> index.toByte() }
        val value = UUID.fromByteArray(source)
        source[0x0] = 0x7F
        assertEquals(0x0, value.toByteArray()[0x0].toInt())

        val copy = value.toByteArray()
        copy[0x0] = 0x7F
        assertEquals(0x0, value.toByteArray()[0x0].toInt())
        assertEquals(value, UUID.fromByteArray(value.toByteArray()))
    }

    @Test
    fun minMaxAndSigBits() {
        assertTrue(UUID.MIN_VALUE.toByteArray().all { it == 0x0.toByte() })
        assertTrue(UUID.MAX_VALUE.toByteArray().all { it == 0xFF.toByte() })

        val most = 0x0123456789ABCDEFL
        val least = 0x8123456789ABCDEFuL.toLong()
        val value = UUID.fromSigBits(most, least)
        assertEquals(most, value.mostSigBits)
        assertEquals(least, value.leastSigBits)
        assertEquals(value, UUID.fromByteArray(value.toByteArray()))
    }

    @Test
    fun baseCodecRoundTrips() {
        val value = UUID.fromString("01234567-89ab-cdef-8123-456789abcdef")

        assertEquals(value, UUID.fromBase2String(value.getBase2String(), BaseType.BASE2))
        assertEquals(value, UUID.fromBase16String(value.getBase16String(), BaseType.BASE16))
        assertEquals(value, UUID.fromBase64String(value.getBase64String(), BaseType.BASE64))
        assertEquals(value, UUID.fromBase256String(value.getBase256String(), BaseType.BASE256))
        assertEquals(BaseType.BASE64.encode(value.toByteArray()), value.getBase64String())

        assertFailsWith<IllegalArgumentException> {
            UUID.fromBase64String(BaseType.BASE64.encode(ByteArray(0x1)), BaseType.BASE64)
        }

        val raw = ByteArray(0x10) { index -> (index + 0x1).toByte() }
        val customCodec = object : BaseCodec {
            override fun encode(bytes: ByteArray): String = "ignored"
            override fun decode(string: String): ByteArray = raw.copyOf()
        }
        assertEquals(UUID.fromByteArray(raw), UUID.fromBase2String("not-base2", customCodec))
    }

    private fun assertVariant(uuid: UUID) {
        assertEquals(0x80, uuid.toByteArray()[0x8].toInt() and 0xC0)
    }

    private fun assertMulticastNode(uuid: UUID) {
        assertEquals(0x1, uuid.toByteArray()[0xA].toInt() and 0x1)
    }
}
