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
 * CurrentFile JsonAutoConfiguration.kt
 * LastUpdate 2026-12-24 01:09:05
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.json.converters.base.BaseJsonConverter
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.context.annotation.Bean

/**
 * 默认 JSON 转换器自动配置。
 *
 * 注册统一的 [JsonBuilderCustomizer]，预置 UUID、DateTime、NetworkEndpoint 三种转换器；
 * 所有 JSON 自动配置都会收集并应用本配置。
 */
@AutoConfiguration
open class JsonAutoConfiguration {
    /**
     * 创建预置默认转换器的统一 JSON 构建定制器。
     *
     * @return 统一 JSON 构建定制器
     */
    @Bean("mingli-autoConfigurationJsonBuilderCustomizer")
    open fun jsonBuilderCustomizer(baseJsonConverter: ObjectProvider<BaseJsonConverter<*>>): JsonBuilderCustomizer =
        JsonBuilderCustomizer {
            baseJsonConverter.orderedStream().forEach(it::addJsonConverters)
        }
}
