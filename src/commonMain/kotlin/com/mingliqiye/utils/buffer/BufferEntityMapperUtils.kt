package com.mingliqiye.utils.buffer

import kotlin.reflect.KClass

/**
 * 映射器注册表。
 *
 * JVM 可通过运行时反射自动查找伴生对象中的 [BufferEntityMapper]；JS、Native 没有完整反射能力，
 * 需要在使用顶层扩展前通过 [registerBufferEntityMapper] 显式注册实体映射器。
 */
private val mapperRegistry: MutableMap<KClass<*>, BufferEntityMapper<*>> = mutableMapOf()

/**
 * 为指定实体类型注册映射器。
 *
 * 注册后，[toByteArray] 与 [toByteArrayWithSize] 等扩展可根据实体类型找到映射器。
 * 该注册表在所有平台上都可用；JVM 上也可省略注册，由反射查找伴生对象。
 */
fun <T : BufferEntity> registerBufferEntityMapper(clazz: KClass<T>, mapper: BufferEntityMapper<T>) {
    mapperRegistry[clazz] = mapper
}

/** 以具体化类型参数注册映射器。 */
inline fun <reified T : BufferEntity> registerBufferEntityMapper(mapper: BufferEntityMapper<T>) {
    registerBufferEntityMapper(T::class, mapper)
}

/**
 * 平台反射查找映射器；不支持反射的平台返回 `null`，由公共注册表兜底。
 */
internal expect fun <T : BufferEntity> reflectionMapperOf(clazz: KClass<T>): BufferEntityMapper<T>?

/**
 * 获取 [T] 的映射器。
 *
 * 优先使用显式注册的映射器，未注册时尝试平台反射；都失败时抛出 [IllegalStateException]。
 */
@PublishedApi
@Suppress("UNCHECKED_CAST")
internal fun <T : BufferEntity> mapperOf(clazz: KClass<T>): BufferEntityMapper<T> {
    mapperRegistry[clazz]?.let { return it as BufferEntityMapper<T> }
    val mapper = reflectionMapperOf(clazz)
        ?: error(
            "无法获取 $clazz 的 BufferEntityMapper：请通过 registerBufferEntityMapper 注册映射器，或者构造伴生对象时传入kClass" +
                "或直接使用 BufferEntityMapper 的 encode/decode 方法",
        )
    mapperRegistry[clazz] = mapper
    return mapper
}

/**
 * 使用已解析的映射器将当前实体编码为不带长度前缀的字节数组。
 *
 * @throws IllegalStateException 未注册映射器且当前平台无法反射查找时抛出
 */
inline fun <reified T : BufferEntity> T.toByteArray(): ByteArray = mapperOf(T::class).encode(this)

/**
 * 使用已解析的映射器将当前实体编码为带 varint 长度前缀的字节数组。
 *
 * @throws IllegalStateException 未注册映射器且当前平台无法反射查找时抛出
 */
inline fun <reified T : BufferEntity> T.toByteArrayWithSize(): ByteArray = mapperOf(T::class).encodeWithSize(this)

/** 使用显式映射器将当前实体编码为不带长度前缀的字节数组。 */
fun <T : BufferEntity> T.toByteArray(mapper: BufferEntityMapper<T>): ByteArray = mapper.encode(this)

/** 使用显式映射器将当前实体编码为带 varint 长度前缀的字节数组。 */
fun <T : BufferEntity> T.toByteArrayWithSize(mapper: BufferEntityMapper<T>): ByteArray = mapper.encodeWithSize(this)
