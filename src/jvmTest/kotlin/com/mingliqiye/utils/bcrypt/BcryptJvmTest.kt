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
 * ModuleName mingli-utils.jvmTest
 * CurrentFile BcryptJvmTest.kt
 * LastUpdate 2026-12-29 17:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.bcrypt

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Bcrypt 权威测试向量验证（JVM 平台）。
 *
 * 向量来源：
 * - crypt_blowfish 官方 wrapper.c "make check" 套件（U*U 系列、8-bit 密码系列）；
 * - jBCrypt TestBCrypt.java（Damien Miller）；
 * - Spring Security BCryptTests.java。
 */
class BcryptJvmTest {

    private fun saltOf(hash: String): String = hash.dropLast(0x1F)

    @Test
    fun cryptBlowfishOfficialStringVectors() {
        val vectors = listOf(
            "U*U" to "\$2a\$05\$CCCCCCCCCCCCCCCCCCCCC.E5YPO9kmyuRGyh0XouQYb4YMJKvyOeW",
            "U*U*" to "\$2a\$05\$CCCCCCCCCCCCCCCCCCCCC.VGOzA784oUp/Z0DY336zx7pLYAy0lwK",
            "U*U*U" to "\$2a\$05\$XXXXXXXXXXXXXXXXXXXXXOAcXxm9kjPGEMsLznoKqmqw7tc8WCx4a",
            "" to "\$2a\$05\$CCCCCCCCCCCCCCCCCCCCC.7uG0VCzI2bS7j6ymqJi9CdcdxiRTWNy",
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789" +
                "chars after 72 are ignored" to
                "\$2a\$05\$abcdefghijklmnopqrstuu5s2v8.iXieOjg/.AySBTTZIIVFJeBui",
        )
        for ((password, expected) in vectors) {
            assertEquals(expected, Bcrypt.hash(password, saltOf(expected)), "密码: $password")
            assertTrue(Bcrypt.verify(password, expected), "密码: $password")
        }
    }

    @Test
    fun cryptBlowfishOfficialByteVectors() {
        val vectors = listOf(
            byteArrayOf(0xA3.toByte()) to
                "\$2x\$05\$/OK.fbVrR/bpIqNJ5ianF.CE5elHaaO4EbggVDjb8P19RukzXSM3e",
            byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xA3.toByte()) to
                "\$2x\$05\$/OK.fbVrR/bpIqNJ5ianF.CE5elHaaO4EbggVDjb8P19RukzXSM3e",
            byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xA3.toByte()) to
                "\$2y\$05\$/OK.fbVrR/bpIqNJ5ianF.CE5elHaaO4EbggVDjb8P19RukzXSM3e",
            byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xA3.toByte()) to
                "\$2a\$05\$/OK.fbVrR/bpIqNJ5ianF.nqd1wy.pTMdcvrRWxyiGL2eMz.2a85.",
            byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xA3.toByte()) to
                "\$2b\$05\$/OK.fbVrR/bpIqNJ5ianF.CE5elHaaO4EbggVDjb8P19RukzXSM3e",
            byteArrayOf(0xA3.toByte()) to
                "\$2y\$05\$/OK.fbVrR/bpIqNJ5ianF.Sa7shbm4.OzKpvFnX1pQLmQW96oUlCq",
            byteArrayOf(0xA3.toByte(), 0x61, 0x62) to
                "\$2a\$05\$/OK.fbVrR/bpIqNJ5ianF.6IflQkJytoRVc1yuaNtHfiuq.FRlSIS",
            ByteArray(0x48) { 0xAA.toByte() } to
                "\$2a\$05\$/OK.fbVrR/bpIqNJ5ianF.swQOIzjOiJ9GHEPuhEkvqrUyvWhEMx6",
        )
        for ((password, expected) in vectors) {
            assertEquals(expected, Bcrypt.hash(password, saltOf(expected)))
            assertTrue(Bcrypt.verify(password, expected))
        }
    }

    @Test
    fun jBcryptVectors() {
        val vectors = listOf(
            "" to "\$2a\$06\$DCq7YPn5Rq63x1Lad4cll.TV4S6ytwfsfvkgY8jIucDrjc8deX1s.",
            "a" to "\$2a\$06\$m0CrhHm10qJ3lXRY.5zDGO3rS2KdeeWLuGmsfGlMfOxih58VYVfxe",
            "abc" to "\$2a\$06\$If6bvum7DFjUnE9p2uDeDu0YHzrHM6tf.iqN8.yx.jNN1ILEf7h0i",
            "abcdefghijklmnopqrstuvwxyz" to
                "\$2a\$06\$.rCVZVOThsIa97pEDOxvGuRRgzG64bvtJ0938xuqzv18d3ZpQhstC",
            "~!@#\$%^&*()      ~!@#\$%^&*()PNBFRD" to
                "\$2a\$06\$fPIsBO8qRqkjj273rfaOI.HtSV9jLDpTbZn782DC6/t7qT67P6FfO",
        )
        for ((password, expected) in vectors) {
            assertEquals(expected, Bcrypt.hash(password, saltOf(expected)))
            assertTrue(Bcrypt.verify(password, expected))
        }
    }

    @Test
    fun springSecurityVectors() {
        val vectors = listOf(
            "" to "\$2b\$06\$8eVN9RiU8Yki430X.wBvN.LWaqh2962emLVSVXVZIXJvDYLsV0oFu",
            "" to "\$2y\$06\$mFDtkz6UN7B3GZ2qi2hhaO3OFWzNEdcY84ELw6iHCPruuQfSAXBLK",
            "a" to "\$2b\$06\$ehKGYiS4wt2HAr7KQXS5z.OaRjB4jHO7rBHJKlGXbqEH3QVJfO7iO",
            "abc" to "\$2y\$06\$ACfku9dT6.H8VjdKb8nhluaoBmhJyK7GfoNScEfOfrJffUxoUeCjK",
        )
        for ((password, expected) in vectors) {
            assertEquals(expected, Bcrypt.hash(password, saltOf(expected)))
            assertTrue(Bcrypt.verify(password, expected))
        }
    }

    @Test
    fun version2AliasVector() {
        // jBCrypt 系 "$2$" 语义基准：正确装载 + 不追加终止字节 + Orphean IV。
        val expected = "\$2\$05\$......................bvpG2UfzdyW/S0ny/4YyEZrmczoJfVm"
        assertEquals(expected, Bcrypt.hash("password", saltOf(expected)))
        assertTrue(Bcrypt.verify("password", expected))
    }

    @Test
    fun crossReferenceVectors() {
        // 与 bcrypt.js 语义的 Python 参考实现交叉验证（含 UTF-8 密码与 72 字节截断）。
        val vectors = listOf(
            "密码-пароль-🔐" to
                "\$2b\$04\$CCCCCCCCCCCCCCCCCCCCCCuC1.Ng92jnRq8MlZS4PbeWy7GFOUimW",
            "" to "\$2a\$04\$CCCCCCCCCCCCCCCCCCCCCCCg0ly9t/KVBCBYYDfOmZKwry9JuXClC",
            "password" to "\$2y\$04\$CCCCCCCCCCCCCCCCCCCCCCFXJHjF.8tyWAsIeGLxC7hC/nyX4QxgC",
            "a".repeat(0x48) to "\$2b\$04\$CCCCCCCCCCCCCCCCCCCCCCmDyzbhj.9K0apb9O/AGMWwoLXiYAu6u",
            "a".repeat(0x48) + "a" to "\$2b\$04\$CCCCCCCCCCCCCCCCCCCCCCmDyzbhj.9K0apb9O/AGMWwoLXiYAu6u",
            "密码-пароль-🔐" to
                "\$2b\$04\$./0123456789ABCDEFGHIJjtdHPQTPEV2PM3bVRq87iNWb5Zt9g5u",
        )
        for ((password, expected) in vectors) {
            assertEquals(expected, Bcrypt.hash(password, saltOf(expected)))
            assertTrue(Bcrypt.verify(password, expected))
        }
    }
}
