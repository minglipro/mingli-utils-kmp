package com.mingliqiye.utils.logger

import kotlin.reflect.KClass

/** JS 平台无法取得类全名，日志名退化为简单名。 */
internal actual fun kClassLoggerName(clazz: KClass<*>): String = clazz.simpleName ?: "Unknown"
