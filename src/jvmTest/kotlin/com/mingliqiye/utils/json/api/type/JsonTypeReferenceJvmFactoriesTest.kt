package com.mingliqiye.utils.json.api.type

import kotlin.test.Test
import kotlin.test.assertEquals

class JsonTypeReferenceJvmFactoriesTest {

    @Test
    fun listReferenceFromKClass() {
        val ref = ListJsonTypeReference.from(String::class)

        assertEquals(List::class, ref.getRawType())
        assertEquals(String::class, ref.type.arguments[0x0].type?.classifier)
    }

    @Test
    fun mapReferenceFromKClasses() {
        val ref = MapJsonTypeReference.from(String::class, Int::class)

        assertEquals(Map::class, ref.getRawType())
        val arguments = ref.type.arguments
        assertEquals(0x2, arguments.size)
        assertEquals(String::class, arguments[0x0].type?.classifier)
        assertEquals(Int::class, arguments[0x1].type?.classifier)
    }

    @Test
    fun arrayReferenceFromKClass() {
        val ref = ArrayJsonTypeReference.from(String::class)

        assertEquals(Array::class, ref.getRawType())
        assertEquals(String::class, ref.type.arguments[0x0].type?.classifier)
    }

    @Test
    fun kClassFactoryEqualsReifiedFactory() {
        assertEquals(ListJsonTypeReference.of<String>(), ListJsonTypeReference.from(String::class))
        assertEquals(MapJsonTypeReference.of<String, Int>(), MapJsonTypeReference.from(String::class, Int::class))
        assertEquals(ArrayJsonTypeReference.of<String>(), ArrayJsonTypeReference.from(String::class))
    }
}
