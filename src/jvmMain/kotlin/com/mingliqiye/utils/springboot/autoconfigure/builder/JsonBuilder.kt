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
 * CurrentFile JsonBuilder.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.springboot.autoconfigure.builder

import com.mingliqiye.utils.json.converter.BaseJsonConverter

/**
 * 统一 JSON 构建器。
 *
 * 所有 JSON 实现（Jackson 2 / Jackson 3 / Gson / Fastjson2 / mingli-document）的
 * 自动配置共用本类型，用来收集 [BaseJsonConverter]。
 */
sealed class JsonBuilder {
    /**
     * 追加单个 JSON 转换器。
     *
     * @param jsonConverter 待追加的转换器
     * @return 当前构建器
     */
    abstract fun addJsonConverter(jsonConverter: BaseJsonConverter<*>): JsonBuilder

    /**
     * 批量追加 JSON 转换器。
     *
     * @param jsonConverters 待追加的转换器
     * @return 当前构建器
     */
    abstract fun addJsonConverters(vararg jsonConverters: BaseJsonConverter<*>): JsonBuilder
}

/**
 * [JsonBuilder] 的默认实现，内部使用可变列表收集转换器。
 */
class JsonBuilderImpl : JsonBuilder() {
    /**
     * 已收集的 JSON 转换器。
     */
    val converters: MutableList<BaseJsonConverter<*>> = mutableListOf()

    /**
     * 将单个 JSON 转换器加入内部列表。
     *
     * @param jsonConverter 待追加的转换器
     * @return 当前构建器
     */
    override fun addJsonConverter(jsonConverter: BaseJsonConverter<*>): JsonBuilder {
        converters.add(jsonConverter)
        return this
    }

    /**
     * 将多个 JSON 转换器加入内部列表。
     *
     * @param jsonConverters 待追加的转换器
     * @return 当前构建器
     */
    override fun addJsonConverters(vararg jsonConverters: BaseJsonConverter<*>): JsonBuilder {
        converters.addAll(jsonConverters)
        return this
    }
}
