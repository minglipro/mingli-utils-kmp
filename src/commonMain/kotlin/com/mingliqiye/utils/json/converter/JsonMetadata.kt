package com.mingliqiye.utils.json.converter

import kotlin.reflect.KClass

/**
 * 类的 JSON 元数据：由 KSP 处理器在编译期扫描 [JsonProperty] 注解生成，
 * 供运行时（含 Native / JS 等无反射平台）查询类与属性的 JSON 名称映射。
 *
 * @param className 类全名
 * @param jsonName 类级注解指定的 JSON 名称，未指定时为 null
 * @param properties 属性名到 JSON 名称的映射（仅包含显式标注了 name 的属性）
 */
class JsonClassMeta(
    val className: String,
    val jsonName: String?,
    val properties: Map<String, String>,
)

/**
 * JSON 元数据提供者，由 KSP 生成的实现类提供查找能力。
 */
interface JsonMetadataProvider {

    /**
     * 按类全名查询 JSON 元数据。
     *
     * @param className 类全名
     * @return 类元数据，未标注 [JsonProperty] 或不存在时返回 null
     */
    fun classMeta(className: String): JsonClassMeta?
}

/**
 * 全局 JSON 元数据查询入口。
 *
 * 底层数据由 KSP 处理器在编译期生成（[jsonMetadataProvider]），
 * 因此在全部平台（含 Native / JS）均可使用，不依赖运行时反射。
 */
object JsonMetadata {

    private val provider: JsonMetadataProvider = jsonMetadataProvider()

    /**
     * 查询类的 JSON 元数据。
     *
     * @param kClass 目标类
     * @return 类元数据，未标注或无法定位时返回 null
     */
    fun of(kClass: KClass<*>): JsonClassMeta? =
        provider.classMeta(kClass.qualifiedName ?: return null)

    /**
     * 查询类级 JSON 名称。
     *
     * @param kClass 目标类
     * @return 类级注解指定的 JSON 名称，未指定时返回 null
     */
    fun jsonName(kClass: KClass<*>): String? = of(kClass)?.jsonName

    /**
     * 查询属性的 JSON 名称。
     *
     * @param kClass 目标类
     * @param propertyName 属性名
     * @return 属性注解指定的 JSON 名称，未标注时返回 null
     */
    fun propertyJsonName(kClass: KClass<*>, propertyName: String): String? =
        of(kClass)?.properties?.get(propertyName)
}

/** 平台的元数据提供者，实际返回 KSP 生成的实现。 */
internal expect fun jsonMetadataProvider(): JsonMetadataProvider
