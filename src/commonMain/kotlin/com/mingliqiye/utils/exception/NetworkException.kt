package com.mingliqiye.utils.exception

import kotlin.jvm.JvmOverloads

class NetworkException
@JvmOverloads
constructor(message: String? = null, cause: Throwable? = null) :
    MingLiUtilsBaseException(message, cause) {
    /**
     * 使用原因异常创建网络异常。
     *
     * @param e 原因异常
     */
    constructor(e: Exception?) : this(e?.message, e)
}
