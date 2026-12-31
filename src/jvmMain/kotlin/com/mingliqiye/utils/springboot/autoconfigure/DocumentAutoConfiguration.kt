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
 * CurrentFile DocumentAutoConfiguration.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure

import com.mingliqiye.document.format.json.JsonMapper
import com.mingliqiye.document.spring.boot4.autoconfigure.DocumentBuilder
import com.mingliqiye.utils.json.api.JSONA
import com.mingliqiye.utils.json.api.JsonApi
import com.mingliqiye.utils.json.api.MingliDocumentJsonApi
import com.mingliqiye.utils.json.converters.base.toDocumentConverter
import com.mingliqiye.utils.logger.getLogger
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderCustomizer
import com.mingliqiye.utils.springboot.autoconfigure.builder.JsonBuilderImpl
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.AutoConfigureAfter
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean
import java.util.stream.Collectors

/**
 * mingli-document 的 Spring Boot 自动配置。
 *
 * 仅当类路径存在
 * `com.mingliqiye.document.spring.boot4.autoconfigure.DocumentJsonMapperAutoConfiguration`
 * 时生效，说明业务项目已经启用 mingli-document 的 Spring Boot 4 Mapper 自动配置。
 *
 * 本配置做两件事：
 * - 把容器中的 [JsonBuilderCustomizer] 转换为 mingli-document 的 `DocumentBuilder`，
 *   向 Mapper 注册 mingli-utils 的 JSON 转换器；
 * - 包装 Spring 管理的 mingli-document `JsonMapper`，创建 [JsonApi] 并初始化 [JSONA]。
 *
 * @see MingliDocumentJsonApi
 * @see DocumentBuilder
 */
@AutoConfiguration
@ConditionalOnClass(
    name = ["com.mingliqiye.document.spring.boot4.autoconfigure.DocumentJsonMapperAutoConfiguration"],
)
@AutoConfigureAfter(name = ["com.mingliqiye.document.spring.boot4.autoconfigure.DocumentJsonMapperAutoConfiguration"])
open class DocumentAutoConfiguration {
    /**
     * 伴生对象，持有本配置类的日志记录器。
     */
    companion object {
        /**
         * 本配置类的日志记录器。
         */
        val log = KotlinLogging.getLogger<DocumentAutoConfiguration>()
    }

    /**
     * 把统一 JSON 构建器中的转换器注册到 mingli-document Mapper。
     *
     * @param builders 容器中的统一 JSON 构建定制器
     * @return mingli-document 的 Mapper 扩展点
     */
    @Bean("mingli-documentBuilderCustomizer")
    open fun documentBuilderCustomizer(builders: ObjectProvider<JsonBuilderCustomizer>): DocumentBuilder {
        val customizers = builders.orderedStream().collect(Collectors.toList())
        val impl = JsonBuilderImpl()
        log.info {
            "found ${customizers.size} JsonBuilderCustomizer"
        }
        customizers.forEach {
            it.customize(impl)
        }
        return DocumentBuilder { mapperBuilder, _ ->
            impl.converters.forEach { mapperBuilder.addConverter(it.toDocumentConverter()) }
        }
    }

    /**
     * 包装 Spring 管理的 mingli-document [JsonMapper] 为 [JsonApi]。
     *
     * 容器中已存在 [JsonApi] 时跳过。
     *
     * @param jsonMapper Spring 管理的 JSON Mapper
     * @return mingli-document JSON API
     */
    @Bean("jsonApi")
    @ConditionalOnMissingBean(JsonApi::class)
    open fun jsonApi(jsonMapper: JsonMapper): JsonApi = MingliDocumentJsonApi(jsonMapper).also {
        JSONA.jsonApi = it
        log.info {
            "JSONA use ${it.javaClass}"
        }
    }
}
