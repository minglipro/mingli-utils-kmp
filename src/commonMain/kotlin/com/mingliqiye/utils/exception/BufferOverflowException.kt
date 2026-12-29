package com.mingliqiye.utils.exception

/** 缓冲区写入越界（剩余空间不足）时抛出。 */
class BufferOverflowException(message: String? = null, throwable: Throwable? = null) :
    MingLiUtilsBaseException(message, throwable)
