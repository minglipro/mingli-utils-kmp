package com.mingliqiye.utils.suspend

import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.CoroutineContext

actual fun <T> CoroutineContext.runBlocking(block: suspend CoroutineScope.() -> T): T =
    kotlinx.coroutines.runBlocking(this) { block() }

actual fun <T> runBlocking(block: suspend CoroutineScope.() -> T): T = kotlinx.coroutines.runBlocking { block() }
