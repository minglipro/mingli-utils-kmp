package com.mingliqiye.utils.bytes

import com.mingliqiye.utils.uuid.UUID
import kotlinx.io.IOException

/** 从字节数组按指定字节序读取 [Short]。 */
fun readShort(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN, offset: Int = 0x0): Short =
    ByteCodec.readShort(bytes, offset, byteOrder)

/** 从字节数组按指定字节序读取 [UShort]。 */
fun readUShort(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN, offset: Int = 0x0): UShort =
    ByteCodec.readUShort(bytes, offset, byteOrder)

/** 从字节数组按指定字节序读取 [Int]。 */
fun readInt(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN, offset: Int = 0x0): Int =
    ByteCodec.readInt(bytes, offset, byteOrder)

/** 从字节数组按指定字节序读取 [UInt]。 */
fun readUInt(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN, offset: Int = 0x0): UInt =
    ByteCodec.readUInt(bytes, offset, byteOrder)

/** 从字节数组按指定字节序读取 [Long]。 */
fun readLong(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN, offset: Int = 0x0): Long =
    ByteCodec.readLong(bytes, offset, byteOrder)

/** 从字节数组按指定字节序读取 [ULong]。 */
fun readULong(bytes: ByteArray, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN, offset: Int = 0x0): ULong =
    ByteCodec.readULong(bytes, offset, byteOrder)

/** 将 [Short] 按指定字节序编码为 2 字节数组。 */
fun writeShort(value: Short, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray =
    ByteCodec.writeShort(value, byteOrder)

/** 将 [UShort] 按指定字节序编码为 2 字节数组。 */
fun writeUShort(value: UShort, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray =
    ByteCodec.writeUShort(value, byteOrder)

/** 将 [Int] 按指定字节序编码为 4 字节数组。 */
fun writeInt(value: Int, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray = ByteCodec.writeInt(value, byteOrder)

/** 将 [UInt] 按指定字节序编码为 4 字节数组。 */
fun writeUInt(value: UInt, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray =
    ByteCodec.writeUInt(value, byteOrder)

/** 将 [Long] 按指定字节序编码为 8 字节数组。 */
fun writeLong(value: Long, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray =
    ByteCodec.writeLong(value, byteOrder)

/** 将 [ULong] 按指定字节序编码为 8 字节数组。 */
fun writeULong(value: ULong, byteOrder: ByteOrder = ByteOrder.BIG_ENDIAN): ByteArray =
    ByteCodec.writeULong(value, byteOrder)

/** 将 [Byte] 按 8 位无符号 LEB128 编码。 */
fun Byte.toVarByteArray(): ByteArray = ByteCodec.encodeVarByte(this)

/** 将 [UByte] 按无符号 LEB128 编码。 */
fun UByte.toVarByteArray(): ByteArray = ByteCodec.encodeVarUByte(this)

/** 将 [Short] 按 16 位无符号 LEB128 编码。 */
fun Short.toVarByteArray(): ByteArray = ByteCodec.encodeVarShort(this)

/** 将 [UShort] 按无符号 LEB128 编码。 */
fun UShort.toVarByteArray(): ByteArray = ByteCodec.encodeVarUShort(this)

/** 将 [Int] 按 32 位无符号 LEB128 编码。 */
fun Int.toVarByteArray(): ByteArray = ByteCodec.encodeVarInt(this)

/** 将 [UInt] 按无符号 LEB128 编码。 */
fun UInt.toVarByteArray(): ByteArray = ByteCodec.encodeVarUInt(this)

/** 将 [Long] 按无符号 LEB128 编码。 */
fun Long.toVarByteArray(): ByteArray = ByteCodec.encodeVarLong(this)

/** 将 [ULong] 按无符号 LEB128 编码。 */
fun ULong.toVarByteArray(): ByteArray = ByteCodec.encodeVarULong(this)

/**
 * 从逐字节读取回调中解码无符号 LEB128 VarLong。
 *
 * @param size 最大允许读取的字节数
 * @param read 读取下一个字节的回调
 * @throws IOException 编码超过长度限制或第 10 字节载荷超过 1 位时抛出
 */
fun readVarLong(size: Int = ByteCodec.MAX_VAR_LONG_BYTES, read: () -> Byte): Long {
    var numRead = 0x0
    var result = 0x0L
    while (true) {
        if (numRead >= size || numRead >= ByteCodec.MAX_VAR_LONG_BYTES) {
            throw IOException("VarNumber is too big")
        }
        val byte = read().toInt() and 0xFF
        val payload = byte and 0x7F
        if (numRead == ByteCodec.MAX_VAR_LONG_BYTES - 0x1 && payload > 0x1) {
            throw IOException("VarNumber is too big")
        }
        result = result or (payload.toLong() shl (0x7 * numRead))
        numRead++
        if (byte and 0x80 == 0x0) {
            return result
        }
    }
}

/** 从逐字节读取回调中解码 8 位 VarByte。 */
fun readVarByte(read: () -> Byte): Byte {
    val value = readVarLong(ByteCodec.MAX_VAR_BYTE_BYTES, read)
    if (value > 0xFFL) {
        throw IOException("VarNumber is too big")
    }
    return value.toByte()
}

/** 从逐字节读取回调中解码 VarUByte。 */
fun readVarUByte(read: () -> Byte): UByte = readVarByte(read).toUByte()

/** 从逐字节读取回调中解码 16 位 VarShort。 */
fun readVarShort(read: () -> Byte): Short {
    val value = readVarLong(ByteCodec.MAX_VAR_SHORT_BYTES, read)
    if (value > 0xFFFFL) {
        throw IOException("VarNumber is too big")
    }
    return value.toShort()
}

/** 从逐字节读取回调中解码 VarUShort。 */
fun readVarUShort(read: () -> Byte): UShort = readVarShort(read).toUShort()

/** 从逐字节读取回调中解码 32 位 VarInt。 */
fun readVarInt(read: () -> Byte): Int {
    val value = readVarLong(ByteCodec.MAX_VAR_INT_BYTES, read)
    if (value > 0xFFFFFFFFL) {
        throw IOException("VarNumber is too big")
    }
    return value.toInt()
}

/** 从逐字节读取回调中解码 VarUInt。 */
fun readVarUInt(read: () -> Byte): UInt = readVarInt(read).toUInt()

/** 从逐字节读取回调中解码 VarULong。 */
fun readVarULong(read: () -> Byte): ULong = readVarLong(ByteCodec.MAX_VAR_LONG_BYTES, read).toULong()

/** 将字符串编码为 `[varint 字节长度] + [字符集字节]`。 */
fun writeString(string: String, charset: Charset = Charsets.UTF_8): ByteArray {
    val content = charset.encode(string)
    return content.size.toVarByteArray() + content
}

/** 从逐字节读取回调中读取带 varint 长度前缀的字符串。 */
fun readString(read: () -> Byte, readBytes: (ByteArray) -> Unit, charset: Charset = Charsets.UTF_8): String {
    val length = readVarInt(read)
    require(length >= 0x0) { "非法的字符串长度: $length" }
    if (length == 0x0) {
        return ""
    }
    val bytes = ByteArray(length)
    readBytes(bytes)
    return charset.decode(bytes)
}

/** 从字节数组读取 1 字节 [ByteFlags]。 */
fun readFlag(bytes: ByteArray, offset: Int = 0x0): ByteFlags = ByteCodec.readFlag(bytes, offset)

/** 将 [ByteFlags] 编码为 1 字节数组。 */
fun writeFlag(flags: ByteFlags): ByteArray = ByteCodec.writeFlag(flags)

/** 从字节数组读取原始 16 字节项目 UUID。 */
fun readUUID(bytes: ByteArray, offset: Int = 0x0): UUID = ByteCodec.readUUID(bytes, offset)

/** 将项目 [UUID] 编码为原始 16 字节数组。 */
fun writeUUID(uuid: UUID): ByteArray = ByteCodec.writeUUID(uuid)
