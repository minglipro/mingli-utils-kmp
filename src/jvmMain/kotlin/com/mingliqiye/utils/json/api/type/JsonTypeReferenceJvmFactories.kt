@file:JvmName("JsonTypeReferenceJvmFactories")

package com.mingliqiye.utils.json.api.type

import kotlin.ExperimentalStdlibApi
import kotlin.jvm.kotlin
import kotlin.reflect.KClass
import kotlin.reflect.KTypeProjection
import kotlin.reflect.full.createType

/**
 * JVM 平台：从 KClass 创建具名类型引用。
 *
 * 命名为 from 以避免遮蔽各具名类 companion 中同名的 reified 工厂 of()。
 * JS / Native 平台没有从 KClass 构造 KType 的反射能力，因此这些工厂仅 JVM 提供；
 * 跨平台代码请使用各具名类的 reified 工厂。
 */
@OptIn(ExperimentalStdlibApi::class)
fun <T : Any> ListJsonTypeReference.Companion.from(elementType: KClass<T>): ListJsonTypeReference<T> =
    ListJsonTypeReference(List::class.createType(listOf(KTypeProjection.invariant(elementType.createType()))))

/**
 * JVM 平台：从 java.lang.Class 创建 List 类型引用（Java 侧直接传入 Class）。
 */
fun <T : Any> ListJsonTypeReference.Companion.from(clazz: Class<T>): ListJsonTypeReference<T> = from(clazz.kotlin)

/**
 * JVM 平台：从键值类型的 KClass 创建 Map 类型引用。
 */
@OptIn(ExperimentalStdlibApi::class)
fun <K : Any, V : Any> MapJsonTypeReference.Companion.from(
    keyType: KClass<K>,
    valueType: KClass<V>,
): MapJsonTypeReference<K, V> = MapJsonTypeReference(
    Map::class.createType(
        listOf(
            KTypeProjection.invariant(keyType.createType()),
            KTypeProjection.invariant(valueType.createType()),
        ),
    ),
)

/**
 * JVM 平台：从键值类型的 java.lang.Class 创建 Map 类型引用（Java 侧直接传入 Class）。
 */
fun <K : Any, V : Any> MapJsonTypeReference.Companion.from(
    keyType: Class<K>,
    valueType: Class<V>,
): MapJsonTypeReference<K, V> = from(keyType.kotlin, valueType.kotlin)

/**
 * JVM 平台：从 KClass 创建 Array 类型引用。
 */
@OptIn(ExperimentalStdlibApi::class)
fun <T : Any> ArrayJsonTypeReference.Companion.from(elementType: KClass<T>): ArrayJsonTypeReference<T> =
    ArrayJsonTypeReference(Array::class.createType(listOf(KTypeProjection.invariant(elementType.createType()))))

/**
 * JVM 平台：从 java.lang.Class 创建 Array 类型引用（Java 侧直接传入 Class）。
 */
fun <T : Any> ArrayJsonTypeReference.Companion.from(clazz: Class<T>): ArrayJsonTypeReference<T> = from(clazz.kotlin)
