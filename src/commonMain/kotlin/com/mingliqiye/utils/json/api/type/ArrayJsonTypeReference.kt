package com.mingliqiye.utils.json.api.type

import kotlin.PublishedApi
import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * [JsonTypeReference] 的 Array 具名子类。
 *
 * 泛型实参在创建时固化为 [KType]，不依赖运行时反射，全部平台可用。
 *
 * 使用方式：
 * ```
 * val ref = ArrayJsonTypeReference.of<String>()
 * ```
 *
 * JVM 平台额外提供从 KClass 创建的方式，见 jvmMain 的
 * [com.mingliqiye.utils.json.api.type.of]。
 *
 * @param E 元素类型
 */
class ArrayJsonTypeReference<E> @PublishedApi internal constructor(type: KType) : JsonTypeReference<Array<E>>(type) {

    companion object {

        /**
         * 根据 reified 元素类型创建 Array 类型引用。
         *
         * @param E 元素类型
         * @return Array 类型引用实例
         */
        inline fun <reified E> of(): ArrayJsonTypeReference<E> = ArrayJsonTypeReference(typeOf<Array<E>>())
    }
}
