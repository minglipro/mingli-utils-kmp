package com.mingliqiye.utils.json.api.type

import kotlin.test.Test
import kotlin.test.assertEquals

class JsonTypeReferenceSubtypesTest {

    @Test
    fun listReferencePreservesElementType() {
        val ref = ListJsonTypeReference.of<String>()

        assertEquals(List::class, ref.getRawType())
        assertEquals(String::class, ref.type.arguments[0x0].type?.classifier)
    }

    @Test
    fun mapReferencePreservesKeyValueTypes() {
        val ref = MapJsonTypeReference.of<String, List<Int>>()

        assertEquals(Map::class, ref.getRawType())
        val arguments = ref.type.arguments
        assertEquals(0x2, arguments.size)
        assertEquals(String::class, arguments[0x0].type?.classifier)
        assertEquals(List::class, arguments[0x1].type?.classifier)
    }

    @Test
    fun arrayReferencePreservesElementType() {
        val ref = ArrayJsonTypeReference.of<String>()

        assertEquals(Array::class, ref.getRawType())
        assertEquals(String::class, ref.type.arguments[0x0].type?.classifier)
    }

    @Test
    fun subtypeEqualsGenericReferenceWithSameType() {
        assertEquals(JsonTypeReference.of<List<String>>(), ListJsonTypeReference.of<String>())
        assertEquals(JsonTypeReference.of<Map<String, Int>>(), MapJsonTypeReference.of<String, Int>())
        assertEquals(JsonTypeReference.of<Array<String>>(), ArrayJsonTypeReference.of<String>())
    }
}
