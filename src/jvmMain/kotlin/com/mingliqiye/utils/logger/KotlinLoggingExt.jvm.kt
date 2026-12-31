package com.mingliqiye.utils.logger

import kotlin.reflect.KClass

internal actual fun kClassLoggerName(clazz: KClass<*>): String = clazz.qualifiedName ?: "Unknown"
