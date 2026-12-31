package com.mingliqiye.utils.json.converter

import kotlin.reflect.KClass

/**
 * 注解获取接口的空实现，所有 [getAnnotation] 查询均返回 null。
 *
 * 适用于不支持运行时注解的平台（Native / JS）或无注解需求的自定义序列化器。
 */
open class EmptyAnnotationGetter : AnnotationGetter {
    override fun <T : Annotation> getAnnotation(clazz: KClass<T>): T? = null
}
