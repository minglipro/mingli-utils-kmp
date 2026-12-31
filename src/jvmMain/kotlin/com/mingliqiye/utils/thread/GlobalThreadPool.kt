package com.mingliqiye.utils.thread

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

actual object GlobalThreadPool {

    /** IO 调度器：Dispatchers.IO 限并发，避免池线程被无限占用。 */
    actual val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
}
