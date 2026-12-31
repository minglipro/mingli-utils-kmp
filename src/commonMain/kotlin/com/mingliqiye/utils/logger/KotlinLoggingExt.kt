package com.mingliqiye.utils.logger

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.reflect.KClass

fun KotlinLogging.getLogger(clazz: KClass<*>): KLogger = logger(kClassLoggerName(clazz))
inline fun <reified T : Any> KotlinLogging.getLogger(): KLogger = getLogger(T::class)

/** 获取 KClass 的日志名：JVM / Native 用类全名，JS 平台退化为简单名。 */
internal expect fun kClassLoggerName(clazz: KClass<*>): String
