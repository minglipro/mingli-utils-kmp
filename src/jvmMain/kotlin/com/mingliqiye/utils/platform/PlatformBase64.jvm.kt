package com.mingliqiye.utils.platform

import java.util.Base64

internal actual fun platformBase64Encode(bytes: ByteArray, urlSafe: Boolean, padded: Boolean): String? {
    val encoder =
        when {
            urlSafe -> Base64.getUrlEncoder()
            else -> Base64.getEncoder()
        }
    val effective = if (padded) encoder else encoder.withoutPadding()
    return effective.encodeToString(bytes)
}

internal actual fun platformBase64Decode(string: String, urlSafe: Boolean): ByteArray? {
    val decoder =
        when {
            urlSafe -> Base64.getUrlDecoder()
            else -> Base64.getDecoder()
        }
    return decoder.decode(string)
}
