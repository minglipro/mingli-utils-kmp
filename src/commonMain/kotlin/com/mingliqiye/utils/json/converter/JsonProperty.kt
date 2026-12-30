package com.mingliqiye.utils.json.converter

import kotlin.reflect.KClass

/**
 * JSON 属性注解：标注类或属性在 JSON 中的名称映射。
 *
 * 注解由 KSP 处理器在编译期消费并物化为运行时元数据（见 [JsonMetadata]），
 * 因此全部平台（含 Native / JS）可用；JVM 平台同时可通过 [AnnotationGetter]
 * 以反射方式读取。
 *
 * @param name JSON 中的名称，空串表示不指定映射
 * @param type 关联的类型信息（预留，KSP 暂不消费）
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.PROPERTY)
annotation class JsonProperty(val name: String = "", val type: KClass<*> = Any::class)
