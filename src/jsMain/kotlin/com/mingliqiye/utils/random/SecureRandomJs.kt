package com.mingliqiye.utils.random

/** Web Crypto `getRandomValues` 单次调用最大字节数（规范上限 65536）。 */
private const val WEB_CRYPTO_MAX_BYTES = 0x10000

/**
 * 惰性加载 Node 内置模块；浏览器环境返回 `null`。
 *
 * 优先使用 Node 22+ 的 `process.getBuiltinModule`，其次通过 `Function` 间接取得 CommonJS `require`，
 * 避免浏览器打包器把 `node:*` 当作静态依赖解析。
 */
private fun loadNodeModule(moduleName: String): dynamic {
    val loader: dynamic =
        js(
            """
            (function(name) {
                try {
                    if (typeof process !== 'undefined' && process && typeof process.getBuiltinModule === 'function') {
                        return process.getBuiltinModule(name);
                    }
                    var req = new Function('return typeof require === "function" ? require : null;')();
                    if (typeof req === 'function') {
                        return req(name);
                    }
                } catch (e) {
                    return null;
                }
                return null;
            })
            """,
        )
    return loader(moduleName)
}

/**
 * 读取当前运行环境的 Web Crypto 对象；不存在时返回 `null`。
 */
private fun webCryptoOrNull(): dynamic = js(
    """
        (typeof globalThis !== 'undefined' && globalThis.crypto &&
            typeof globalThis.crypto.getRandomValues === 'function') ? globalThis.crypto : null
        """,
)

internal actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0x0) { "size 不能为负数: $size" }
    if (size == 0x0) return ByteArray(0x0)

    val webCrypto = webCryptoOrNull()
    if (webCrypto != null) {
        val result = ByteArray(size)
        var offset = 0x0
        while (offset < size) {
            val remaining = size - offset
            val chunkSize = if (remaining > WEB_CRYPTO_MAX_BYTES) WEB_CRYPTO_MAX_BYTES else remaining
            if (chunkSize == size) {
                webCrypto.getRandomValues(result)
            } else {
                val chunk = ByteArray(chunkSize)
                webCrypto.getRandomValues(chunk)
                chunk.copyInto(result, offset)
            }
            offset += chunkSize
        }
        return result
    }

    val nodeCrypto = loadNodeModule("node:crypto") ?: loadNodeModule("crypto")
    if (nodeCrypto != null) {
        val result = ByteArray(size)
        nodeCrypto.randomFillSync(result)
        return result
    }

    throw IllegalStateException("当前 JS 运行环境没有可用的 Web Crypto 或 Node crypto 安全随机源")
}
