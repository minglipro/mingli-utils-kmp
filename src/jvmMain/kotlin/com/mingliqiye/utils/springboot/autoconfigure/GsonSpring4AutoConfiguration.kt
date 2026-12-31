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
 * CurrentFile GsonSpring4AutoConfiguration.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.google.gson.Gson
import com.mingliqiye.utils.json.api.GsonJsonApi
import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.JsonApi
import com.mingliqiye.utils.json.converter.getGsonTypeAdapterFactory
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
import org.springframework.boot.autoconfigure.gson.GsonBuilderCustomizer
import org.springframework.context.annotation.Bean
import java.util.stream.Collectors

/**
 * Gson 的 Spring4 JSON 自动配置。
 *
 * 在类路径存在 Gson 时生效，收集统一的 [com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer]，
 * 把转换器注册为 Gson 类型适配器，并基于 Spring 管理的 [com.google.gson.Gson] 创建 [com.mingliqiye.utils.json.api.base.JsonApi]。
 */
@AutoConfiguration
@ConditionalOnClass(
    name = ["com.google.gson.Gson", "org.springframework.boot.gson.autoconfigure.GsonAutoConfiguration"],
)
@AutoConfigureAfter(name = ["org.springframework.boot.gson.autoconfigure.GsonAutoConfiguration"])
@AutoConfigureBefore(name = ["com.mingliqiye.utils.springboot.autoconfigure.FastJson2AutoConfiguration"])
open class GsonSpring4AutoConfiguration {
    /**
     * 伴生对象，持有本配置类的日志记录器。
     */
    companion object {
        /**
         * 本配置类的日志记录器。
         */
        val log = KotlinLogging.getLogger<GsonSpring4AutoConfiguration>()
    }

    /**
     * 创建 Gson 构建定制器。
     *
     * @param builders 统一 JSON 构建定制器
     * @return Gson 构建定制器
     */
    @Bean("mingli-gsonSpring4BuilderCustomizer")
    open fun gsonBuilderCustomizer(builders: ObjectProvider<JsonBuilderCustomizer>): GsonBuilderCustomizer {
        val customizers = builders.orderedStream().collect(Collectors.toList())
        val impl = JsonBuilderImpl()
        log.info { "found ${customizers.size} JsonBuilderCustomizer" }
        customizers.forEach {
            it.customize(impl)
        }
        return GsonBuilderCustomizer {
            impl.converters.map { converter -> converter.getGsonTypeAdapterFactory() }.forEach { typeAdapterFactory ->
                it.registerTypeAdapterFactory(typeAdapterFactory)
            }
        }
    }

    /**
     * 基于 Spring 管理的 [com.google.gson.Gson] 创建 [com.mingliqiye.utils.json.api.base.JsonApi]。
     *
     * @param gson Spring 管理的 Gson
     * @return Gson JSON API
     */
    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(gson: Gson): JsonApi = GsonJsonApi(gson).also {
        JSONA.jsonApi = it
        log.info { "JSONA use ${it.javaClass}" }
    }
}
