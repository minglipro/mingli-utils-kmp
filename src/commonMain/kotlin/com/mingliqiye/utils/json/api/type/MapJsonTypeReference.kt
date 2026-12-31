package com.mingliqiye.utils.json.api.type

import kotlin.PublishedApi
import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * [JsonTypeReference] 的 Map 具名子类。
 *
 * 泛型实参在创建时固化为 [KType]，不依赖运行时反射，全部平台可用。
 *
 * 使用方式：
 * ```
 * val ref = MapJsonTypeReference.of<String, Int>()
 * ```
 *
 * JVM 平台额外提供从 KClass 创建的方式，见 jvmMain 的
 * [com.mingliqiye.utils.json.api.type.of]。
 *
 * @param K 键类型
 * @param V 值类型
 */
class MapJsonTypeReference<K, V> @PublishedApi internal constructor(type: KType) : JsonTypeReference<Map<K, V>>(type) {

    companion object {

        /**
         * 根据 reified 键值类型创建 Map 类型引用。
         *
         * @param K 键类型
         * @param V 值类型
         * @return Map 类型引用实例
         */
        inline fun <reified K, reified V> of(): MapJsonTypeReference<K, V> = MapJsonTypeReference(typeOf<Map<K, V>>())
    }
}
