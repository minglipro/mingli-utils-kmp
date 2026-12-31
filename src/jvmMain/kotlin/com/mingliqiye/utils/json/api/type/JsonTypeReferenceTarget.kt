package com.mingliqiye.utils.json.api.type

import com.mingliqiye.utils.json.api.type.JsonTypeReference.Companion.toJavaType
import java.lang.reflect.Type
import kotlin.reflect.KType

actual interface JsonTypeReferenceTarget {

    actual val type: KType

    /**
     * 获取当前类型的 java.lang.reflect.Type 表示（JVM 平台扩展）。
     *
     * 供 Jackson、Gson、Fastjson 等 JVM JSON 库使用。
     *
     * @return 对应的 java.lang.reflect.Type
     */
    fun javaType(): Type = type.toJavaType()
}

internal actual fun describeKType(type: KType): String = type.toString()
