package com.mingliqiye.utils.buffer

import kotlin.reflect.KClass

/** wasmWasi 平台没有完整 Kotlin 反射，映射器需显式注册。 */
internal actual fun <T : BufferEntity> reflectionMapperOf(clazz: KClass<T>): BufferEntityMapper<T>? = null
