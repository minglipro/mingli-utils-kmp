package com.mingliqiye.utils.json.api.type

import kotlin.reflect.KType

actual interface JsonTypeReferenceCompanionTarget {
    actual fun <T> of(type: KType): JsonTypeReference<T>
}
