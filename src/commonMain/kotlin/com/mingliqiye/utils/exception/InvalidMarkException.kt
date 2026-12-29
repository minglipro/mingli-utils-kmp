package com.mingliqiye.utils.exception

/** 未设置标记或标记已失效时尝试复位时抛出。 */
class InvalidMarkException(message: String? = null, throwable: Throwable? = null) :
    MingLiUtilsBaseException(message, throwable)
