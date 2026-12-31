package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.exception.JsonException
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FastJson2JsonApiTest {

    private val api = FastJson2JsonApi()

    /** JavaBean 风格实体：Fastjson2 通过 setter 读写。 */
    class UserBean {
        var name: String = ""
        var age: Int = 0x0

        override fun equals(other: Any?): Boolean = other is UserBean && other.name == name && other.age == age

        override fun hashCode(): Int = name.hashCode() * 0x1F + age
    }

    private fun user(name: String, age: Int): UserBean = UserBean().apply {
        this.name = name
        this.age = age
    }

    @Test
    fun parseWithClassAndKClass() {
        assertEquals(user("j", 0x4), api.parse("""{"name":"j","age":4}""", UserBean::class.java))
        assertEquals(user("k", 0x3), api.parse("""{"name":"k","age":3}""", UserBean::class))
    }

    @Test
    fun parseWithJsonTypeReference() {
        val users = api.parse("""[{"name":"a","age":1},{"name":"b","age":2}]""", JsonTypeReference.of<List<UserBean>>())

        assertEquals(0x2, users.size)
        assertEquals(user("b", 0x2), users[0x1])
    }

    @Test
    fun parseListAndParseMap() {
        val users = api.parseList("""[{"name":"a","age":1}]""", ListJsonTypeReference.of<UserBean>())
        assertEquals(user("a", 0x1), users[0x0])

        val map = api.parseMap("""{"a":{"name":"x","age":9}}""", MapJsonTypeReference.of<String, UserBean>())
        assertEquals(user("x", 0x9), map["a"])

        assertEquals(user("a", 0x1), api.parseList("""[{"name":"a","age":1}]""", UserBean::class.java)[0x0])
        val classMap = api.parseMap("""{"a":{"name":"x","age":9}}""", String::class.java, UserBean::class.java)
        assertEquals(user("x", 0x9), classMap["a"])
    }

    @Test
    fun formatRoundTrips() {
        val text = api.format(user("w", 0x9))

        assertEquals(user("w", 0x9), api.parse(text, UserBean::class.java))
        assertTrue(api.formatPretty(user("w", 0x9)).contains("\n"))
    }

    @Test
    fun isValidJsonChecksFormat() {
        assertTrue(api.isValidJson("""{"a":1}"""))
        // Fastjson2 宽松模式接受非标准 JSON（如无引号键），这里只验证空串与明显非法输入
        assertFalse(api.isValidJson(""))
        assertFalse(api.isValidJson("[1,2"))
    }

    @Test
    fun mergeOverridesFields() {
        val merged = api.merge("""{"a":1,"b":2}""", """{"b":3,"c":4}""")

        val node = api.parseJsonItem(merged)
        assertEquals(0x1, node.getField("a").asNumber().toInt())
        assertEquals(0x3, node.getField("b").asNumber().toInt())
    }

    @Test
    fun nodePathOperations() {
        val json = """{"user":{"name":"x","items":[1,2]}}"""

        assertEquals("x", api.getNodeValue(json, "user.name"))
        assertEquals("2", api.getNodeValue(json, "user.items.1"))
        assertNull(api.getNodeValue(json, "user.missing"))
        val updated = api.updateNodeValue("""{"a":1,"b":2}""", "a", 0xA)
        assertEquals(0xA, api.parseJsonItem(updated).getField("a").asNumber().toInt())
        assertEquals("""{"a":1,"b":2}""", api.updateNodeValue("""{"a":1,"b":2}""", "x.y", 0x2))
    }

    @Test
    fun convertBetweenForms() {
        assertEquals(user("c", 0x5), api.convert(mapOf("name" to "c", "age" to 0x5), UserBean::class))
        assertEquals(user("d", 0x6), api.convert("""{"name":"d","age":6}""", UserBean::class.java))
        assertEquals(
            user("a", 0x1),
            api.convert("""[{"name":"a","age":1}]""", JsonTypeReference.of<List<UserBean>>())[0x0],
        )
    }

    @Test
    fun parseJsonItemBuildsTree() {
        val item = api.parseJsonItem("""{"name":"x","tags":[1,true]}""")

        assertEquals("x", item.getField("name").asString())
        assertTrue(item.getField("tags").isArray())
        assertTrue(item.getField("tags").getIndex(0x1).asBoolean())
    }

    @Test
    fun parseFailureThrowsJsonException() {
        assertFailsWith<JsonException> { api.parse("{bad", UserBean::class.java) }
        assertFailsWith<JsonException> { api.parseJsonItem("{bad") }
    }
}
