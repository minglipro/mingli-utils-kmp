package com.mingliqiye.utils.thread

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual object GlobalThreadPool {

    /** Native 平台没有 IO 线程池，退化为 Default 调度器。 */
    actual val ioDispatcher: CoroutineDispatcher = Dispatchers.Default
}
