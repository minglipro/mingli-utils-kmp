package com.mingliqiye.utils.network

/**
 * 网络操作异常。
 *
 * @param message 异常描述
 * @param cause 触发异常的原始原因
 */
class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause)
