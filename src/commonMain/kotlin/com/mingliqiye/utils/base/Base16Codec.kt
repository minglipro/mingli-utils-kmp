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
 * CurrentFile Base16Codec.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

/**
 * Base16编解码器实现类
 * 提供字节数组与十六进制字符串之间的相互转换功能
 */
internal class Base16Codec : BaseCodec {
    /**
     * 将字节数组编码为十六进制字符串
     * @param bytes 待编码的字节数组
     * @return 编码后的十六进制字符串，每个字节对应两位十六进制字符
     */
    override fun encode(bytes: ByteArray): String {
        // 将每个字节转换为两位十六进制字符串并拼接
        return bytes.joinToString("") {
            it
                .toInt()
                .and(0xff)
                .toString(16)
                .padStart(2, '0')
        }
    }

    /**
     * 将十六进制字符串解码为字节数组
     * @param string 待解码的十六进制字符串
     * @return 解码后的字节数组
     * @throws IllegalArgumentException 字符串长度为奇数或包含非十六进制字符
     */
    override fun decode(string: String): ByteArray {
        if (string.length % 2 != 0) {
            throw IllegalArgumentException("Base16字符串长度必须是2的倍数，当前长度: ${string.length}")
        }
        val result = ByteArray(string.length / 2)
        for (i in result.indices) {
            val high = hexValue(string[i * 2])
            val low = hexValue(string[i * 2 + 1])
            result[i] = ((high shl 4) or low).toByte()
        }
        return result
    }

    /**
     * 将单个十六进制字符转换为数值。
     */
    private fun hexValue(c: Char): Int = when (c) {
        in '0'..'9' -> c - '0'
        in 'a'..'f' -> c - 'a' + 10
        in 'A'..'F' -> c - 'A' + 10
        else -> throw IllegalArgumentException("非法十六进制字符: '$c'")
    }
}
