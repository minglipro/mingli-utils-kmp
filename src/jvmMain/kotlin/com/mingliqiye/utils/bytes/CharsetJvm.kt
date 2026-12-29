package com.mingliqiye.utils.bytes

import java.nio.charset.Charset as JCharset

/** 将库内字符集转换为 Java 字符集。 */
fun Charset.toJavaCharset(): JCharset = JCharset.forName(name)

/**
 * 将 Java 字符集转换为库内字符集。
 *
 * 仅支持库内 [Charset] 已实现的字符集；不支持的字符集抛出 [IllegalArgumentException]。
 */
fun JCharset.toKotlinCharset(): Charset = Charset.forName(name())
