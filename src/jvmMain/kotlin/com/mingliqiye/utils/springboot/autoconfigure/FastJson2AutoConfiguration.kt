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
 * CurrentFile FastJson2AutoConfiguration.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.alibaba.fastjson2.reader.ObjectReaderProvider
import com.alibaba.fastjson2.writer.ObjectWriterProvider
import com.mingliqiye.utils.json.api.FastJson2JsonApi
import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.JsonApi
import com.mingliqiye.utils.json.converter.registerToFastJson2
import com.mingliqiye.utils.logger.getLogger
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderImpl
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import java.util.stream.Collectors

/**
 * Fastjson2 的 JSON 自动配置。
 *
 * 在类路径存在 Fastjson2 时生效，收集统一的 [JsonBuilderCustomizer]，
 * 把转换器注册到 Fastjson2，并创建 [JsonApi]。
 */
@AutoConfiguration
@ConditionalOnClass(
    name = ["com.alibaba.fastjson2.JSON"],
)
open class FastJson2AutoConfiguration {
    /**
     * 伴生对象，持有本配置类的日志记录器。
     */
    companion object {
        /**
         * 本配置类的日志记录器。
         */
        val log = KotlinLogging.getLogger<FastJson2AutoConfiguration>()
    }

    /**
     * 创建 Fastjson2 的 [JsonApi]，并把统一构建器中的转换器注册到该实例独占的 provider。
     *
     * 这里不再通过 Fastjson2 的全局注册表注册转换器，避免污染全局配置，也保证
     * [FastJson2JsonApi] 内部独立 provider 与注册的转换器一致。
     *
     * @param builders 统一 JSON 构建定制器
     * @return Fastjson2 JSON API
     */
    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(builders: ObjectProvider<JsonBuilderCustomizer>): JsonApi {
        val customizers = builders.orderedStream().collect(Collectors.toList())
        val impl = JsonBuilderImpl()
        log.info { "found ${customizers.size} JsonBuilderCustomizer" }
        customizers.forEach {
            it.customize(impl)
        }
        val writerProvider = ObjectWriterProvider()
        val readerProvider = ObjectReaderProvider()
        impl.converters.forEach { converter ->
            converter.registerToFastJson2(writerProvider, readerProvider)
        }
        return FastJson2JsonApi(writerProvider, readerProvider).also {
            JSONA.jsonApi = it
            log.info { "JSONA use ${it.javaClass}" }
        }
    }
}
