package com.mingliqiye.utils.json.converter

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class JsonMetadataTest {

    /** 假提供者：仅 "com.example.User" 有元数据。 */
    private val fakeProvider = object : JsonMetadataProvider {
        override fun classMeta(className: String): JsonClassMeta? = if (className == "com.example.User") {
            JsonClassMeta(
                className = "com.example.User",
                jsonName = "user",
                properties = mapOf("userName" to "user_name"),
            )
        } else {
            null
        }
    }

    @BeforeTest
    fun setUp() {
        JsonMetadata.provider = fakeProvider
    }

    @Test
    fun classMetaLookupByClassName() {
        val meta = JsonMetadata.of("com.example.User")

        assertNotNull(meta)
        assertEquals("com.example.User", meta!!.className)
        assertEquals("user", meta.jsonName)
    }

    @Test
    fun propertyJsonNameLookupByClassName() {
        assertEquals("user_name", JsonMetadata.propertyJsonName("com.example.User", "userName"))
        assertNull(JsonMetadata.propertyJsonName("com.example.User", "age"))
    }

    @Test
    fun unannotatedClassHasNoMetadata() {
        assertNull(JsonMetadata.of("com.example.Other"))
        assertNull(JsonMetadata.jsonName("com.example.Other"))
        assertNull(JsonMetadata.propertyJsonName("com.example.Other", "value"))
    }
}
