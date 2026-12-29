@file:OptIn(ExperimentalUnsignedTypes::class)

package com.mingliqiye.utils.hash.internal

internal fun createKotlinDigest(algorithm: String): Digest = when (algorithm.uppercase().replace("-", "")) {
    "MD2" -> Md2Digest()
    "MD5" -> Md5Digest()
    "SHA1" -> Sha1Digest()
    "SHA224" -> Sha256Digest(SHA224_IV, 0x1C)
    "SHA256" -> Sha256Digest(SHA256_IV, 0x20)
    "SHA384" -> Sha512Digest(SHA384_IV, 0x30)
    "SHA512" -> Sha512Digest(SHA512_IV, 0x40)
    "SHA512/224", "SHA512224" -> Sha512Digest(SHA512_224_IV, 0x1C)
    "SHA512/256", "SHA512256" -> Sha512Digest(SHA512_256_IV, 0x20)
    "SHA3224" -> Sha3Digest(0x90, 0x1C)
    "SHA3256" -> Sha3Digest(0x88, 0x20)
    "SHA3384" -> Sha3Digest(0x68, 0x30)
    "SHA3512" -> Sha3Digest(0x48, 0x40)
    else -> throw IllegalArgumentException("不支持的哈希算法: $algorithm")
}
