package com.mingliqiye.utils.json.converter

import kotlin.reflect.KClass

actual interface AnnotationGetter {
    actual fun <T : Annotation> getAnnotation(clazz: KClass<T>): T?

    /** 根据 java.lang.Class 获取注解（JVM 平台便捷方法） */
    fun <T : Annotation> getAnnotation(clazz: Class<T>): T? = getAnnotation(clazz.kotlin)

    actual companion object : EmptyAnnotationGetter()
}
