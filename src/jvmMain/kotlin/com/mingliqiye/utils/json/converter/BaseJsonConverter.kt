package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import kotlin.reflect.KClass

actual interface BaseJsonConverter<T : Any> {
    @Throws(exceptionClasses = [Exception::class])
    actual fun convert(obj: T?, jsonWriter: BaseJsonWriter, annotationGetter: AnnotationGetter)

    @Throws(exceptionClasses = [Exception::class])
    actual fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): T?

    @Throws(exceptionClasses = [Exception::class])
    actual fun getType(): JsonTypeReference<T>

    @Throws(exceptionClasses = [Exception::class])
    actual fun getClazz(): KClass<T>

    @Throws(exceptionClasses = [Exception::class])
    fun getJavaClass(): Class<T> = getClazz().java
}
