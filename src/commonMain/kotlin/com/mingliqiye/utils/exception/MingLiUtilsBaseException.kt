package com.mingliqiye.utils.exception

import com.mingliqiye.exception.MingLiBaseException
import kotlin.jvm.JvmOverloads

open class MingLiUtilsBaseException @JvmOverloads constructor(
    message: String? = null,
    cause: Throwable? = null,
    enableSuppression: Boolean = false,
    writableStackTrace: Boolean = true,
) : MingLiBaseException(
    message,
    cause,
    enableSuppression,
    writableStackTrace,
)
