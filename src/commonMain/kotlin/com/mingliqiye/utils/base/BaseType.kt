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
 * CurrentFile BaseType.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

/**
 * Base 编码类型枚举。
 *
 * 每个枚举项持有一个编解码器的工厂函数，枚举本身实现了 [BaseCodec]，
 * 可直接作为编解码器使用，编码与解码操作委托给对应的编解码器实例。
 *
 * @param baseCodec 编解码器的工厂函数，每次访问 [codec] 时调用以创建实例
 */
enum class BaseType(private val baseCodec: () -> BaseCodec) : BaseCodec {
    /** 二进制（Base2）编解码。 */
    BASE2(::Base2Codec),

    /** 十进制（Base10）编解码。 */
    BASE10(::Base10Codec),

    /** 十六进制（Base16）编解码。 */
    BASE16(::Base16Codec),

    /** 标准 Base64 编解码。 */
    BASE64(::Base64Codec),

    /** URL 安全的 Base64 编解码。 */
    BASE64_URL(::Base64UrlCodec),

    /** 无填充（不带末尾 '='）的 URL 安全 Base64 编解码。 */
    BASE64_NO_PADDING(::Base64NoPaddingCodec),

    /** Base91 编解码。 */
    BASE91(::Base91Codec),

    /** Base256 编解码。 */
    BASE256(::Base256Codec),
    ;

    /**
     * 获取当前类型对应的编解码器实例（每次访问都会通过工厂函数新建）。
     */
    val codec by lazy { baseCodec() }

    /**
     * 使用当前枚举项对应的编解码器对字节数组进行编码。
     *
     * @param bytes 需要编码的字节数组
     * @return 编码后的字符串
     */
    override fun encode(bytes: ByteArray) = codec.encode(bytes)

    /**
     * 使用当前枚举项对应的编解码器将字符串解码为字节数组。
     *
     * @param string 需要解码的字符串
     * @return 解码后的字节数组
     */
    override fun decode(string: String) = codec.decode(string)
}
