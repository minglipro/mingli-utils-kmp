package com.mingliqiye.utils.thread

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual object GlobalThreadPool {

    /** JS 平台单线程，退化为 Default 调度器。 */
    actual val ioDispatcher: CoroutineDispatcher = Dispatchers.Default
}
