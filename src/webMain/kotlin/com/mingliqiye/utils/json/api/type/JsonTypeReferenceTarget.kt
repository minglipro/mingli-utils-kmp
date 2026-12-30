package com.mingliqiye.utils.json.api.type

import kotlin.reflect.KType

actual interface JsonTypeReferenceTarget {
    actual val type: KType
}
