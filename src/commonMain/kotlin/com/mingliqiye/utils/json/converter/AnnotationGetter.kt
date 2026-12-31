package com.mingliqiye.utils.json.converter

import kotlin.reflect.KClass

/**
 * 注解获取接口，用于在自定义序列化/反序列化时读取字段上的注解。
 *
 * 接口成员为抽象方法，由各平台（或业务实现类）提供具体能力；
 *
 * （Native / JS）无法使用反射读取注解
 */
expect interface AnnotationGetter {
    /**
     * 获取指定类型的注解
     *
     * @param clazz 注解的 KClass 类型
     * @return 注解实例，不存在时返回 null
     */
    fun <T : Annotation> getAnnotation(clazz: KClass<T>): T?

    companion object : EmptyAnnotationGetter
}

inline fun <reified T : Annotation> AnnotationGetter.getAnnotation(): T? = getAnnotation(T::class)

/**
 * 注解获取接口的空实现，所有 [getAnnotation] 查询均返回 null。
 *
 * 适用于不支持运行时注解的平台（Native / JS）或无注解需求的自定义序列化器。
 */
open class EmptyAnnotationGetter : AnnotationGetter {
    override fun <T : Annotation> getAnnotation(clazz: KClass<T>): T? = null
}
