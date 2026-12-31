package com.mingliqiye.utils.suspend

import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.CoroutineContext

/** JS 平台没有阻塞模型，无法在当前线程阻塞运行协程。 */
actual fun <T> CoroutineContext.runBlocking(block: suspend CoroutineScope.() -> T): T =
    throw UnsupportedOperationException("JS 平台不支持阻塞运行协程，请使用挂起函数")

/** JS 平台没有阻塞模型，无法在当前线程阻塞运行协程。 */
actual fun <T> runBlocking(block: suspend CoroutineScope.() -> T): T =
    throw UnsupportedOperationException("JS 平台不支持阻塞运行协程，请使用挂起函数")
