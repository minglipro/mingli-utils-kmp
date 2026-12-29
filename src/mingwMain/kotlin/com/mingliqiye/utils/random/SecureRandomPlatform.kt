@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mingliqiye.utils.random

import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.windows.BCRYPT_USE_SYSTEM_PREFERRED_RNG
import platform.windows.BCryptGenRandom

internal actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)

    val buffer = ByteArray(size)
    val status =
        buffer.usePinned { pinned ->
            BCryptGenRandom(
                null,
                pinned.addressOf(0).reinterpret<UByteVar>(),
                size.toUInt(),
                BCRYPT_USE_SYSTEM_PREFERRED_RNG.toUInt(),
            )
        }
    check(status == 0x0) {
        "BCryptGenRandom 失败，NTSTATUS=0x${status.toUInt().toString(0x10).padStart(0x8, '0')}"
    }
    return buffer
}
