package com.mingliqiye.utils.bytes

/**
 * 跨平台字节序类型别名。
 *
 * 与 [Endianness] 完全等价，供旧缓冲区 API 中 `ByteOrder.BIG_ENDIAN` / `ByteOrder.LITTLE_ENDIAN`
 * 的调用方式平滑迁移。
 */
typealias ByteOrder = Endianness
