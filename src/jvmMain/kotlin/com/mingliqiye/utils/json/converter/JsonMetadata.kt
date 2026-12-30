package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.converter.generated.GeneratedJsonMetadata
import kotlin.reflect.KClass

internal actual fun jsonMetadataProvider(): JsonMetadataProvider = GeneratedJsonMetadata

internal actual fun kClassQualifiedName(kClass: KClass<*>): String? = kClass.qualifiedName
