package com.mingliqiye.utils.thread

import kotlinx.coroutines.CoroutineDispatcher

/**
 * 全局线程池：提供库内共享的 IO 调度器。
 *
 * JVM 平台基于 [kotlinx.coroutines.Dispatchers.IO]（限并发），
 * JS / Native 平台退化为 [kotlinx.coroutines.Dispatchers.Default]。
 */
expect object GlobalThreadPool {

    /** IO 任务使用的调度器。 */
    val ioDispatcher: CoroutineDispatcher
}
