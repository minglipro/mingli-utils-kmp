@file:JvmName("ByteOrderJvm")

package com.mingliqiye.utils.bytes

import java.nio.ByteOrder as JByteOrder

/** 将库内字节序转换为 Java 字节序。 */
fun ByteOrder.toJavaByteOrder(): JByteOrder = when (this) {
    Endianness.BIG_ENDIAN -> JByteOrder.BIG_ENDIAN
    Endianness.LITTLE_ENDIAN -> JByteOrder.LITTLE_ENDIAN
}

/** 将 Java 字节序转换为库内字节序。 */
fun JByteOrder.toKotlinByteOrder(): ByteOrder = when (this) {
    JByteOrder.BIG_ENDIAN -> ByteOrder.BIG_ENDIAN
    JByteOrder.LITTLE_ENDIAN -> ByteOrder.LITTLE_ENDIAN
    else -> throw IllegalArgumentException("不支持的 ByteOrder: $this")
}
