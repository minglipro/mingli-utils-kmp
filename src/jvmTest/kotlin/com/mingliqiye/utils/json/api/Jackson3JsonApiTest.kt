package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.exception.JsonException
import com.mingliqiye.utils.json.api.tree.JsonArray
import com.mingliqiye.utils.json.api.tree.JsonString
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import kotlinx.io.Buffer
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import tools.jackson.databind.ObjectMapper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Jackson3JsonApiTest {

    /** 默认 Mapper + JavaBean 实体（无需 Kotlin 模块即可序列化）。 */
    private val mapper = ObjectMapper()
    private val api = Jackson3JsonApi(mapper)

    /** JavaBean 风格实体：Jackson 通过 setter 读写，无需 Kotlin 模块。 */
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
    fun parseWithKClass() {
        val user = api.parse("""{"name":"k","age":3}""", UserBean::class)

        assertEquals(user("k", 0x3), user)
    }

    @Test
    fun parseWithClass() {
        val user = api.parse("""{"name":"j","age":4}""", UserBean::class.java)

        assertEquals(user("j", 0x4), user)
    }

    @Test
    fun parseWithJsonTypeReference() {
        val users = api.parse("""[{"name":"a","age":1},{"name":"b","age":2}]""", JsonTypeReference.of<List<UserBean>>())

        assertEquals(0x2, users.size)
        assertEquals(user("b", 0x2), users[0x1])
    }

    @Test
    fun parseListNamedReference() {
        val users = api.parseList("""[{"name":"a","age":1}]""", ListJsonTypeReference.of<UserBean>())

        assertEquals(user("a", 0x1), users[0x0])
    }

    @Test
    fun parseListFromClass() {
        val users = api.parseList("""[{"name":"a","age":1}]""", UserBean::class.java)

        assertEquals(user("a", 0x1), users[0x0])
    }

    @Test
    fun parseMapNamedReference() {
        val map = api.parseMap("""{"a":{"name":"x","age":9}}""", MapJsonTypeReference.of<String, UserBean>())

        assertEquals(user("x", 0x9), map["a"])
    }

    @Test
    fun parseMapFromClasses() {
        val map = api.parseMap("""{"a":{"name":"x","age":9}}""", String::class.java, UserBean::class.java)

        assertEquals(user("x", 0x9), map["a"])
    }

    @Test
    fun formatProducesJson() {
        assertEquals("""{"a":1}""", api.format(mapOf("a" to 0x1)))
    }

    @Test
    fun formatPrettyContainsIndent() {
        assertTrue(api.formatPretty(mapOf("a" to 0x1)).contains("\n"))
    }

    @Test
    fun isValidJsonChecksFormat() {
        assertTrue(api.isValidJson("""{"a":1}"""))
        assertTrue(api.isValidJson("[1,2,3]"))
        assertFalse(api.isValidJson("{a:1}"))
        assertFalse(api.isValidJson(""))
    }

    @Test
    fun mergeOverridesFieldsFromLaterObjects() {
        val merged = api.merge("""{"a":1,"b":2}""", """{"b":3,"c":4}""")

        val node = api.parseJsonItem(merged)
        assertEquals(0x1, node.getField("a").asNumber().toInt())
        assertEquals(0x3, node.getField("b").asNumber().toInt())
    }

    @Test
    fun getNodeValueSupportsDotPathAndIndex() {
        val json = """{"user":{"name":"x","items":[1,2]}}"""

        assertEquals("x", api.getNodeValue(json, "user.name"))
        assertEquals("2", api.getNodeValue(json, "user.items.1"))
        assertNull(api.getNodeValue(json, "user.missing"))
    }

    @Test
    fun getNodeValueSupportsJsonPointer() {
        assertEquals("x", api.getNodeValue("""{"user":{"name":"x"}}""", "/user/name"))
    }

    @Test
    fun updateNodeValueReplacesField() {
        val updated = api.updateNodeValue("""{"a":1,"b":2}""", "a", 0xA)

        assertEquals(0xA, api.parseJsonItem(updated).getField("a").asNumber().toInt())
        assertEquals(0x2, api.parseJsonItem(updated).getField("b").asNumber().toInt())
    }

    @Test
    fun updateNodeValueSupportsArrayIndex() {
        assertEquals("[1,9,3]", api.updateNodeValue("[1,2,3]", "1", 0x9))
    }

    @Test
    fun updateNodeValueReturnsOriginalWhenPathMissing() {
        val json = """{"a":1}"""

        assertEquals(json, api.updateNodeValue(json, "x.y", 0x2))
    }

    @Test
    fun convertMapsToDataClass() {
        val user = api.convert(mapOf("name" to "c", "age" to 0x5), UserBean::class)

        assertEquals(user("c", 0x5), user)
    }

    @Test
    fun convertJsonStringToDataClass() {
        val user = api.convert("""{"name":"d","age":6}""", UserBean::class)

        assertEquals(user("d", 0x6), user)
    }

    @Test
    fun convertToGenericType() {
        val users = api.convert("""[{"name":"a","age":1}]""", JsonTypeReference.of<List<UserBean>>())

        assertEquals(user("a", 0x1), users[0x0])
    }

    @Test
    fun parseJsonItemBuildsTree() {
        val item = api.parseJsonItem("""{"name":"x","tags":[1,true]}""")

        assertEquals("x", (item.getField("name") as JsonString).value)
        val tags = item.getField("tags") as JsonArray
        assertEquals(0x1, tags.getIndex(0x0).asNumber().toInt())
        assertEquals(true, tags.getIndex(0x1).asBoolean())
    }

    @Test
    fun parseFailureThrowsJsonException() {
        assertFailsWith<JsonException> { api.parse("{bad", UserBean::class) }
        assertFailsWith<JsonException> { api.parseJsonItem("{bad") }
    }

    @Test
    fun parseFromRawSource() {
        val buffer = Buffer().apply { write("""{"name":"r","age":7}""".encodeToByteArray()) }

        assertEquals(user("r", 0x7), api.parse(buffer, JsonTypeReference.of<UserBean>()))
    }

    @Test
    fun parseFromPath() {
        val path = Path("build/tmp/jackson3-parse.json")
        SystemFileSystem.sink(path).buffered().use { it.write("""{"name":"p","age":8}""".encodeToByteArray()) }

        assertEquals(user("p", 0x8), api.parse(path, JsonTypeReference.of<UserBean>()))
    }

    @Test
    fun formatWriteToRawSink() {
        val buffer = Buffer()

        api.formatWrite(user("w", 0x9), buffer)

        assertEquals(user("w", 0x9), api.parse(buffer.readByteArray().decodeToString(), UserBean::class))
    }

    @Test
    fun formatWriteToFile() {
        val path = Path("build/tmp/jackson3-write.json")

        api.formatWrite(user("f", 0xA), path)

        assertEquals(
            user("f", 0xA),
            api.parse(SystemFileSystem.source(path).buffered().readByteArray().decodeToString(), UserBean::class),
        )
    }
}
