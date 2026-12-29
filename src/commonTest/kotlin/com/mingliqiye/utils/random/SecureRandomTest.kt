package com.mingliqiye.utils.random

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SecureRandomTest {

    @Test
    fun generatesRandomBytes() {
        val first = SecureRandom.nextBytes(0x20)
        val second = SecureRandom().nextBytes(0x20)

        assertEquals(0x20, first.size)
        assertEquals(0x20, second.size)
        assertFalse(first.contentEquals(second))
        assertContentEquals(ByteArray(0x0), SecureRandom.nextBytes(0x0))
        assertFailsWith<IllegalArgumentException> { SecureRandom.nextBytes(-0x1) }
    }

    @Test
    fun fillsOnlyRequestedRange() {
        val array = ByteArray(0x8)
        SecureRandom.nextBytes(array, 0x2, 0x6)

        assertContentEquals(byteArrayOf(0x0, 0x0), array.copyOfRange(0x0, 0x2))
        assertContentEquals(byteArrayOf(0x0, 0x0), array.copyOfRange(0x6, 0x8))
        assertFailsWith<IllegalArgumentException> { SecureRandom.nextBytes(array, -0x1, 0x6) }
        assertFailsWith<IllegalArgumentException> { SecureRandom.nextBytes(array, 0x5, 0x2) }
    }

    @Test
    fun inheritsRandomApi() {
        val instance = SecureRandom()
        repeat(0x10) {
            assertTrue(instance.nextInt(0xA) in 0x0 until 0xA)
            assertTrue(SecureRandom.nextInt(0x20) in 0x0 until 0x20)
        }
        assertEquals(0x10, instance.generateSeed(0x10).size)
        assertEquals(0x10, SecureRandom.generateSeed(0x10).size)
        assertEquals(0x10, SecureRandom.secureRandom.nextBytes(0x10).size)
    }
}
