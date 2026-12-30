package com.mingliqiye.utils.json.api.type

import com.mingliqiye.utils.json.api.type.JsonTypeReference.Companion.toJavaType
import java.lang.reflect.ParameterizedType
import java.lang.reflect.WildcardType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JavaTypeBridgeTest {

    @Test
    fun simpleClassMapsDirectly() {
        val javaType = JsonTypeReference.of(String::class).type.toJavaType()

        assertEquals(String::class.java, javaType)
    }

    @Test
    fun parameterizedTypeKeepsArguments() {
        val javaType = JsonTypeReference.of<List<String>>().type.toJavaType()

        assertTrue(javaType is ParameterizedType)
        val parameterized = javaType as ParameterizedType
        assertEquals(List::class.java, parameterized.rawType)
        assertEquals(String::class.java, parameterized.actualTypeArguments[0x0])
    }

    @Test
    fun nestedParameterizedTypes() {
        val javaType = JsonTypeReference.of<Map<String, List<Int>>>().type.toJavaType()

        assertTrue(javaType is ParameterizedType)
        val parameterized = javaType as ParameterizedType
        assertEquals(Map::class.java, parameterized.rawType)
        assertEquals(String::class.java, parameterized.actualTypeArguments[0x0])
        val valueType = parameterized.actualTypeArguments[0x1]
        assertTrue(valueType is ParameterizedType)
        assertEquals(List::class.java, (valueType as ParameterizedType).rawType)
    }

    @Test
    fun starProjectionBecomesWildcard() {
        val javaType = JsonTypeReference.of(Map::class).type.toJavaType()

        assertTrue(javaType is ParameterizedType)
        val parameterized = javaType as ParameterizedType
        assertTrue(parameterized.actualTypeArguments[0x0] is WildcardType)
        assertTrue(parameterized.actualTypeArguments[0x1] is WildcardType)
    }

    @Test
    fun ofKClassUsesStarProjection() {
        val ref = JsonTypeReference.of(Map::class)

        assertEquals(Map::class, ref.getRawType())
        val javaType = ref.type.toJavaType()
        assertTrue(javaType is ParameterizedType)
        val parameterized = javaType as ParameterizedType
        assertTrue(parameterized.actualTypeArguments[0x0] is WildcardType)
    }

    @Test
    fun ofJavaClassUsesStarProjection() {
        val ref = JsonTypeReference.of(Map::class.java)

        assertEquals(Map::class, ref.getRawType())
        val javaType = ref.type.toJavaType()
        assertTrue(javaType is ParameterizedType)
    }

    @Test
    fun arrayTypeKeepsComponentType() {
        val javaType = JsonTypeReference.of<Array<String>>().type.toJavaType()

        assertEquals("java.lang.String[]", javaType.typeName)
    }
}
