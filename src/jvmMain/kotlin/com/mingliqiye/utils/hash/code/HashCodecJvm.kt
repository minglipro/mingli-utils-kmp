@file:JvmName("HashCodecJvm")

package com.mingliqiye.utils.hash.code

import com.mingliqiye.utils.hash.internal.constantTimeEquals
import com.mingliqiye.utils.hash.internal.decodeHex
import com.mingliqiye.utils.hash.internal.encodeHex
import kotlinx.io.asSource
import kotlinx.io.buffered
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.nio.charset.Charset as JavaCharset
import java.nio.file.Path as JavaPath

/** 计算 Java [InputStream] 剩余内容的哈希值；不关闭输入流。 */
fun HashCodec.hash(input: InputStream): ByteArray = hash(input.asSource().buffered())

/** 使用 Java 字符集计算字符串的哈希值。 */
fun HashCodec.hash(string: String, charset: JavaCharset): ByteArray = hash(string.toByteArray(charset))

/** 计算 Java 文件内容的哈希值。 */
fun HashCodec.hash(file: File): ByteArray = file.inputStream().use { hash(it) }

/** 计算 Java NIO 路径指向文件内容的哈希值。 */
fun HashCodec.hash(path: JavaPath): ByteArray = Files.newInputStream(path).use { hash(it) }

/** 计算 Java [InputStream] 剩余内容的哈希值并返回小写十六进制字符串。 */
fun HashCodec.hashHex(input: InputStream): String = encodeHex(hash(input))

/** 使用 Java 字符集计算字符串的哈希值并返回小写十六进制字符串。 */
fun HashCodec.hashHex(string: String, charset: JavaCharset): String = encodeHex(hash(string.toByteArray(charset)))

/** 计算 Java 文件内容的哈希值并返回小写十六进制字符串。 */
fun HashCodec.hashHex(file: File): String = encodeHex(hash(file))

/** 计算 Java NIO 路径指向文件内容的哈希值并返回小写十六进制字符串。 */
fun HashCodec.hashHex(path: JavaPath): String = encodeHex(hash(path))

/** 校验 Java [InputStream] 内容的哈希值。 */
fun HashCodec.verifyHash(input: InputStream, hashed: ByteArray): Boolean = constantTimeEquals(hash(input), hashed)

/** 使用 Java 字符集校验字符串的哈希值。 */
fun HashCodec.verifyHash(string: String, hashed: ByteArray, charset: JavaCharset): Boolean =
    constantTimeEquals(hash(string.toByteArray(charset)), hashed)

/** 使用 Java 字符集校验字符串的十六进制哈希值。 */
fun HashCodec.verifyHash(string: String, hashedHex: String, charset: JavaCharset): Boolean =
    constantTimeEquals(hash(string.toByteArray(charset)), decodeHex(hashedHex))

/** 校验 Java 文件内容的哈希值。 */
fun HashCodec.verifyHash(file: File, hashed: ByteArray): Boolean = constantTimeEquals(hash(file), hashed)

/** 校验 Java NIO 路径指向文件内容的哈希值。 */
fun HashCodec.verifyHash(path: JavaPath, hashed: ByteArray): Boolean = constantTimeEquals(hash(path), hashed)
