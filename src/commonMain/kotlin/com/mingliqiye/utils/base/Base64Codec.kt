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
 * ModuleName mingli-utils.commonMain
 * CurrentFile Base64Codec.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

import com.mingliqiye.utils.platform.platformBase64Decode
import com.mingliqiye.utils.platform.platformBase64Encode

/**
 * Base64 编解码公共实现，支持标准 / URL 安全字母表与是否填充。
 *
 * JVM 优先调用平台 `java.util.Base64`；native 因 Foundation/CryptoAPI 与 JDK 的严格解码规则
 * 不一致，回退到这里的纯 Kotlin 实现，以保证所有平台成功/失败行为一致。
 *
 * 解码行为与原 JVM `java.util.Base64` 基础解码器保持一致：
 * - 只接受对应字母表中的字符与末尾的 `=`，拒绝空白、换行及其他字符；
 * - 允许省略末尾填充（此时有效数据长度不能为 `4k + 1`）；
 * - 带填充时总长度必须是 4 的倍数，`=` 只能出现在末尾且数量必须与数据长度匹配；
 * - 末尾不足 8 位的填充位不参与解码（与 `java.util.Base64` 相同，不校验其是否为 0）。
 *
 * @param urlSafe 是否使用 URL 安全字母表（`-`、`_` 代替 `+`、`/`）
 * @param padded 编码时是否输出末尾的 `=` 填充
 */
internal open class PureBase64Codec(private val urlSafe: Boolean, private val padded: Boolean) : BaseCodec {
    private val alphabet: CharArray =
        (if (urlSafe) URL_SAFE_ALPHABET else STANDARD_ALPHABET).toCharArray()

    /** ASCII 字符到 6 位数值的查表，非法字符为 -1。 */
    private val decodeTable: IntArray =
        IntArray(128) { -1 }.also { table ->
            for (i in alphabet.indices) {
                table[alphabet[i].code] = i
            }
        }

    /**
     * 将字节数组编码为Base64字符串
     *
     * @param bytes 待编码的字节数组
     * @return 编码后的Base64字符串
     */
    override fun encode(bytes: ByteArray): String {
        platformBase64Encode(bytes, urlSafe, padded)?.let { return it }
        if (bytes.isEmpty()) return ""
        val result = StringBuilder((bytes.size + 2) / 3 * 4)
        var index = 0
        while (index < bytes.size) {
            val b0 = bytes[index++].toInt() and 0xFF
            val hasB1 = index < bytes.size
            val b1 = if (hasB1) bytes[index++].toInt() and 0xFF else 0
            val hasB2 = index < bytes.size
            val b2 = if (hasB2) bytes[index++].toInt() and 0xFF else 0

            val n = (b0 shl 16) or (b1 shl 8) or b2
            result.append(alphabet[(n ushr 18) and 0x3F])
            result.append(alphabet[(n ushr 12) and 0x3F])
            if (hasB1) {
                result.append(alphabet[(n ushr 6) and 0x3F])
            } else if (padded) {
                result.append('=')
            }
            if (hasB2) {
                result.append(alphabet[n and 0x3F])
            } else if (padded) {
                result.append('=')
            }
        }
        return result.toString()
    }

    /**
     * 将Base64字符串解码为字节数组
     *
     * @param string 待解码的Base64字符串
     * @return 解码后的字节数组
     * @throws IllegalArgumentException 字符、长度或填充不合法
     */
    override fun decode(string: String): ByteArray {
        platformBase64Decode(string, urlSafe)?.let { return it }
        if (string.isEmpty()) return ByteArray(0)

        // 统计末尾的填充符数量。
        var dataEnd = string.length
        var padding = 0
        while (dataEnd > 0 && string[dataEnd - 1] == '=') {
            dataEnd--
            padding++
        }
        if (padding > 2) {
            throw IllegalArgumentException("非法的 Base64 填充：'=' 数量为 $padding")
        }
        if (padding > 0 && string.length % 4 != 0) {
            throw IllegalArgumentException("非法的 Base64 长度：带填充的输入长度必须是 4 的倍数")
        }
        // 第一个 '=' 之后不允许再出现有效字符。
        for (i in 0 until dataEnd) {
            if (string[i] == '=') {
                throw IllegalArgumentException("非法的 Base64 填充位置：'=' 只能出现在末尾")
            }
        }

        val remainder = dataEnd % 4
        if (remainder == 1) {
            throw IllegalArgumentException("非法的 Base64 长度：有效数据长度不能为 4k+1")
        }
        if (padding > 0) {
            val requiredPadding =
                when (remainder) {
                    2 -> 2
                    3 -> 1
                    else -> 0
                }
            if (padding != requiredPadding) {
                throw IllegalArgumentException("非法的 Base64 填充：'=' 数量与数据长度不匹配")
            }
        }

        val outputSize =
            dataEnd / 4 * 3 +
                when (remainder) {
                    2 -> 1
                    3 -> 2
                    else -> 0
                }
        val result = ByteArray(outputSize)
        var accumulator = 0
        var bits = 0
        var outputIndex = 0
        for (i in 0 until dataEnd) {
            val char = string[i]
            val code = char.code
            val value = if (code < decodeTable.size) decodeTable[code] else -1
            if (value < 0) {
                throw IllegalArgumentException("非法的 Base64 字符: '$char'")
            }
            accumulator = (accumulator shl 6) or value
            bits += 6
            if (bits >= 8) {
                bits -= 8
                result[outputIndex++] = ((accumulator ushr bits) and 0xFF).toByte()
            }
        }
        return result
    }

    private companion object {
        const val STANDARD_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        const val URL_SAFE_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
    }
}

/**
 * 标准 Base64 编解码器（使用 `+`、`/` 字母表，编码结果带 `=` 填充）。
 */
internal class Base64Codec : PureBase64Codec(urlSafe = false, padded = true)
