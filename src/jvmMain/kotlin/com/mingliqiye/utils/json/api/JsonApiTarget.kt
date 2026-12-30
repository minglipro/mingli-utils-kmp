package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.type.JsonTypeReference

actual interface JsonApiTarget {
    actual fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T
    actual fun <T> parse(json: String, type: JsonTypeReference<T>): T
    fun <T : Any> parse(json: String, clazz: Class<T>): T = parse(json, JsonTypeReference.of(clazz))
}
