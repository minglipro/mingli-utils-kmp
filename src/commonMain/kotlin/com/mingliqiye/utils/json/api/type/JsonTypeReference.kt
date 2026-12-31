package com.mingliqiye.utils.json.api.type

import kotlin.jvm.JvmStatic
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * 通用的 JSON 类型引用类，用于在运行时保留泛型类型信息。
 *
 * 基于 kotlin.reflect.KType 实现，适用于 Kotlin Multiplatform 的全部目标平台；
 * JVM 平台可通过 [com.mingliqiye.utils.json.api.type.toJavaType] 桥接为
 * java.lang.reflect.Type 以对接 Jackson、Gson、Fastjson 等 JSON 库。
 *
 * 使用方式：
 * ```
 * // reified 便捷方式（推荐，所有平台通用）
 * val ref = JsonTypeReference.of<List<String>>()
 *
 * // 根据已有 KType 创建
 * val ref = JsonTypeReference.of<List<String>>(someKType)
 * ```
 *
 * JVM 平台额外提供基于 KClass / java.lang.Class 的创建方式，
 * 见 jvmMain 的 [com.mingliqiye.utils.json.api.type.of]。
 *
 * @param T 引用的泛型类型
 */
abstract class JsonTypeReference<T> protected constructor(private val _type: KType) :
    Comparable<JsonTypeReference<*>>,
    JsonTypeReferenceTarget {

    /**
     * 当前引用的类型信息，子类可覆写以自定义类型
     */
    override val type: KType
        get() = _type

    companion object : JsonTypeReferenceCompanionTarget {

        /**
         * 根据 reified 泛型参数创建类型引用。
         *
         * 基于编译期 typeOf 获取完整泛型信息，不依赖运行时反射，
         * 泛型实参不会被擦除。
         *
         * @param T 目标类型
         * @return 类型引用实例
         */
        inline fun <reified T> of(): JsonTypeReference<T> = of(typeOf<T>())

        @JvmStatic
        override fun <T> of(type: KType): JsonTypeReference<T> = object : JsonTypeReference<T>(type) {}
    }

    /**
     * 获取原始类型（去掉泛型参数的类型）
     *
     * @return 原始类型 KClass
     */
    fun getRawType(): KClass<*> = type.classifier as? KClass<*>
        ?: throw IllegalStateException("无法获取原始类型: $type")

    /**
     * 判断两个 JsonTypeReference 实例是否相等
     *
     * KType 的 equals 会比较分类器、泛型参数与可空性，语义正确且稳定。
     *
     * @param other 另一个对象
     * @return 是否相等
     */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is JsonTypeReference<*>) return false
        return type == other.type
    }

    /**
     * 计算当前实例的哈希码
     *
     * @return 哈希码值
     */
    override fun hashCode(): Int = type.hashCode()

    /**
     * 返回当前实例的字符串表示形式
     *
     * @return 字符串描述
     */
    override fun toString(): String = "JsonTypeReference<${describeKType(type)}>"

    /**
     * 比较当前实例与另一个实例的大小关系
     *
     * [describeKType] 的格式在各平台稳定，可以安全地用于比较排序。
     *
     * @param other 另一个 JsonTypeReference 实例
     * @return 比较结果
     */
    override fun compareTo(other: JsonTypeReference<*>): Int = describeKType(type).compareTo(describeKType(other.type))
}

/**
 * 描述 KType 的稳定字符串形式。
 *
 * JVM / Native 返回编译器生成的完整名称（如 kotlin.collections.List<kotlin.String>）；
 * JS 平台没有类全名反射，返回基于简单名的递归描述（如 List<String>）。
 */
internal expect fun describeKType(type: KType): String
