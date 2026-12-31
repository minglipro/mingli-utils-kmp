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
 * CurrentFile Jackson3AutoConfiguration.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.Jackson3JsonApi
import com.mingliqiye.utils.json.api.JsonApi
import com.mingliqiye.utils.json.converter.getJackson3Module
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
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
import tools.jackson.databind.ObjectMapper
import java.util.stream.Collectors

/**
 * Jackson 3 的 JSON 自动配置。
 *
 * 在类路径存在 Jackson 3 与 Spring Boot Jackson 自动配置时生效，收集统一的 [JsonBuilderCustomizer]，
 * 把转换器注册为 Jackson 3 模块，并基于 Spring 管理的 `ObjectMapper` 创建 [JsonApi]。
 */
@AutoConfiguration
@ConditionalOnClass(
    name = [
        "tools.jackson.databind.json.JsonMapper",
        "org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration",
    ],
)
@AutoConfigureAfter(name = ["org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration"])
@AutoConfigureBefore(
    name = [
        "com.mingliqiye.utils.springboot.autoconfigure.Jackson2AutoConfiguration",
        "com.mingliqiye.utils.springboot.autoconfigure.GsonAutoConfiguration",
        "com.mingliqiye.utils.springboot.autoconfigure.GsonSpring4AutoConfiguration",
        "com.mingliqiye.utils.springboot.autoconfigure.FastJson2AutoConfiguration",
    ],
)
open class Jackson3AutoConfiguration {
    /**
     * 伴生对象，持有本配置类的日志记录器。
     */
    companion object {
        /**
         * 本配置类的日志记录器。
         */
        val log = KotlinLogging.getLogger<Jackson3AutoConfiguration>()
    }

    /**
     * 创建 Jackson 3 的 Mapper 构建定制器。
     *
     * @param builders 统一 JSON 构建定制器
     * @return Jackson 3 构建定制器
     */
    @Bean("mingli-jackson3ObjectMapperBuilderCustomizer")
    open fun jackson3ObjectMapperBuilderCustomizer(
        builders: ObjectProvider<JsonBuilderCustomizer>,
    ): JsonMapperBuilderCustomizer {
        val customizers = builders.orderedStream().collect(Collectors.toList())
        val impl = JsonBuilderImpl()
        log.info { "found ${customizers.size} JsonBuilderCustomizer" }
        customizers.forEach {
            it.customize(impl)
        }
        return JsonMapperBuilderCustomizer {
            it.addModules(*impl.converters.map { converter -> converter.getJackson3Module() }.toTypedArray())
        }
    }

    /**
     * 基于 Spring 管理的 ObjectMapper 创建 [JsonApi]。
     *
     * @param objectMapper Spring 管理的 Jackson 3 ObjectMapper
     * @return Jackson 3 JSON API
     */
    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(objectMapper: ObjectMapper): JsonApi = Jackson3JsonApi(objectMapper).also {
        JSONA.jsonApi = it
        log.info { "JSONA use ${it.javaClass}" }
    }
}
