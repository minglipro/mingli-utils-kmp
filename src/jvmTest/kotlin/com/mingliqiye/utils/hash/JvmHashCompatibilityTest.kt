package com.mingliqiye.utils.hash.jvm

import com.mingliqiye.utils.hash.HashType
import com.mingliqiye.utils.hash.code.hashHex
import com.mingliqiye.utils.hash.code.verifyHash
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JvmHashCompatibilityTest {

    private val abcSha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

    @Test
    fun javaIoApiUsesJvmOverloads() {
        val input = ByteArrayInputStream("abc".encodeToByteArray())
        assertEquals(abcSha256, HashType.SHA256.hashHex(input))

        val file = Files.createTempFile("mingli-hash-", ".txt").toFile()
        try {
            file.writeText("abc")
            val path = file.toPath()
            assertEquals(abcSha256, HashType.SHA256.hashHex(file))
            assertEquals(abcSha256, HashType.SHA256.hashHex(path))
            assertEquals(abcSha256, HashType.SHA256.hashHex(kotlinx.io.files.Path(file.absolutePath)))
            val expected = HashType.SHA256.hash("abc")
            assertTrue(HashType.SHA256.verifyHash(file, expected))
            assertTrue(HashType.SHA256.verifyHash(path, expected))
            assertTrue(
                HashType.SHA256.verifyHash(
                    ByteArrayInputStream("abc".encodeToByteArray()),
                    expected,
                ),
            )
            assertFalse(
                HashType.SHA256.verifyHash(
                    ByteArrayInputStream("abd".encodeToByteArray()),
                    expected,
                ),
            )
        } finally {
            file.delete()
        }
    }

    @Test
    fun javaCharsetApiUsesJvmOverloads() {
        assertEquals(abcSha256, HashType.SHA256.hashHex("abc", StandardCharsets.US_ASCII))
        assertEquals(abcSha256, HashType.SHA256.hashHex("abc", StandardCharsets.UTF_8))
        assertTrue(HashType.SHA256.verifyHash("abc", abcSha256, StandardCharsets.UTF_8))
        assertTrue(HashType.SHA256.verifyHash("abc", abcSha256.uppercase(), StandardCharsets.UTF_8))
        assertEquals(
            abcSha256,
            HashType.SHA256.hashHex(ByteArrayInputStream("abc".encodeToByteArray())),
        )
    }
}
