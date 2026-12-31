package com.mingliqiye.utils.json.api.type

import kotlin.reflect.KClass
import kotlin.reflect.KType

actual interface JsonTypeReferenceTarget {
    actual val type: KType
}

/**
 * JS 平台没有类全名反射，返回基于简单名的递归描述（如 List<String>）。
 */
internal actual fun describeKType(type: KType): String {
    val classifierName = (type.classifier as? KClass<*>)?.simpleName
        ?: type.classifier?.toString()
        ?: "*"
    val result = if (type.arguments.isEmpty()) {
        classifierName
    } else {
        buildString {
            append(classifierName).append('<')
            append(type.arguments.joinToString(", ") { argument -> argument.type?.let(::describeKType) ?: "*" })
            append('>')
        }
    }
    return if (type.isMarkedNullable) "$result?" else result
}
