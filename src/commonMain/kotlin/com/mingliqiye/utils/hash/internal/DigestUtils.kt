package com.mingliqiye.utils.hash.internal

internal fun rotateLeft(value: Int, bits: Int): Int =
    if (bits == 0x0) value else (value shl bits) or (value ushr (0x20 - bits))

internal fun rotateRight(value: Int, bits: Int): Int =
    if (bits == 0x0) value else (value ushr bits) or (value shl (0x20 - bits))

internal fun rotateLeft(value: Long, bits: Int): Long =
    if (bits == 0x0) value else (value shl bits) or (value ushr (0x40 - bits))

internal fun rotateRight(value: Long, bits: Int): Long =
    if (bits == 0x0) value else (value ushr bits) or (value shl (0x40 - bits))

internal fun rotateLeft(value: ULong, bits: Int): ULong =
    if (bits == 0x0) value else (value shl bits) or (value shr (0x40 - bits))

internal fun rotateRight(value: ULong, bits: Int): ULong =
    if (bits == 0x0) value else (value shr bits) or (value shl (0x40 - bits))

internal fun readIntBigEndian(data: ByteArray, offset: Int): Int = ((data[offset].toInt() and 0xFF) shl 0x18) or
    ((data[offset + 0x1].toInt() and 0xFF) shl 0x10) or
    ((data[offset + 0x2].toInt() and 0xFF) shl 0x8) or
    (data[offset + 0x3].toInt() and 0xFF)

internal fun readLongBigEndian(data: ByteArray, offset: Int): Long {
    var result = 0x0L
    for (index in 0x0 until 0x8) {
        result = (result shl 0x8) or (data[offset + index].toLong() and 0xFFL)
    }
    return result
}

internal fun writeIntBigEndian(destination: ByteArray, offset: Int, value: Int) {
    destination[offset] = (value ushr 0x18).toByte()
    destination[offset + 0x1] = (value ushr 0x10).toByte()
    destination[offset + 0x2] = (value ushr 0x8).toByte()
    destination[offset + 0x3] = value.toByte()
}

internal fun writeLongBigEndian(destination: ByteArray, offset: Int, value: Long) {
    for (index in 0x0 until 0x8) {
        destination[offset + index] = (value ushr ((0x7 - index) shl 0x3)).toByte()
    }
}

internal fun writeIntLittleEndian(destination: ByteArray, offset: Int, value: Int) {
    destination[offset] = value.toByte()
    destination[offset + 0x1] = (value ushr 0x8).toByte()
    destination[offset + 0x2] = (value ushr 0x10).toByte()
    destination[offset + 0x3] = (value ushr 0x18).toByte()
}

internal fun readIntLittleEndian(data: ByteArray, offset: Int): Int = (data[offset].toInt() and 0xFF) or
    ((data[offset + 0x1].toInt() and 0xFF) shl 0x8) or
    ((data[offset + 0x2].toInt() and 0xFF) shl 0x10) or
    ((data[offset + 0x3].toInt() and 0xFF) shl 0x18)
