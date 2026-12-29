package com.mingliqiye.utils.buffer

import kotlin.reflect.KClass

/**
 * JVM 上通过伴生对象静态字段查找 [BufferEntityMapper]。
 *
 * 该实现不依赖 kotlin-reflect，支持默认或自定义名称的伴生对象。
 */
@Suppress("UNCHECKED_CAST")
internal actual fun <T : BufferEntity> reflectionMapperOf(clazz: KClass<T>): BufferEntityMapper<T>? {
    val javaClass = clazz.java
    for (field in javaClass.declaredFields) {
        if (!java.lang.reflect.Modifier.isStatic(field.modifiers)) {
            continue
        }
        val value = try {
            field.isAccessible = true
            field.get(null)
        } catch (_: Throwable) {
            null
        }
        if (value is BufferEntityMapper<*>) {
            return value as BufferEntityMapper<T>
        }
    }
    return null
}
