package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.converter.generated.GeneratedJsonMetadata
import kotlin.reflect.KClass

internal actual fun jsonMetadataProvider(): JsonMetadataProvider = GeneratedJsonMetadata

/** JS 平台无法取得 KClass 的类全名，返回 null（调用方应使用字符串重载）。 */
internal actual fun kClassQualifiedName(kClass: KClass<*>): String? = null
