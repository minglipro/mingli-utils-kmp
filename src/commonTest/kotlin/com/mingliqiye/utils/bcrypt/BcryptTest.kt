/*
 * Copyright 2026 mingliqiye
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ProjectName mingli-utils
 * ModuleName mingli-utils.commonTest
 * CurrentFile BcryptTest.kt
 * LastUpdate 2026-12-29 17:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.bcrypt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BcryptTest {

    private val salt = "CCCCCCCCCCCCCCCCCCCCCC"

    @Test
    fun hashAndVerifyRoundTripForAllVersions() {
        val password = "my-secret-password"
        for (version in BcryptVersion.entries) {
            val hash = Bcrypt.hash(password, salt, 0x04, version)
            assertEquals(0x3C - (0x4 - version.prefix.length), hash.length, "变体 $version 哈希长度不正确")
            assertTrue(hash.startsWith(version.prefix), "变体 $version 前缀不正确: $hash")
            assertTrue(Bcrypt.verify(password, hash), "变体 $version 校验失败")
            assertFalse(Bcrypt.verify("wrong-password", hash), "变体 $version 错误密码未拒绝")
        }
    }

    @Test
    fun hashWithGensaltReusesVersionAndCost() {
        val gensalt = Bcrypt.genSalt(0x06, BcryptVersion.V2Y)
        val hash = Bcrypt.hash("password", gensalt)
        assertTrue(hash.startsWith("\$2y\$06\$"))
        assertTrue(Bcrypt.verify("password", hash))
    }

    @Test
    fun genSaltFormat() {
        val gensalt = Bcrypt.genSalt(0x0A, BcryptVersion.V2B)
        assertEquals(0x1D, gensalt.length)
        assertTrue(gensalt.startsWith("\$2b\$10\$"))
    }

    @Test
    fun randomSaltIsUsedWhenSaltIsNull() {
        val first = Bcrypt.hash("password", null, 0x04)
        val second = Bcrypt.hash("password", null, 0x04)
        assertNotEquals(first, second, "两次随机盐哈希不应相同")
        assertTrue(Bcrypt.verify("password", first))
        assertTrue(Bcrypt.verify("password", second))
    }

    @Test
    fun passwordTruncatedTo72Bytes() {
        val prefix = "a".repeat(0x48)
        val long = prefix + "ignored-suffix"
        val hashPrefix = Bcrypt.hash(prefix, salt, 0x04)
        val hashLong = Bcrypt.hash(long, salt, 0x04)
        assertEquals(hashPrefix, hashLong, "72 字节之后的密码内容应被忽略")
    }

    @Test
    fun embeddedNulTerminatesPassword() {
        val withNul = "abc\u0000def"
        assertEquals(Bcrypt.hash("abc", salt, 0x04), Bcrypt.hash(withNul, salt, 0x04))
    }

    @Test
    fun emptyPasswordSupported() {
        val hash = Bcrypt.hash("", salt, 0x04)
        assertTrue(Bcrypt.verify("", hash))
        assertFalse(Bcrypt.verify("a", hash))
    }

    @Test
    fun unicodePasswordSupported() {
        val password = "密码-пароль-🔐"
        val hash = Bcrypt.hash(password, salt, 0x04)
        assertTrue(Bcrypt.verify(password, hash))
        assertFalse(Bcrypt.verify("密码", hash))
    }

    @Test
    fun verifyRejectsMalformedHashes() {
        val checksum = "X".repeat(0x1F)
        val malformed = listOf(
            "",
            "abc",
            $$"$2a$05$CCCCCCCCCCCCCCCCCCCCCC",
            $$"$3a$05$CCCCCCCCCCCCCCCCCCCCCC$$checksum",
            $$"$2a$03$CCCCCCCCCCCCCCCCCCCCCC$$checksum",
            $$"$2a$32$CCCCCCCCCCCCCCCCCCCCCC$$checksum",
            $$"$2c$05$CCCCCCCCCCCCCCCCCCCCCC$$checksum",
            "$2a$05$!CCCCCCCCCCCCCCCCCCCCC$checksum",
        )
        for (hash in malformed) {
            assertFalse(Bcrypt.verify("U*U", hash), "应拒绝非法哈希: $hash")
        }
    }

    @Test
    fun hashRejectsIllegalCost() {
        assertFailsWith<IllegalArgumentException> { Bcrypt.hash("password", salt, 0x03) }
        assertFailsWith<IllegalArgumentException> { Bcrypt.hash("password", salt, 0x20) }
        assertFailsWith<IllegalArgumentException> { Bcrypt.genSalt(0x00) }
        assertFailsWith<IllegalArgumentException> { Bcrypt.genSalt(0x1F + 0x1) }
    }

    @Test
    fun hashRejectsIllegalSalt() {
        assertFailsWith<IllegalArgumentException> { Bcrypt.hash("password", "short", 0x04) }
        assertFailsWith<IllegalArgumentException> { Bcrypt.hash("password", "!!!!!!!!!!!!!!!!!!!!!!", 0x04) }
    }

    @Test
    fun versionOfAndCostOf() {
        val hash = Bcrypt.hash("password", salt, 0x07, BcryptVersion.V2A)
        assertEquals(BcryptVersion.V2A, Bcrypt.versionOf(hash))
        assertEquals(0x07, Bcrypt.costOf(hash))
        assertNull(Bcrypt.versionOf("garbage"))
        assertEquals(-0x1, Bcrypt.costOf("garbage"))
    }

    @Test
    fun needsRehash() {
        val hash = Bcrypt.hash("password", salt, 0x04)
        assertTrue(Bcrypt.needsRehash(hash, 0x0A))
        assertFalse(Bcrypt.needsRehash(hash, 0x04))
        assertTrue(Bcrypt.needsRehash("garbage", 0x0A))
    }

    @Test
    fun versionsTwoAndTwoXShareBuggySemantics() {
        // ASCII 密码下 $2$ 与 $2a$ 装载结果相同，但终止字节差异使哈希不同。
        val hashV2 = Bcrypt.hash("password", salt, 0x04, BcryptVersion.V2)
        assertTrue(Bcrypt.verify("password", hashV2))
        assertNotEquals(hashV2, Bcrypt.hash("password", salt, 0x04, BcryptVersion.V2A))
        // $2x$ 与 $2a$ 在 ASCII 密码下算法输出一致（前缀除外）。
        assertEquals(
            Bcrypt.hash("password", salt, 0x04, BcryptVersion.V2X).drop(0x4),
            Bcrypt.hash("password", salt, 0x04, BcryptVersion.V2A).drop(0x4),
        )
    }

    @Test
    fun versionsTwoBAndTwoYAreIdentical() {
        assertEquals(
            Bcrypt.hash("password", salt, 0x04, BcryptVersion.V2B).drop(0x4),
            Bcrypt.hash("password", salt, 0x04, BcryptVersion.V2Y).drop(0x4),
        )
    }
}
