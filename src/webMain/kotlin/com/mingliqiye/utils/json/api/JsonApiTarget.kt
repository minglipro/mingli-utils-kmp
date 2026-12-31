package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.type.JsonTypeReference

actual interface JsonApiTarget {
    actual fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T
    actual fun <T> parse(json: String, type: JsonTypeReference<T>): T
}
