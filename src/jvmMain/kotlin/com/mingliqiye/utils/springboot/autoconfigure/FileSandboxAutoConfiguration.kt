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
 * CurrentFile FileSandboxAutoConfiguration.kt
 * LastUpdate 2026-12-07 12:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.file.FileSandbox
import com.mingliqiye.utils.file.FileSandboxOptions
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import java.nio.file.Paths

/**
 * [FileSandbox] 的 Spring Boot 自动配置。
 *
 * 仅当 `mingli.file.sandbox.enabled=true` 时生效，使用 [FileSandboxProperties] 中的属性
 * 构造唯一的 [FileSandbox] Bean；若容器中已存在 [FileSandbox]，则让行给已有 Bean。
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "mingli.file.sandbox", name = ["enabled"], havingValue = "true")
@EnableConfigurationProperties(FileSandboxProperties::class)
open class FileSandboxAutoConfiguration {
    /**
     * 根据配置属性创建文件沙箱。
     *
     * [FileSandboxProperties.root] 为空白时使用当前工作目录（`Paths.get("")`）作为根目录。
     *
     * @param properties 文件沙箱配置属性
     * @return 文件沙箱实例
     */
    @Bean("mingliFileSandbox")
    @ConditionalOnMissingBean(FileSandbox::class)
    open fun fileSandbox(properties: FileSandboxProperties): FileSandbox {
        val root = if (properties.root.isBlank()) Paths.get("") else Paths.get(properties.root)
        return FileSandbox.of(
            root,
            FileSandboxOptions(
                allowAbsolutePath = properties.allowAbsolutePath,
                allowSymbolicLink = properties.allowSymbolicLink,
                maxDepth = properties.maxDepth,
                allowedExtensions = properties.allowedExtensions.toSet(),
                createParentDirectories = properties.createParentDirectories,
                charset = properties.charset,
            ),
        )
    }
}
