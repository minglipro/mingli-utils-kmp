@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mingliqiye.utils.random

import platform.posix.arc4random

internal actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)

    val result = ByteArray(size)
    var offset = 0x0
    while (offset < size) {
        val value = arc4random()
        var shift = 0x0
        while (shift < 0x20 && offset < size) {
            result[offset] = (value shr shift).toByte()
            offset += 0x1
            shift += 0x8
        }
    }
    return result
}
