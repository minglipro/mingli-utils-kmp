package com.mingliqiye.utils.json.api.type

import kotlin.test.Test
import kotlin.test.assertTrue

class JsonTypeReferenceJvmTest {

    @Test
    fun toStringContainsQualifiedTypeInformation() {
        val text = JsonTypeReference.of<List<String>>().toString()

        assertTrue(text.contains("kotlin.collections.List"))
        assertTrue(text.contains("kotlin.String"))
    }
}
