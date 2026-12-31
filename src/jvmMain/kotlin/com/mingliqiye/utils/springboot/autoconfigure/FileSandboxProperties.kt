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
 * CurrentFile FileSandboxProperties.kt
 * LastUpdate 2026-12-07 12:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.file.DEFAULT_CHARSET
import org.springframework.boot.context.properties.ConfigurationProperties
import java.nio.charset.Charset

/**
 * FileSandbox 的 Spring Boot 配置属性，前缀 `mingli.file.sandbox`。
 *
 * 使用示例（application.yml）：
 * ```yaml
 * mingli:
 *   file:
 *     sandbox:
 *       enabled: true
 *       root: ./data
 *       max-depth: 3
 *       allowed-extensions: [txt, json]
 * ```
 */
@ConfigurationProperties(prefix = "mingli.file.sandbox")
class FileSandboxProperties {
    /** 是否启用 FileSandbox 自动配置，默认 false。 */
    var enabled: Boolean = false

    /** 沙箱根目录，空白表示当前工作目录。 */
    var root: String = ""

    /** 是否允许绝对路径（仍必须在根目录内）。 */
    var allowAbsolutePath: Boolean = false

    /** 是否允许路径经过符号链接（真实路径仍必须在根目录内）。 */
    var allowSymbolicLink: Boolean = false

    /** 相对根目录允许的最大层级，0 表示不限制。 */
    var maxDepth: Int = 0

    /** 内容读写允许的扩展名白名单，空集合表示不限制。 */
    var allowedExtensions: MutableSet<String> = LinkedHashSet()

    /** 写文件时是否自动创建父目录。 */
    var createParentDirectories: Boolean = true

    /** 文本读写默认字符集，默认 UTF-8。 */
    var charset: Charset = DEFAULT_CHARSET
}
