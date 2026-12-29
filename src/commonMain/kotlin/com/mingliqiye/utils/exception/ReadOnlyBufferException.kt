package com.mingliqiye.utils.exception

/** 尝试修改只读缓冲区时抛出。 */
class ReadOnlyBufferException(message: String? = null, throwable: Throwable? = null) :
    MingLiUtilsBaseException(message, throwable)
