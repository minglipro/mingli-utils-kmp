package com.mingliqiye.utils.json.api.type

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JsonTypeReferenceTest {

    @Test
    fun ofWithReifiedCapturesParameters() {
        val ref = JsonTypeReference.of<List<String>>()

        assertEquals(List::class, ref.getRawType())
        val arguments = ref.type.arguments
        assertEquals(0x1, arguments.size)
        assertEquals(String::class, arguments[0x0].type?.classifier)
    }

    @Test
    fun ofWithReifiedNestedParameters() {
        val ref = JsonTypeReference.of<Map<String, List<Int>>>()

        assertEquals(Map::class, ref.getRawType())
        val arguments = ref.type.arguments
        assertEquals(0x2, arguments.size)
        assertEquals(String::class, arguments[0x0].type?.classifier)
        assertEquals(List::class, arguments[0x1].type?.classifier)
    }

    @Test
    fun ofWithKTypePreservesType() {
        val source = JsonTypeReference.of<List<Int>>()
        val ref = JsonTypeReference.of<List<Int>>(source.type)

        assertEquals(source, ref)
        assertEquals(source.type, ref.type)
        assertEquals(source.hashCode(), ref.hashCode())
    }

    @Test
    fun equalsDistinguishesDifferentArguments() {
        val stringList = JsonTypeReference.of<List<String>>()
        val intList = JsonTypeReference.of<List<Int>>()

        assertEquals(JsonTypeReference.of<List<String>>(), stringList)
        assertFalse(stringList == intList)
    }

    @Test
    fun compareToOrdersByTypeString() {
        val stringList = JsonTypeReference.of<List<String>>()
        val intList = JsonTypeReference.of<List<Int>>()

        assertEquals(0x0, stringList.compareTo(JsonTypeReference.of<List<String>>()))
        assertTrue(stringList.compareTo(intList) > 0x0)
        assertTrue(intList.compareTo(stringList) < 0x0)
    }

    @Test
    fun toStringContainsTypeInformation() {
        val text = JsonTypeReference.of<List<String>>().toString()

        assertTrue(text.startsWith("JsonTypeReference<"))
        // 简单名断言全平台成立；类全名的严格断言见 jvmTest 的 JsonTypeReferenceJvmTest
        assertTrue(text.contains("List"))
        assertTrue(text.contains("String"))
    }
}
