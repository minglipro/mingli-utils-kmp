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
 * CurrentFile MessageDigestCodec.kt
 * LastUpdate 2026-12-28 00:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.hash.code

import com.mingliqiye.utils.hash.internal.createDigest
import kotlinx.io.Source

/**
 * 跨平台哈希编解码器抽象基类。
 *
 * 以固定 8KB 缓冲区流式读取输入，内存占用恒定，适用于任意大小的文件与数据流。
 * 每次调用 [hash] 都会新建摘要实例（其本身非线程安全），
 * 因此本类实例无状态、可安全地在多线程间共享。
 *
 * 遵循 [HashCodec] 契约：不关闭输入源，由调用方负责输入源的生命周期。
 *
 * JVM 上优先使用 JDK `MessageDigest`（可复用已注册 Provider 提供的算法）；
 * 算法不可用时回退到本库的纯 Kotlin 实现。其他平台使用纯 Kotlin 实现。
 *
 * 子类只需指定算法名称；JVM 上也可借此扩展 JDK 默认提供者之外的算法
 * （如 BouncyCastle 提供的 SM3），前提是相应 `java.security.Provider` 已注册。
 *
 * @param algorithm 算法名称，例如 `MD5`、`SHA-256`、`SHA3-256`
 */
abstract class MessageDigestCodec(private val algorithm: String) : HashCodec {
    /**
     * 以 8KB 缓冲区流式计算输入源内容的哈希值。
     *
     * 不关闭输入源；每次调用新建摘要实例，线程安全。
     *
     * @param input 待计算哈希的输入源
     * @return 哈希结果字节数组
     * @throws IllegalArgumentException 当前平台不支持指定算法时抛出
     */
    override fun hash(input: Source): ByteArray {
        val digest = createDigest(algorithm)
        val buffer = ByteArray(0x2000)
        while (true) {
            val count = input.readAtMostTo(buffer)
            if (count <= 0) break
            digest.update(buffer, 0, count)
        }
        return digest.finish()
    }

    override fun hash(bytes: ByteArray): ByteArray {
        val digest = createDigest(algorithm)
        digest.update(bytes, 0x0, bytes.size)
        return digest.finish()
    }
}
