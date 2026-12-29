package com.mingliqiye.utils.concurrent

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

/**
 * IsChanged 类提供了一个线程安全的包装器，用于检测值是否发生变化。
 * 它基于 AtomicReference 实现，适用于需要监控数据变更的并发场景。
 *
 * @param T 泛型类型，表示被包装的数据类型
 * @param data 初始数据值
 * @author MingLiPro
 */
@OptIn(ExperimentalAtomicApi::class)
class IsChanged<T>(data: T) {

    /**
     * 使用 AtomicReference 来保证对数据的原子操作
     */
    private val atomicReferenceData: AtomicReference<T> = AtomicReference(data)

    /**
     * 设置新的数据值，不检查是否发生变化
     *
     * @param data 要设置的新数据值
     */
    fun set(data: T) {
        atomicReferenceData.store(data)
    }

    /**
     * 获取当前数据值
     *
     * @return 当前数据值
     */
    fun get(): T = atomicReferenceData.load()

    /**
     * 以原子方式设置新的数据值并返回旧的数据值
     *
     * 该操作依赖 AtomicReference 的 exchange 原语，
     * 读取旧值与写入新值在同一个原子操作内完成，
     * 不会被其他线程的写入穿插。
     *
     * @param data 要设置的新数据值
     * @return 设置前的旧数据值
     */
    fun getAndSet(data: T): T = atomicReferenceData.exchange(data)

    /**
     * 设置新的数据值，如果新值与当前值不同则更新并返回 true，否则返回 false
     * 使用 CAS(Compare-And-Swap) 操作确保线程安全
     *
     * @param data 要设置的新数据值
     * @return 如果值发生变化返回 true，否则返回 false
     */
    fun setAndChanged(data: T): Boolean {
        var currentData: T
        do {
            currentData = get()
            if (data == currentData) {
                return false
            }
        } while (!atomicReferenceData.compareAndSet(currentData, data))
        return true
    }
}
