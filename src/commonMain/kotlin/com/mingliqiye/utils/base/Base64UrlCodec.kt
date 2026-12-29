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
 * CurrentFile Base64UrlCodec.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

/**
 * URL 安全 Base64 编解码器实现类。
 *
 * 使用 '-' 和 '_' 替代标准 Base64 中的 '+' 和 '/'，适用于 URL 与文件名场景；
 * 编码结果带末尾 '=' 填充，解码规则见 [PureBase64Codec]。
 */
internal class Base64UrlCodec : PureBase64Codec(urlSafe = true, padded = true)
