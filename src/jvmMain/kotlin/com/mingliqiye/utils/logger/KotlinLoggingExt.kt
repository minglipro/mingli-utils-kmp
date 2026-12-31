package com.mingliqiye.utils.logger

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging

fun KotlinLogging.getLogger(clazz: Class<*>): KLogger = logger(clazz.name ?: "Unknown")
