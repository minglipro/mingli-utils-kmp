package com.mingliqiye.utils.json.converter

import kotlin.test.Test
import kotlin.test.assertNull

class AnnotationGetterTest {

    @Test
    fun emptyImplementationReturnsNull() {
        val getter = object : EmptyAnnotationGetter() {}
        assertNull(getter.getAnnotation(JsonProperty::class))
    }
}
