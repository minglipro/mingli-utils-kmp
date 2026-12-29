@file:OptIn(ExperimentalWasmJsInterop::class)

package com.mingliqiye.utils.random

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

/** Web Crypto `getRandomValues` 单次调用最大字节数（规范上限 65536）。 */
private const val WEB_CRYPTO_MAX_BYTES = 0x10000

private fun cryptoGetRandomValues(size: Int): JsAny = js("globalThis.crypto.getRandomValues(new Int8Array(size))")

private fun getByte(array: JsAny, index: Int): Byte = js("array[index]")

internal actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)

    val result = ByteArray(size)
    var offset = 0x0
    while (offset < size) {
        val remaining = size - offset
        val chunkSize = if (remaining > WEB_CRYPTO_MAX_BYTES) WEB_CRYPTO_MAX_BYTES else remaining
        val chunk = cryptoGetRandomValues(chunkSize)
        for (index in 0x0 until chunkSize) {
            result[offset + index] = getByte(chunk, index)
        }
        offset += chunkSize
    }
    return result
}
