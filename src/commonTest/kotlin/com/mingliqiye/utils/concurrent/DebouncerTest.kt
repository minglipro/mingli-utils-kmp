package com.mingliqiye.utils.concurrent

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

@OptIn(ExperimentalCoroutinesApi::class)
class DebouncerTest {

    @Test
    fun emitsOnlyLastValueWithinWindow() = runTest {
        val fired = mutableListOf<String>()
        val debouncer = Debouncer<String>(this, 0x64) { fired.add(it) }

        debouncer.emit("a")
        advanceTimeBy(0x32)
        debouncer.emit("b")
        advanceTimeBy(0x32)
        debouncer.emit("c")
        advanceTimeBy(0x64)
        runCurrent()

        assertEquals(listOf("c"), fired)
    }

    @Test
    fun firesAfterWindowExpires() = runTest {
        val fired = mutableListOf<String>()
        val debouncer = Debouncer<String>(this, 0x64) { fired.add(it) }

        debouncer.emit("a")
        assertFalse(fired.contains("a"), "窗口内不应执行")
        assertTrue(debouncer.isPending())
        advanceTimeBy(0x64)
        runCurrent()

        assertEquals(listOf("a"), fired)
        assertFalse(debouncer.isPending())
    }

    @Test
    fun flushExecutesImmediately() = runTest {
        val fired = mutableListOf<String>()
        val debouncer = Debouncer<String>(this, 0x64) { fired.add(it) }

        debouncer.emit("a")
        debouncer.flush()
        runCurrent()

        assertEquals(listOf("a"), fired)
        assertFalse(debouncer.isPending())

        // 窗口期满后不应重复执行
        advanceTimeBy(0x64)
        runCurrent()
        assertEquals(listOf("a"), fired)
    }

    @Test
    fun flushWithoutPendingDoesNothing() = runTest {
        val debouncer = Debouncer<String>(this, 0x64) { fail("不应执行") }
        debouncer.flush()
        runCurrent()
        debouncer.cancel()
    }

    @Test
    fun cancelDiscardsPendingValue() = runTest {
        val fired = mutableListOf<String>()
        val debouncer = Debouncer<String>(this, 0x64) { fired.add(it) }

        debouncer.emit("a")
        debouncer.cancel()
        advanceTimeBy(0x64)
        runCurrent()

        assertTrue(fired.isEmpty())
        assertFalse(debouncer.isPending())
    }

    @Test
    fun emitAfterFlushRestartsWindow() = runTest {
        val fired = mutableListOf<String>()
        val debouncer = Debouncer<String>(this, 0x64) { fired.add(it) }

        debouncer.emit("a")
        debouncer.flush()
        runCurrent()
        debouncer.emit("b")
        advanceTimeBy(0x64)
        runCurrent()

        assertEquals(listOf("a", "b"), fired)
    }

    @Test
    fun negativeWaitRejected() = runTest {
        assertFailsWith<IllegalArgumentException> {
            Debouncer<String>(this, -0x1) { fail("不应执行") }
        }
    }
}
