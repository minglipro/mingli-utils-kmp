package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import kotlin.reflect.KClass

actual interface BaseJsonConverter<T : Any> {
    actual fun convert(obj: T?, jsonWriter: BaseJsonWriter, annotationGetter: AnnotationGetter)

    actual fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): T?

    actual fun getType(): JsonTypeReference<T>

    actual fun getClazz(): KClass<T>
}
