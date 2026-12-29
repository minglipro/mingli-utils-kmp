package com.mingliqiye.utils.exception

/** 缓冲区读取越界（剩余字节不足）时抛出。 */
class BufferUnderflowException(message: String? = null, throwable: Throwable? = null) :
    MingLiUtilsBaseException(message, throwable)
