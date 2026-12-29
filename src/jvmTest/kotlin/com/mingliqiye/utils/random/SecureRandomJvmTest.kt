package com.mingliqiye.utils.random.jvm

import com.mingliqiye.utils.random.SecureRandom
import com.mingliqiye.utils.random.javaRandom
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class SecureRandomJvmTest {

    @Test
    fun exposesJavaAndKotlinReferences() {
        val companionRandom = SecureRandom.javaRandom
        val instanceRandom = SecureRandom().javaRandom

        assertSame(companionRandom, instanceRandom)
        assertEquals(0x10, ByteArray(0x10).also(companionRandom::nextBytes).size)
        assertEquals(0x10, SecureRandom.secureRandom.nextBytes(0x10).size)
    }
}
