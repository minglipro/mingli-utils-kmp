package com.mingliqiye.utils.random

import java.security.SecureRandom as JavaSecureRandom

private val platformSecureRandom: JavaSecureRandom by lazy { JavaSecureRandom() }

internal actual fun secureRandomBytes(size: Int): ByteArray = ByteArray(size).also(platformSecureRandom::nextBytes)

/**
 * 底层 JVM `java.security.SecureRandom` 引用。
 *
 * 与 [SecureRandom] 的 Kotlin API 共享同一个安全随机源。
 */
val SecureRandom.javaRandom: JavaSecureRandom
    get() = platformSecureRandom

/**
 * 伴生对象的底层 JVM `java.security.SecureRandom` 引用。
 */
val SecureRandom.Companion.javaRandom: JavaSecureRandom
    get() = platformSecureRandom
