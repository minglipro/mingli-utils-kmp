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
 * ModuleName mingli-utils.main
 * CurrentFile Endianness.kt
 * LastUpdate 2026-12-26 03:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.bytes

/**
 * 多字节数值的字节序（commonMain 跨平台类型）。
 *
 * 与 JVM 的 `java.nio.ByteOrder` 对应：`BIG_ENDIAN` 为网络字节序，`LITTLE_ENDIAN` 为 x86/ARM 本机小端序。
 * 使用 [ByteCodec] 或 `kotlinx-io` 的 `Buffer`/`Source`/`Sink` 读写多字节数值时显式传入/选择端序，避免平台默认差异。
 */
enum class Endianness {
    /** 大端序：高位字节在前（网络字节序）。 */
    BIG_ENDIAN,

    /** 小端序：低位字节在前。 */
    LITTLE_ENDIAN,
}
