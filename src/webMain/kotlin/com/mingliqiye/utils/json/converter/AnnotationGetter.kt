package com.mingliqiye.utils.json.converter

import kotlin.reflect.KClass

actual interface AnnotationGetter {
    actual fun <T : Annotation> getAnnotation(clazz: KClass<T>): T?

    actual companion object : EmptyAnnotationGetter()
}
