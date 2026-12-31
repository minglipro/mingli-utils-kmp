package com.mingliqiye.utils.logger

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.reflect.KClass

fun KotlinLogging.getLogger(clazz: KClass<*>): KLogger = logger(clazz.qualifiedName ?: "Unknown")
inline fun <reified T : Any> KotlinLogging.getLogger(): KLogger = getLogger(T::class)
