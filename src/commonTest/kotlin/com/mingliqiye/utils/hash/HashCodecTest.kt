package com.mingliqiye.utils.hash

import com.mingliqiye.utils.bytes.Charsets
import com.mingliqiye.utils.hash.code.MessageDigestCodec
import com.mingliqiye.utils.hash.internal.createKotlinDigest
import com.mingliqiye.utils.hash.internal.encodeHex
import kotlinx.io.Buffer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HashCodecTest {

    private data class Vector(val empty: String, val abc: String, val long: String)

    private val vectors = mapOf(
        "MD2" to Vector(
            "8350e5a3e24c153df2275c9f80692773",
            "da853b0d3f88d99b30283a69e6ded6bb",
            "dd21a412ef3f285fd1f2e70a6c10a702",
        ),
        "MD5" to Vector(
            "d41d8cd98f00b204e9800998ecf8427e",
            "900150983cd24fb0d6963f7d28e17f72",
            "cabe45dcc9ae5b66ba86600cca6b8ba8",
        ),
        "SHA1" to Vector(
            "da39a3ee5e6b4b0d3255bfef95601890afd80709",
            "a9993e364706816aba3e25717850c26c9cd0d89d",
            "291e9a6c66994949b57ba5e650361e98fc36b1ba",
        ),
        "SHA224" to Vector(
            "d14a028c2a3a2bc9476102bb288234c415a2b01f828ea62ac5b3e42f",
            "23097d223405d8228642a477bda255b32aadbce4bda0b3f7e36c9da7",
            "4e8f0ce90b64661a2b5e84be6d93a7d9b76871062f1814433d04a03d",
        ),
        "SHA256" to Vector(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            "41edece42d63e8d9bf515a9ba6932e1c20cbc9f5a5d134645adb5db1b9737ea3",
        ),
        "SHA384" to Vector(
            "38b060a751ac96384cd9327eb1b1e36a21fdb71114be07434c0cc7bf63f6e1da274edebfe76f65fbd51ad2f14898b95b",
            "cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7",
            "f54480689c6b0b11d0303285d9a81b21a93bca6ba5a1b4472765dca4da45ee328082d469c650cd3b61b16d3266ab8ced",
        ),
        "SHA512" to Vector(
            "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" +
                "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e",
            "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a" +
                "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f",
            "67ba5535a46e3f86dbfbed8cbbaf0125c76ed549ff8b0b9e03e0c88cf90fa634" +
                "fa7b12b47d77b694de488ace8d9a65967dc96df599727d3292a8d9d447709c97",
        ),
        "SHA3224" to Vector(
            "6b4e03423667dbb73b6e15454f0eb1abd4597f9a1b078e3f5b5a6bc7",
            "e642824c3f8cf24ad09234ee7d3c766fc9a3a5168d0c94ad73b46fdf",
            "2461344b84416db8fe01c2a4966fea019590c231dd5724c1bfc26745",
        ),
        "SHA3256" to Vector(
            "a7ffc6f8bf1ed76651c14756a061d662f580ff4de43b49fa82d80a4b80f8434a",
            "3a985da74fe225b2045c172d6bd390bd855f086e3e9d525b46bfe24511431532",
            "8f3934e6f7a15698fe0f396b95d8c4440929a8fa6eae140171c068b4549fbf81",
        ),
        "SHA3384" to Vector(
            "0c63a75b845e4f7d01107d852e4c2485c51a50aaaa94fc61995e71bbee983a2ac3713831264adb47fb6bd1e058d5f004",
            "ec01498288516fc926459f58e2c6ad8df9b473cb0fc08c2596da7cf0e49be4b298d88cea927ac7f539f1edf228376d25",
            "ccf4495ff20b4b33a1cc1917f9f0fe0fcb5e3d08e542cf4d4a90dd950b748e7e1cc07d2f3b36d62dd240724417cdd81b",
        ),
        "SHA3512" to Vector(
            "a69f73cca23a9ac5c8b567dc185a756e97c982164fe25859e0d1dcc1475c80a6" +
                "15b2123af1f5f94c11e3e9402c3ac558f500199d95b6d3e301758586281dcd26",
            "b751850b1a57168a5693cd924b6b096e08f621827444f70d884f5d0240d2712e" +
                "10e116e9192af3c91a7ec57647e3934057340b4cf408d5a56592f8274eec53f0",
            "ac7e95cc95aa7f24aaa95e040ca0c79b39cd9cc84a10abb84ddd8dd5e4b45cf9" +
                "6543aaa70d0ef99fbf8d2769639981ee1fd0b0276f4756b9d504d0b7de19b700",
        ),
        "SHA512224" to Vector(
            "6ed0dd02806fa89e25de060c19d3ac86cabb87d6a0ddd05c333b84f4",
            "4634270f707b6a54daae7530460842e20e37ed265ceee9a43e8924aa",
            "ffdfa284ae9e562222e2a37cd683823f7e669f3636477701f4ce9abe",
        ),
        "SHA512256" to Vector(
            "c672b8d1ef56ed28ab87c3622c5114069bdd3ad7b8f9737498d0c01ecef0967a",
            "53048e2681941ef99b2e29b76b4c7dabe4c2d0c634fc6d46e0e2f13107e7af23",
            "40eb4a70d4d69815407a9e272f0101cd67e3d11262a4a0bfc087712749c7fb53",
        ),
    )

    @Test
    fun allAlgorithmsMatchKnownVectors() {
        assertEquals(HashType.entries.map { it.name }.toSet(), vectors.keys)
        val longMessage = "a".repeat(0x3E8)
        for (type in HashType.entries) {
            val vector = vectors.getValue(type.name)
            assertEquals(vector.empty, type.hashHex(""), "${type.name} empty")
            assertEquals(vector.abc, type.hashHex("abc"), "${type.name} abc")
            assertEquals(vector.long, type.hashHex(longMessage), "${type.name} long")
        }
    }

    @Test
    fun pureKotlinDigestsMatchKnownVectors() {
        val longMessage = "a".repeat(0x3E8)
        for (type in HashType.entries) {
            val vector = vectors.getValue(type.name)
            assertEquals(vector.empty, kotlinDigestHex(type.name, ""), "${type.name} pure empty")
            assertEquals(vector.abc, kotlinDigestHex(type.name, "abc"), "${type.name} pure abc")
            assertEquals(vector.long, kotlinDigestHex(type.name, longMessage), "${type.name} pure long")
        }
    }

    @Test
    fun sourceStreamingMatchesByteArrayHash() {
        val message = ByteArray(0x121) { index -> index.toByte() }
        for (type in HashType.entries) {
            val buffer = Buffer()
            var offset = 0x0
            var chunk = 0x1
            while (offset < message.size) {
                val end = minOf(offset + chunk, message.size)
                buffer.write(message, offset, end)
                offset = end
                chunk = (chunk * 0x3 + 0x1) and 0x1F
            }
            assertContentEquals(type.hash(message), type.hash(buffer), type.name)
        }
    }

    @Test
    fun hexAndVerificationUseConstantTimeComparison() {
        for (type in HashType.entries) {
            val vector = vectors.getValue(type.name)
            assertTrue(type.hashHex("abc").all { it in '0'..'9' || it in 'a'..'f' })
            assertTrue(type.verifyHash("abc", vector.abc), type.name)
            assertTrue(type.verifyHash("abc", vector.abc.uppercase()), type.name)
            assertTrue(type.verifyHash("abc", type.hash("abc")), type.name)
            assertFalse(type.verifyHash("abc", vector.abc.dropLast(0x2)), type.name)
            assertFalse(type.verifyHash("abc", ByteArray(0x0)), type.name)
        }
        assertFailsWith<IllegalArgumentException> { HashType.MD5.verifyHash("abc", "zz") }
        assertFailsWith<IllegalArgumentException> { HashType.MD5.verifyHash("abc", "abc") }
        val ascii = HashType.MD5.hash("abc", Charsets.US_ASCII)
        assertEquals(0x10, ascii.size)
    }

    @Test
    fun unknownAlgorithmFailsWithoutWeakFallback() {
        val codec = object : MessageDigestCodec("UNKNOWN") {}
        assertFailsWith<IllegalArgumentException> { codec.hash(ByteArray(0x0)) }
        assertFailsWith<IllegalArgumentException> { createKotlinDigest("UNKNOWN") }
    }

    private fun kotlinDigestHex(algorithm: String, text: String): String {
        val bytes = text.encodeToByteArray()
        val digest = createKotlinDigest(algorithm)
        digest.update(bytes, 0x0, bytes.size)
        return encodeHex(digest.finish())
    }
}
