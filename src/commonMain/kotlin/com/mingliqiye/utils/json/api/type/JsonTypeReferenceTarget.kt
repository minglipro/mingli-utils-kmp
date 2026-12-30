package com.mingliqiye.utils.json.api.type

import kotlin.reflect.KType

expect interface JsonTypeReferenceTarget {
    val type: KType
}

expect interface JsonTypeReferenceCompanionTarget {

    /**
     * 根据 KType 创建类型引用
     *
     * @param type 目标类型
     * @param T 目标类型
     * @return 类型引用实例
     */
    fun <T> of(type: KType): JsonTypeReference<T>
}
