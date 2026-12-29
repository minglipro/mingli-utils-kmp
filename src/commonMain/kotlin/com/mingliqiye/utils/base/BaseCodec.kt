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
 * CurrentFile BaseCodec.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

import com.mingliqiye.utils.exception.CodecException

/**
 * BaseCodec 接口定义了一组用于编码和解码数据的基本方法。
 * 提供了对字节数组、字符串的编码与解码功能，并支持安全操作
 * （在发生异常时返回默认值或布尔状态）。
 *
 * 依赖 `java.io.File` / `java.nio.file.Path` 的便捷重载在 JVM 侧以同包扩展函数提供，
 * 见 `com.mingliqiye.utils.base.BaseCodecJvm.kt`，Kotlin 源码调用方式保持不变。
 */
interface BaseCodec {
    /**
     * 对字节数组进行编码，并捕获可能发生的异常。
     *
     * @param bytes 需要编码的字节数组
     * @return 编码后的字符串结果
     * @throws CodecException 如果编码过程中发生异常
     */
    fun catchEncode(bytes: ByteArray) = try {
        encode(bytes)
    } catch (e: Exception) {
        throw CodecException(throwable = e)
    }

    /**
     * 对字符串进行解码，并捕获可能发生的异常。
     *
     * @param string 需要解码的字符串
     * @return 解码后的字节数组结果
     * @throws CodecException 如果解码过程中发生异常
     */
    fun catchDecode(string: String) = try {
        decode(string)
    } catch (e: Exception) {
        throw CodecException(throwable = e)
    }

    /**
     * 将字节数组编码为字符串。
     *
     * @param bytes 需要编码的字节数组
     * @return 编码后的字符串结果
     */
    fun encode(bytes: ByteArray): String

    /**
     * 将字符串解码为字节数组。
     *
     * @param string 需要解码的字符串
     * @return 解码后的字节数组结果
     */
    fun decode(string: String): ByteArray

    /**
     * 对字符串进行编码。
     *
     * @param string 需要编码的字符串
     * @return 编码后的字符串结果
     */
    fun encode(string: String) = catchEncode(string.encodeToByteArray())

    /**
     * 将字符串解码为 UTF-8 格式的字符串。
     *
     * @param string 需要解码的字符串
     * @return 解码后的 UTF-8 字符串结果
     */
    fun decodetoString(string: String) = catchDecode(string).decodeToString()
}
