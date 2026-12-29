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
 * CurrentFile Base64NoPaddingCodec.kt
 * LastUpdate 2026-12-25 23:50:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.base

/**
 * 无填充 Base64 URL 编解码器实现类。
 *
 * 使用 URL 安全的 Base64 字母表，编码结果不带末尾的 '=' 填充字符；
 * 解码与 `java.util.Base64.getUrlDecoder()` 一致，同时接受带填充与不带填充的输入，
 * 规则见 [PureBase64Codec]。
 */
internal class Base64NoPaddingCodec : PureBase64Codec(urlSafe = true, padded = false)
