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
 * CurrentFile PlatformBase64.kt
 * LastUpdate 2026-12-26 00:12:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.platform

/**
 * 平台 Base64 编码入口。
 *
 * JVM 上直接使用 `java.util.Base64`（与原 JVM 实现完全一致）；native 平台因 Foundation /
 * CryptoAPI 与 JDK 的严格解码规则（非法字符、长度、填充、末尾填充位）并不一致，为避免不同平台
 * 出现成功/失败差异，返回 `null` 并回退到 `com.mingliqiye.utils.base` 的纯 Kotlin 严格实现。
 *
 * @param bytes 待编码字节
 * @param urlSafe 是否使用 URL 安全字母表（`-`、`_`）
 * @param padded 是否输出末尾 `=` 填充
 * @return 编码结果；`null` 表示当前平台不提供该实现，调用方应回退纯 Kotlin
 */
internal expect fun platformBase64Encode(bytes: ByteArray, urlSafe: Boolean, padded: Boolean): String?

/**
 * 平台 Base64 解码入口。
 *
 * JVM 使用 `java.util.Base64` 严格解码；native 返回 `null`，由纯 Kotlin 严格实现处理。
 * 平台实现遇到非法输入应抛出 `IllegalArgumentException`。
 *
 * @param string 待解码字符串
 * @param urlSafe 是否使用 URL 安全字母表（`-`、`_`）
 * @return 解码结果；`null` 表示当前平台不提供该实现，调用方应回退纯 Kotlin
 */
internal expect fun platformBase64Decode(string: String, urlSafe: Boolean): ByteArray?
