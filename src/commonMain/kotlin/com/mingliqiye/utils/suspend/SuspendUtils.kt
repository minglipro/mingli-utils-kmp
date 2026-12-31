package com.mingliqiye.utils.suspend

import com.mingliqiye.utils.suspend.TaskQueue.Companion.CLOSE_TIMEOUT
import com.mingliqiye.utils.thread.GlobalThreadPool
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ChannelResult
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration.Companion.seconds

/**
 * common 侧的 Dispatchers.IO 引用。
 *
 * JVM 平台解析到 [kotlinx.coroutines.Dispatchers.IO] 成员（真正的 IO 线程池）；
 * JS / Native 平台没有 IO 调度器，退化为 [kotlinx.coroutines.Dispatchers.Default]。
 */
val Dispatchers.IO: CoroutineContext
    get() = GlobalThreadPool.ioDispatcher

/**
 * 在指定的 [CoroutineContext] 上执行挂起代码块。
 *
 * @param T 代码块的返回类型
 * @param block 需要在该上下文中执行的挂起代码块
 * @return 代码块的执行结果
 */
@OptIn(ExperimentalContracts::class)
suspend inline fun <T> CoroutineContext.withContext(noinline block: suspend CoroutineScope.() -> T): T {
    contract {
        callsInPlace(block, InvocationKind.EXACTLY_ONCE)
    }
    return withContext(this) {
        block(this)
    }
}

/**
 * 将当前值包装为一个已完成的 [CompletableDeferred]。
 *
 * @param T 值的类型
 * @return 已完成且结果为当前值的 CompletableDeferred
 */
fun <T> T.asCompletableDeferred() = CompletableDeferred(this)

/**
 * 在指定的 [CoroutineContext] 上阻塞运行协程代码块。
 *
 * JVM / Native 平台委托平台自带的 runBlocking；JS 平台无阻塞模型，调用时抛出异常。
 *
 * @param T 代码块的返回类型
 * @param block 需要执行的挂起代码块
 * @return 代码块的执行结果
 */
expect fun <T> CoroutineContext.runBlocking(block: suspend CoroutineScope.() -> T): T

/**
 * 在当前线程上阻塞运行协程，等价于 [kotlinx.coroutines.runBlocking]。
 * 因此不会被池的并发度限制或关闭影响；需要在本线程之外执行时用 [CoroutineContext.runBlocking]。
 * JVM / Native 平台委托平台自带的 runBlocking；JS 平台无阻塞模型，调用时抛出异常。
 */
expect fun <T> runBlocking(block: suspend CoroutineScope.() -> T): T

/**
 * 基于通道的串行任务队列，按提交顺序在指定调度器上执行挂起任务。
 *
 * 构造时会立即启动一个消费者协程；单个任务抛出的异常会被捕获并忽略，
 * 不会中断后续任务的执行。队列需通过 [close] 关闭。
 *
 * @param worker 消费者协程使用的调度器
 */
@OptIn(ExperimentalAtomicApi::class)
open class TaskQueue(worker: CoroutineDispatcher) :
    AutoCloseable,
    CoroutineScope by CoroutineScope(SupervisorJob() + worker) {
    /** 无界任务通道，按提交顺序缓存待执行的任务。 */
    private val tasks = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    /** 标记队列是否已关闭，保证 [close] 只执行一次。 */
    private val closed = AtomicBoolean(false)

    /** 消费任务通道的协程任务。 */
    private val consumer: Job = this.launch {
        launchJob()
    }

    /**
     * 消费任务通道并依次执行其中的任务，单个任务的异常会被捕获并忽略。
     * 作用域被取消后会在执行下一个任务前通过 [ensureActive] 退出，不会继续消费队列中
     * 剩余的任务。任务自身抛出的 [CancellationException]（例如内部 withTimeout 超时）
     * 在消费者仍处于活动状态时按普通任务异常忽略；只有队列作用域被取消时才向上传播。
     */
    open suspend fun launchJob() {
        for (task in tasks) {
            currentCoroutineContext().ensureActive()
            try {
                task()
            } catch (_: CancellationException) {
                // 若取消的是队列自身的作用域，ensureActive 会重新抛出并结束消费；
                // 否则说明只是任务内部的一次取消，不应中断后续任务。
                currentCoroutineContext().ensureActive()
            } catch (_: Throwable) {
                // 单个任务异常不影响后续任务
            }
        }
    }

    /**
     * 尝试向队列提交一个任务，不挂起等待。
     *
     * @param task 需要执行的挂起任务
     * @return 提交结果；队列已关闭或无法接收任务时返回失败结果
     */
    open fun submit(task: suspend () -> Unit): ChannelResult<Unit> = tasks.trySend(task)

    /**
     * 关闭队列：停止接收新任务，等待已提交的任务执行完，再取消作用域。
     *
     * 会阻塞调用线程（最长 [CLOSE_TIMEOUT]），请在主线程或 shutdown hook 里调用，不要在协程里调用。
     * 超过 [CLOSE_TIMEOUT] 仍未执行完时，会取消通道（丢弃尚未开始的任务）并取消作用域；
     * 正在执行且不响应取消的任务无法被强制终止，但后续排队任务不会再被执行。
     */

    override fun close() {
        if (!closed.compareAndSet(expectedValue = false, newValue = true)) return
        tasks.close()
        val completed =
            runBlocking {
                withTimeoutOrNull(CLOSE_TIMEOUT) {
                    consumer.join()
                    true
                } ?: false
            }
        if (!completed) {
            tasks.cancel()
        }
        this.cancel()
    }

    /**
     * 伴生对象，保存队列关闭时等待任务执行完成的超时时间。
     */
    companion object {
        /** 关闭队列时等待消费者处理完已提交任务的最长时间。 */
        private val CLOSE_TIMEOUT = 2.seconds
    }
}
