package com.mingliqiye.utils.hash.internal

internal interface Digest {
    fun update(data: ByteArray, offset: Int, length: Int)

    fun finish(): ByteArray
}

internal expect fun createPlatformDigest(algorithm: String): Digest?

internal fun createDigest(algorithm: String): Digest = createPlatformDigest(algorithm) ?: createKotlinDigest(algorithm)
