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
 * CurrentFile NetworkEndpointJsonConverter.kt
 * LastUpdate 2026-12-24 01:07:47
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.annotation.SpringComponent
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.network.NetworkEndpoint
import kotlin.reflect.KClass

/**
 * [NetworkEndpoint] 的 JSON 字符串转换器。
 *
 * 实现 [BaseJsonConverter]，负责在网络端点对象与 JSON 字符串之间进行转换：
 * 序列化时输出形如 `host:port` 的字符串，反序列化时将 `host:port` 字符串还原为
 * [NetworkEndpoint] 实例。
 *
 * ### 域名与 DNS
 * `NetworkEndpoint.of(String)` 会在创建时解析域名，因此反序列化域名端点会触发一次
 * DNS 查询，解析结果取决于调用时的网络和 DNS 状态；离线、DNS 故障或域名变化都可能导致
 * 解析失败或得到与写入时不同的地址。这是 [NetworkEndpoint] 的既有契约，JSON 转换器
 * 不改变该行为。需要纯本地、确定性的反序列化时应使用 IP 字面量，或在调用方避免在
 * 不可信 JSON 解析路径上解析域名。
 *
 * @see BaseJsonConverter
 * @see NetworkEndpoint
 */
@SpringComponent
open class NetworkEndpointJsonConverter : BaseJsonConverter<NetworkEndpoint> {
    /**
     * 将网络端点写为 `host:port` 形式的 JSON 字符串，null 时写入 null
     */
    override fun convert(obj: NetworkEndpoint?, jsonWriter: BaseJsonWriter, annotationGetter: AnnotationGetter) {
        if (obj == null) jsonWriter.setNull() else jsonWriter.setString(obj.toString())
    }

    /**
     * 从 `host:port` 形式的 JSON 字符串还原网络端点。
     *
     * 域名输入会由 [NetworkEndpoint.of] 立即解析，可能触发 DNS 查询并抛出
     * [com.mingliqiye.utils.network.NetworkException]；详见类文档的“域名与 DNS”说明。
     *
     * @throws JsonParserException 当节点不是字符串类型时抛出
     * @throws com.mingliqiye.utils.network.NetworkException 当字符串格式非法或域名无法解析时抛出
     */
    override fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): NetworkEndpoint? =
        if (jsonReader.isNotNull) {
            if (!jsonReader.isString) throw JsonParserException("type item not string")
            NetworkEndpoint.of(jsonReader.getString())
        } else {
            null
        }

    /**
     * 获取转换器处理的类型。
     *
     * @return [NetworkEndpoint] 类型引用
     */
    override fun getType(): JsonTypeReference<NetworkEndpoint> = JsonTypeReference.of()
    override fun getClazz(): KClass<NetworkEndpoint> = NetworkEndpoint::class
}
