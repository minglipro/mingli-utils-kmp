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
 * CurrentFile Base10Codec.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

/**
 * Base10 编解码器实现类。
 *
 * 提供字节数组与十进制字符串之间的相互转换功能。纯 Kotlin 实现，不依赖
 * `java.math.BigInteger`，语义与原 JVM 实现严格一致：
 *
 * - 编码结果仍是该字节数组对应无符号大整数的十进制表示；
 * - 为了保留前导零字节，每个前导零字节会在十进制字符串前对应补一个字符 `'0'`（不改变数值）；
 * - 全零数组的每个字节输出一个 `'0'`，以保留字节长度；
 * - 空数组编码为空字符串；没有前导零字节时，输出与传统无符号大整数十进制表示完全一致；
 * - 解码时每个前导 `'0'` 对应一个前导零字节；空字符串解码为空数组；非法字符抛
 *   [IllegalArgumentException]。
 */
internal class Base10Codec : BaseCodec {
    /**
     * 将字节数组编码为Base10字符串（十进制）
     *
     * @param bytes 需要编码的字节数组
     * @return 编码后的Base10字符串（十进制数字）
     */
    override fun encode(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""

        var leadingZeros = 0
        while (leadingZeros < bytes.size && bytes[leadingZeros] == 0.toByte()) {
            leadingZeros++
        }

        // 全零数组：每个零字节对应一个 '0'，保证解码后长度不变。
        if (leadingZeros == bytes.size) {
            return "0".repeat(bytes.size)
        }

        // 对去掉前导零后的字节做十进制“除 10 取余”，逐位得到十进制数字（低位在前）。
        val number = bytes.copyOfRange(leadingZeros, bytes.size)
        val digits = StringBuilder()
        while (true) {
            var allZero = true
            var remainder = 0
            for (i in number.indices) {
                val current = (remainder shl 8) + (number[i].toInt() and 0xFF)
                val quotient = current / 10
                number[i] = quotient.toByte()
                remainder = current % 10
                if (quotient != 0) {
                    allZero = false
                }
            }
            digits.append(('0'.code + remainder).toChar())
            if (allZero) {
                break
            }
        }

        return "0".repeat(leadingZeros) + digits.reverse().toString()
    }

    /**
     * 将Base10字符串解码为字节数组
     *
     * @param string 需要解码的Base10字符串（十进制数字）
     * @return 解码后的字节数组
     * @throws IllegalArgumentException 字符串包含数字 0-9 之外的字符
     */
    override fun decode(string: String): ByteArray {
        if (string.isEmpty()) return ByteArray(0)

        // 验证输入是否为有效的十进制数字（只接受 ASCII 数字 0-9）。
        for (char in string) {
            if (char !in '0'..'9') {
                throw IllegalArgumentException("Base10字符串只能包含数字0-9")
            }
        }

        // 前导 '0' 的数量对应前导零字节的数量，不能在大整数转换中被丢弃。
        var leadingZeros = 0
        while (leadingZeros < string.length && string[leadingZeros] == '0') {
            leadingZeros++
        }
        if (leadingZeros == string.length) {
            return ByteArray(leadingZeros)
        }

        // 大端字节序列，逐位“乘 10 加当前数字”。
        val digits = ArrayList<Int>(string.length - leadingZeros)
        for (index in leadingZeros until string.length) {
            var carry = string[index] - '0'
            for (i in digits.indices.reversed()) {
                val current = digits[i] * 10 + carry
                digits[i] = current and 0xFF
                carry = current ushr 8
            }
            while (carry > 0) {
                digits.add(0, carry and 0xFF)
                carry = carry ushr 8
            }
        }

        val result = ByteArray(leadingZeros + digits.size)
        for (i in digits.indices) {
            result[leadingZeros + i] = digits[i].toByte()
        }
        return result
    }
}
