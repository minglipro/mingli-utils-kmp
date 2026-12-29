/*
 * Copyright 2026 mingliqiye
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ProjectName mingli-utils
 * ModuleName mingli-utils.main
 * CurrentFile ByteCodec.kt
 * LastUpdate 2026-12-26 03:00:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.bytes

import com.mingliqiye.utils.uuid.UUID
import kotlinx.io.Buffer
import kotlinx.io.IOException
import kotlinx.io.readByteArray
import kotlinx.io.readIntLe
import kotlinx.io.readLongLe
import kotlinx.io.readShortLe
import kotlinx.io.writeIntLe
import kotlinx.io.writeLongLe
import kotlinx.io.writeShortLe

/**
 * 跨平台字节编解码工具（commonMain，全部目标可用）。
 *
 * 固定宽度整数、LEB128 变长整数与字符串/标志/UUID 的编码基于 `kotlinx-io` 的 [Buffer] 与纯 Kotlin 实现，
 * 不依赖 `java.nio.ByteBuffer`、`java.nio.ByteOrder`、`java.nio.charset.Charset`：
 * - 多字节整数显式使用 [Endianness]（默认大端）；
 * - 字符串统一使用 UTF-8；需要其他字符集时请使用本包的 [Charset] 自行编解码后在字节层调用；
 * - 变长整数为无符号 LEB128（与既有 `ByteBufferUtils`/`StreamUtils` 字节格式一致），负数按补码视为无符号数；
 * - 错误统一抛 `kotlinx.io.IOException`（JVM 上即 `java.io.IOException` 的 typealias）。
 *
 * 流式读写请直接使用 `kotlinx.io` 的 `Source`/`Sink`；`com.mingliqiye.utils.buffer.ByteBuffer`
 * 以 `kotlinx.io.Buffer` 为底层，提供带字节序的类型化读写。
 */
object ByteCodec {
    /** `Byte` 的无符号 LEB128 最大字节数。 */
    const val MAX_VAR_BYTE_BYTES: Int = 0x2

    /** `Short` 的无符号 LEB128 最大字节数。 */
    const val MAX_VAR_SHORT_BYTES: Int = 0x3

    /** `Int` 的无符号 LEB128 最大字节数。 */
    const val MAX_VAR_INT_BYTES: Int = 0x5

    /** `Long` 的无符号 LEB128 最大字节数。 */
    const val MAX_VAR_LONG_BYTES: Int = 0xa

    /**
     * 变长整数解码结果。
     *
     * @property value 解码得到的 Long 值（按 64 位补码解释）
     * @property nextOffset 下一个待读取字节的索引（`offset + 已消费字节数`）
     */
    data class DecodedVarNumber(val value: Long, val nextOffset: Int)

    // -------------------------------------------------------------------------
    // 固定宽度整数（ByteArray）
    // -------------------------------------------------------------------------

    /**
     * 从 [bytes] 的 [offset] 处按 [endianness] 读取 2 字节短整数。
     *
     * @throws IllegalArgumentException 剩余字节不足 2 字节时抛出
     */
    fun readShort(bytes: ByteArray, offset: Int = 0x0, endianness: Endianness = Endianness.BIG_ENDIAN): Short {
        requireReadable(bytes, offset, 0x2)
        val buffer = Buffer().apply { write(bytes, offset, offset + 0x2) }
        return if (endianness == Endianness.BIG_ENDIAN) buffer.readShort() else buffer.readShortLe()
    }

    /** 从 [bytes] 的 [offset] 处按 [endianness] 读取 2 字节无符号短整数。 */
    fun readUShort(bytes: ByteArray, offset: Int = 0x0, endianness: Endianness = Endianness.BIG_ENDIAN): UShort =
        readShort(bytes, offset, endianness).toUShort()

    /** 从 [bytes] 的 [offset] 处按 [endianness] 读取 4 字节整数。 */
    fun readInt(bytes: ByteArray, offset: Int = 0x0, endianness: Endianness = Endianness.BIG_ENDIAN): Int {
        requireReadable(bytes, offset, 0x4)
        val buffer = Buffer().apply { write(bytes, offset, offset + 0x4) }
        return if (endianness == Endianness.BIG_ENDIAN) buffer.readInt() else buffer.readIntLe()
    }

    /** 从 [bytes] 的 [offset] 处按 [endianness] 读取 4 字节无符号整数。 */
    fun readUInt(bytes: ByteArray, offset: Int = 0x0, endianness: Endianness = Endianness.BIG_ENDIAN): UInt =
        readInt(bytes, offset, endianness).toUInt()

    /** 从 [bytes] 的 [offset] 处按 [endianness] 读取 8 字节长整数。 */
    fun readLong(bytes: ByteArray, offset: Int = 0x0, endianness: Endianness = Endianness.BIG_ENDIAN): Long {
        requireReadable(bytes, offset, 0x8)
        val buffer = Buffer().apply { write(bytes, offset, offset + 0x8) }
        return if (endianness == Endianness.BIG_ENDIAN) buffer.readLong() else buffer.readLongLe()
    }

    /** 从 [bytes] 的 [offset] 处按 [endianness] 读取 8 字节无符号长整数。 */
    fun readULong(bytes: ByteArray, offset: Int = 0x0, endianness: Endianness = Endianness.BIG_ENDIAN): ULong =
        readLong(bytes, offset, endianness).toULong()

    /** 按 [endianness] 把 2 字节短整数编码为字节数组。 */
    fun writeShort(value: Short, endianness: Endianness = Endianness.BIG_ENDIAN): ByteArray {
        val buffer = Buffer()
        if (endianness == Endianness.BIG_ENDIAN) buffer.writeShort(value) else buffer.writeShortLe(value)
        return buffer.readByteArray()
    }

    /** 按 [endianness] 把 2 字节无符号短整数编码为字节数组。 */
    fun writeUShort(value: UShort, endianness: Endianness = Endianness.BIG_ENDIAN): ByteArray =
        writeShort(value.toShort(), endianness)

    /** 按 [endianness] 把 4 字节整数编码为字节数组。 */
    fun writeInt(value: Int, endianness: Endianness = Endianness.BIG_ENDIAN): ByteArray {
        val buffer = Buffer()
        if (endianness == Endianness.BIG_ENDIAN) buffer.writeInt(value) else buffer.writeIntLe(value)
        return buffer.readByteArray()
    }

    /** 按 [endianness] 把 4 字节无符号整数编码为字节数组。 */
    fun writeUInt(value: UInt, endianness: Endianness = Endianness.BIG_ENDIAN): ByteArray =
        writeInt(value.toInt(), endianness)

    /** 按 [endianness] 把 8 字节长整数编码为字节数组。 */
    fun writeLong(value: Long, endianness: Endianness = Endianness.BIG_ENDIAN): ByteArray {
        val buffer = Buffer()
        if (endianness == Endianness.BIG_ENDIAN) buffer.writeLong(value) else buffer.writeLongLe(value)
        return buffer.readByteArray()
    }

    /** 按 [endianness] 把 8 字节无符号长整数编码为字节数组。 */
    fun writeULong(value: ULong, endianness: Endianness = Endianness.BIG_ENDIAN): ByteArray =
        writeLong(value.toLong(), endianness)

    // -------------------------------------------------------------------------
    // 字符串、标志、UUID
    // -------------------------------------------------------------------------

    /** 将字符串按 UTF-8 编码为字节数组。 */
    fun encodeString(value: String): ByteArray = value.encodeToByteArray()

    /**
     * 将 [bytes] 的 `[offset, offset + length)` 区间按 UTF-8 解码为字符串。
     *
     * @throws IllegalArgumentException 区间越界时抛出
     */
    fun decodeString(bytes: ByteArray, offset: Int = 0x0, length: Int = bytes.size - offset): String {
        require(offset >= 0x0 && length >= 0x0 && offset <= bytes.size - length) {
            "解码字符串区间非法：offset=$offset, length=$length, size=${bytes.size}"
        }
        return bytes.decodeToString(offset, offset + length)
    }

    /**
     * 从 [bytes] 的 [offset] 处读取 1 字节位标志。
     *
     * @throws IllegalArgumentException offset 越界时抛出
     */
    fun readFlag(bytes: ByteArray, offset: Int = 0x0): ByteFlags {
        require(offset in bytes.indices) { "读取 ByteFlags 需要 1 字节，实际 offset=$offset, size=${bytes.size}" }
        return ByteFlags(bytes[offset])
    }

    /** 把 [flags] 编码为 1 字节数组（bit0 为最低位）。 */
    fun writeFlag(flags: ByteFlags): ByteArray = byteArrayOf(flags.toByte())

    /**
     * 从 [bytes] 的 [offset] 处读取原始 16 字节 UUID（与 `UUID.toByteArray()` 顺序一致，不受字节序影响）。
     *
     * @throws IllegalArgumentException 剩余字节不足 16 字节时抛出
     */
    fun readUUID(bytes: ByteArray, offset: Int = 0x0): UUID {
        require(offset >= 0x0 && 0x10 <= bytes.size - offset) {
            "读取 UUID 需要 16 字节，实际 offset=$offset, size=${bytes.size}"
        }
        return UUID.fromByteArray(bytes.copyOfRange(offset, offset + 0x10))
    }

    /** 把项目 [UUID] 编码为原始 16 字节数组（与 `UUID.toByteArray()` 一致）。 */
    fun writeUUID(uuid: UUID): ByteArray = uuid.toByteArray()

    // -------------------------------------------------------------------------
    // 无符号 LEB128 变长整数
    // -------------------------------------------------------------------------

    /**
     * 将 [value] 按无符号 LEB128 编码为字节数组（1~10 字节）。
     *
     * @param value 要编码的 Long（按 64 位补码视为无符号数，负数可正确还原）
     * @param maxBytes 允许的最大字节数；编码结果超过该值时抛 `IOException("VarNumber is too big")`
     * @throws IOException 编码长度超过 [maxBytes] 时抛出
     */
    fun encodeVarNumber(value: Long, maxBytes: Int = MAX_VAR_LONG_BYTES): ByteArray {
        var current = value
        var required = 0x1
        while ((current ushr 0x7) != 0x0L) {
            required++
            current = current ushr 0x7
        }
        if (required > maxBytes) {
            throw IOException("VarNumber is too big")
        }
        val buffer = Buffer()
        current = value
        repeat(required - 0x1) {
            buffer.writeByte(((current and 0x7FL) or 0x80L).toByte())
            current = current ushr 0x7
        }
        buffer.writeByte(current.toByte())
        return buffer.readByteArray()
    }

    /** 将 Long 按无符号 LEB128 编码（最多 10 字节）。 */
    fun encodeVarLong(value: Long): ByteArray = encodeVarNumber(value, MAX_VAR_LONG_BYTES)

    /** 将 Int 按 32 位无符号 LEB128 编码（最多 5 字节，负数按补码还原）。 */
    fun encodeVarInt(value: Int): ByteArray = encodeVarNumber(value.toLong() and 0xFFFFFFFFL, MAX_VAR_INT_BYTES)

    /** 将 Short 按 16 位无符号 LEB128 编码（最多 3 字节）。 */
    fun encodeVarShort(value: Short): ByteArray = encodeVarNumber(value.toLong() and 0xFFFFL, MAX_VAR_SHORT_BYTES)

    /** 将 Byte 按 8 位无符号 LEB128 编码（最多 2 字节）。 */
    fun encodeVarByte(value: Byte): ByteArray = encodeVarNumber(value.toLong() and 0xFFL, MAX_VAR_BYTE_BYTES)

    /** 将 UByte 按 LEB128 编码（最多 2 字节）。 */
    fun encodeVarUByte(value: UByte): ByteArray = encodeVarNumber(value.toLong(), MAX_VAR_BYTE_BYTES)

    /** 将 UShort 按 LEB128 编码（最多 3 字节）。 */
    fun encodeVarUShort(value: UShort): ByteArray = encodeVarNumber(value.toLong(), MAX_VAR_SHORT_BYTES)

    /** 将 UInt 按 LEB128 编码（最多 5 字节）。 */
    fun encodeVarUInt(value: UInt): ByteArray = encodeVarNumber(value.toLong(), MAX_VAR_INT_BYTES)

    /** 将 ULong 按 LEB128 编码（最多 10 字节）。 */
    fun encodeVarULong(value: ULong): ByteArray = encodeVarNumber(value.toLong(), MAX_VAR_LONG_BYTES)

    /**
     * 从 [bytes] 的 [offset] 处读取一个无符号 LEB128 变长整数。
     *
     * 与 JVM `StreamUtils.readVarNumber` / `ByteBufferUtils.readVarLong` 的校验规则一致：
     * 最多读取 `min(maxBytes, 10)` 字节；第 10 个字节仅允许承载最高 1 位。
     *
     * @param bytes 源字节数组
     * @param offset 起始偏移，默认 0
     * @param maxBytes 最大允许字节数，默认 10
     * @return 解码值与下一字节偏移
     * @throws IOException 编码超过长度限制、编码非法或到达字节数组末尾时抛出
     */
    fun readVarNumber(bytes: ByteArray, offset: Int = 0x0, maxBytes: Int = MAX_VAR_LONG_BYTES): DecodedVarNumber {
        require(offset >= 0x0) { "offset 不能为负数: $offset" }
        var numRead = 0x0
        var result = 0x0L
        var index = offset
        while (true) {
            if (numRead >= maxBytes || numRead >= MAX_VAR_LONG_BYTES) {
                throw IOException("VarNumber is too big")
            }
            if (index >= bytes.size) {
                throw IOException("Reached end of stream")
            }
            val byte = bytes[index++].toInt() and 0xFF
            val payload = byte and 0x7F
            if (numRead == MAX_VAR_LONG_BYTES - 0x1 && payload > 0x1) {
                throw IOException("VarNumber is too big")
            }
            result = result or (payload.toLong() shl (0x7 * numRead))
            numRead++
            if (byte and 0x80 == 0x0) {
                return DecodedVarNumber(result, index)
            }
        }
    }

    /** 读取一个变长长整数（最多 10 字节）。 */
    fun readVarLong(bytes: ByteArray, offset: Int = 0x0): DecodedVarNumber =
        readVarNumber(bytes, offset, MAX_VAR_LONG_BYTES)

    /** 读取一个变长长整数并只返回解码值（最多 10 字节）。 */
    fun decodeVarLong(bytes: ByteArray, offset: Int = 0x0, maxBytes: Int = MAX_VAR_LONG_BYTES): Long =
        readVarNumber(bytes, offset, maxBytes).value

    /** 读取一个变长整数（最多 5 字节，按 32 位补码解释）。 */
    fun readVarInt(bytes: ByteArray, offset: Int = 0x0): DecodedVarNumber {
        val decoded = readVarNumber(bytes, offset, MAX_VAR_INT_BYTES)
        if (decoded.value > 0xFFFFFFFFL) {
            throw IOException("VarNumber is too big")
        }
        return DecodedVarNumber(decoded.value.toInt().toLong(), decoded.nextOffset)
    }

    /** 读取一个变长短整数（最多 3 字节，按 16 位补码解释）。 */
    fun readVarShort(bytes: ByteArray, offset: Int = 0x0): DecodedVarNumber {
        val decoded = readVarNumber(bytes, offset, MAX_VAR_SHORT_BYTES)
        if (decoded.value > 0xFFFFL) {
            throw IOException("VarNumber is too big")
        }
        return DecodedVarNumber(decoded.value.toShort().toLong(), decoded.nextOffset)
    }

    private fun requireReadable(bytes: ByteArray, offset: Int, byteCount: Int) {
        require(offset >= 0x0 && byteCount <= bytes.size - offset) {
            "读取 $byteCount 字节需要 offset + $byteCount <= size，实际 offset=$offset, size=${bytes.size}"
        }
    }
}
