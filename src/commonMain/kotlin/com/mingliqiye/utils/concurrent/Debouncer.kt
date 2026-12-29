package com.mingliqiye.utils.concurrent

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Debouncer 去抖器：对频繁触发的事件做去抖处理。
 *
 * 在等待窗口内连续多次 [emit] 只会保留最后一次的值，窗口期满后以该值执行
 * [action]；期间再次 [emit] 会取消之前的等待并重新计时。典型用途包括搜索框
 * 输入防抖、窗口尺寸变化防抖、批量更新合并等。
 *
 * 使用示例：
 * ```
 * val debouncer = Debouncer<String>(scope, 0x12C) { keyword ->
 *     searchService.query(keyword)
 * }
 *
 * input.onTextChanged { text ->
 *     debouncer.emit(text)
 * }
 * ```
 *
 * 线程安全说明：本类假定在单一调度线程（如 UI 线程、单一事件循环）内调用，
 * 不保证多线程并发调用 [emit]、[flush]、[cancel] 时的线程安全性。
 *
 * [action] 在 [scope] 的调度器上执行；若 [action] 正在执行时旧任务被取消，
 * 只有 [action] 响应协程取消（含挂起点）才会被中断。
 *
 * @param scope 用于调度去抖任务的协程作用域，其生命周期应覆盖去抖器的使用期
 * @param waitMillis 去抖等待窗口，单位毫秒，不能为负数
 * @param action 窗口期满后执行的挂起动作，接收最后一次 [emit] 的值
 */
class Debouncer<T>(
    private val scope: CoroutineScope,
    private val waitMillis: Long,
    private val action: suspend (T) -> Unit,
) {

    init {
        require(waitMillis >= 0x0) { "waitMillis 不能为负数: $waitMillis" }
    }

    /** 等待窗口内最后一次提交的值 */
    private var pending: T? = null

    /** 当前已调度的等待任务 */
    private var scheduled: Job? = null

    /**
     * 触发去抖：提交新的值并重置等待窗口。
     *
     * 若窗口期满时没有更新的值提交，则以最后一次的值执行 [action]。
     *
     * @param value 要提交的新值
     */
    fun emit(value: T) {
        pending = value
        scheduled?.cancel()
        scheduled = scope.launch {
            delay(waitMillis)
            val current = pending ?: return@launch
            pending = null
            action(current)
        }
    }

    /**
     * 立即执行：取消等待窗口，马上以当前等待中的值执行 [action]。
     *
     * 若当前没有等待中的值（已被执行或取消），则不执行任何操作。
     */
    fun flush() {
        scheduled?.cancel()
        scheduled = null
        val current = pending ?: return
        pending = null
        scope.launch { action(current) }
    }

    /**
     * 取消去抖：取消等待任务并丢弃等待中的值。
     */
    fun cancel() {
        scheduled?.cancel()
        scheduled = null
        pending = null
    }

    /**
     * 当前是否有等待执行的值。
     *
     * @return 有待执行的值时返回 true，否则返回 false
     */
    fun isPending(): Boolean = pending != null
}
