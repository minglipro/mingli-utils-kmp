package com.mingliqiye.utils.random

import kotlin.random.Random

/**
 * 多平台的密码学安全随机数生成器，继承 Kotlin 的 [Random] API。
 *
 * 平台熵源：
 * - JVM：`java.security.SecureRandom`
 * - JS：Web Crypto `crypto.getRandomValues`，Node 缺少 Web Crypto 时使用 `node:crypto.randomFillSync`
 * - WasmJs：Web Crypto `crypto.getRandomValues`
 * - WasmWasi：WASI `random_get`
 * - Apple / Android Native：`arc4random`
 * - Linux：`/dev/urandom`
 * - Windows：CNG `BCryptGenRandom`
 *
 * 既可以创建实例使用，也可以通过伴生对象静态调用：`SecureRandom.nextBytes(0x10)`。
 * Kotlin 侧可通过 [secureRandom] 获取 [Random] 引用；JVM 上额外提供 `javaRandom` 扩展
 * 以获取底层的 `java.security.SecureRandom`。
 */
open class SecureRandom : Random() {

    override fun nextBits(bitCount: Int): Int = nextSecureBits(bitCount)

    override fun nextBytes(array: ByteArray, fromIndex: Int, toIndex: Int): ByteArray =
        fillSecureBytes(array, fromIndex, toIndex)

    override fun nextBytes(size: Int): ByteArray = secureRandomBytesChecked(size)

    /**
     * 生成 [numBytes] 字节的种子数据，与 [nextBytes] 使用相同的平台安全随机源。
     */
    fun generateSeed(numBytes: Int): ByteArray = secureRandomBytesChecked(numBytes)

    companion object : Random() {

        /**
         * 当前平台的 Kotlin [Random] 引用；与伴生对象共享同一安全随机源。
         */
        val secureRandom: Random
            get() = this

        override fun nextBits(bitCount: Int): Int = nextSecureBits(bitCount)

        override fun nextBytes(array: ByteArray, fromIndex: Int, toIndex: Int): ByteArray =
            fillSecureBytes(array, fromIndex, toIndex)

        override fun nextBytes(size: Int): ByteArray = secureRandomBytesChecked(size)

        /**
         * 生成 [numBytes] 字节的种子数据。
         */
        fun generateSeed(numBytes: Int): ByteArray = secureRandomBytesChecked(numBytes)
    }
}

/**
 * 使用当前平台的密码学安全随机源生成 [size] 字节数据。
 */
internal expect fun secureRandomBytes(size: Int): ByteArray

private fun secureRandomBytesChecked(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)
    return secureRandomBytes(size)
}

private fun nextSecureBits(bitCount: Int): Int {
    require(bitCount in 0x0..0x20) { "bitCount 必须在 0..32 范围内: $bitCount" }
    if (bitCount == 0x0) return 0x0
    val bytes = secureRandomBytes(0x4)
    val value =
        ((bytes[0x0].toInt() and 0xFF) shl 0x18) or
            ((bytes[0x1].toInt() and 0xFF) shl 0x10) or
            ((bytes[0x2].toInt() and 0xFF) shl 0x8) or
            (bytes[0x3].toInt() and 0xFF)
    return if (bitCount == 0x20) value else value ushr (0x20 - bitCount)
}

private fun fillSecureBytes(array: ByteArray, fromIndex: Int, toIndex: Int): ByteArray {
    require(fromIndex in 0x0..array.size && toIndex in 0x0..array.size) {
        "fromIndex ($fromIndex) or toIndex ($toIndex) 超出范围: 0..${array.size}"
    }
    require(fromIndex <= toIndex) {
        "fromIndex ($fromIndex) 不能大于 toIndex ($toIndex)"
    }
    val length = toIndex - fromIndex
    if (length > 0x0) {
        secureRandomBytes(length).copyInto(array, fromIndex)
    }
    return array
}

object SystemSecureRandom : SecureRandom()
