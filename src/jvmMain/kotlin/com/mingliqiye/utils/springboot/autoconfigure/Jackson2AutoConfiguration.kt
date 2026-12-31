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
 * CurrentFile Jackson2AutoConfiguration.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.fasterxml.jackson.databind.ObjectMapper
import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.JacksonJsonApi
import com.mingliqiye.utils.json.api.JsonApi
import com.mingliqiye.utils.json.converter.getJacksonModule
import com.mingliqiye.utils.logger.getLogger
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderImpl
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigureAfter
import org.springframework.boot.autoconfigure.AutoConfigureBefore
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import java.util.stream.Collectors

/**
 * Jackson 2 的 JSON 自动配置。
 *
 * 在类路径存在 Jackson 2 与 Spring Boot Jackson 自动配置时生效，收集统一的 [JsonBuilderCustomizer]，
 * 把转换器注册为 Jackson 2 模块，并基于 Spring 管理的 `ObjectMapper` 创建 [JsonApi]。
 */
@AutoConfiguration
@ConditionalOnClass(
    name = [
        "com.fasterxml.jackson.databind.ObjectMapper",
        "org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration",
    ],
)
@AutoConfigureAfter(name = ["org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration"])
@AutoConfigureBefore(
    name = [
        "com.mingliqiye.utils.springboot.autoconfigure.GsonAutoConfiguration",
        "com.mingliqiye.utils.springboot.autoconfigure.GsonSpring4AutoConfiguration",
        "com.mingliqiye.utils.springboot.autoconfigure.FastJson2AutoConfiguration",
    ],
)
open class Jackson2AutoConfiguration {
    /**
     * 伴生对象，持有本配置类的日志记录器。
     */
    companion object {
        /**
         * 本配置类的日志记录器。
         */
        val log = KotlinLogging.getLogger<Jackson2AutoConfiguration>()
    }

    /**
     * 创建 Jackson 2 的 ObjectMapper 构建定制器。
     *
     * @param builders 统一 JSON 构建定制器
     * @return Jackson 2 构建定制器
     */
    @Bean("mingli-jackson2ObjectMapperBuilderCustomizer")
    open fun jackson2ObjectMapperBuilderCustomizer(
        builders: ObjectProvider<JsonBuilderCustomizer>,
    ): Jackson2ObjectMapperBuilderCustomizer {
        val customizers = builders.orderedStream().collect(Collectors.toList())
        val impl = JsonBuilderImpl()
        log.info { "found ${customizers.size} JsonBuilderCustomizer" }
        customizers.forEach {
            it.customize(impl)
        }
        return Jackson2ObjectMapperBuilderCustomizer {
            it.modulesToInstall(*impl.converters.map { converter -> converter.getJacksonModule() }.toTypedArray())
        }
    }

    /**
     * 基于 Spring 管理的 ObjectMapper 创建 [JsonApi]。
     *
     * @param objectMapper Spring 管理的 Jackson 2 ObjectMapper
     * @return Jackson 2 JSON API
     */
    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(objectMapper: ObjectMapper): JsonApi = JacksonJsonApi(objectMapper).also {
        JSONA.jsonApi = it
        log.info { "JSONA use ${it.javaClass}" }
    }
}
