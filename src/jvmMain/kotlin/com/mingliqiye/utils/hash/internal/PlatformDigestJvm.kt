package com.mingliqiye.utils.hash.internal

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

private class JvmDigest(private val digest: MessageDigest) : Digest {
    override fun update(data: ByteArray, offset: Int, length: Int) {
        digest.update(data, offset, length)
    }

    override fun finish(): ByteArray = digest.digest()
}

internal actual fun createPlatformDigest(algorithm: String): Digest? = try {
    JvmDigest(MessageDigest.getInstance(algorithm))
} catch (_: NoSuchAlgorithmException) {
    null
}
