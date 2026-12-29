@file:OptIn(
    kotlin.wasm.ExperimentalWasmInterop::class,
    kotlin.wasm.unsafe.UnsafeWasmMemoryApi::class,
)

package com.mingliqiye.utils.random

import kotlin.wasm.WasmImport
import kotlin.wasm.unsafe.withScopedMemoryAllocator

@WasmImport("wasi_snapshot_preview1", "random_get")
private external fun wasiRandomGet(address: Int, size: Int): Int

internal actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)

    val result = ByteArray(size)
    withScopedMemoryAllocator { allocator ->
        var memory = allocator.allocate(size)
        val code = wasiRandomGet(memory.address.toInt(), size)
        if (code != 0x0) {
            throw IllegalStateException("WASI random_get 失败，错误码=0x${code.toUInt().toString(0x10)}")
        }
        for (index in result.indices) {
            result[index] = memory.loadByte()
            memory += 0x1
        }
    }
    return result
}
