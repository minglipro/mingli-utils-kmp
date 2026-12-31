package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import kotlinx.io.Buffer
import kotlinx.io.readByteArray
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KotlinxJsonApiTest {

    @Serializable
    data class User(val name: String, val age: Int)

    private val api = KotlinxJsonApi()

    @Test
    fun parseAndFormatRoundTrip() {
        val text = api.format(User("小于", 0x12))

        assertEquals("""{"name":"小于","age":18}""", text)
        val user = api.parse(text, JsonTypeReference.of<User>())
        assertEquals(User("小于", 0x12), user)
    }

    @Test
    fun parseWithGenericListAndMap() {
        val listText = """[{"name":"a","age":1},{"name":"b","age":2}]"""
        val users = api.parse(listText, JsonTypeReference.of<List<User>>())
        assertEquals(0x2, users.size)
        assertEquals(User("b", 0x2), users[0x1])

        val mapText = """{"a":{"name":"x","age":9}}"""
        val map = api.parse(mapText, JsonTypeReference.of<Map<String, User>>())
        assertEquals(User("x", 0x9), map["a"])
    }

    @Test
    fun parseWithKClass() {
        val user = api.parse("""{"name":"k","age":3}""", User::class)
        assertEquals(User("k", 0x3), user)
    }

    @Test
    fun parseListAndParseMap() {
        val users = api.parseList("""[{"name":"a","age":1}]""", ListJsonTypeReference.of<User>())
        assertEquals(User("a", 0x1), users[0x0])

        val map = api.parseMap("""{"a":1,"b":2}""", MapJsonTypeReference.of<String, Int>())
        assertEquals(0x1, map["a"])
        assertEquals(0x2, map["b"])
    }

    @Test
    fun isValidJsonChecksFormat() {
        assertTrue(api.isValidJson("""{"a":1}"""))
        assertTrue(api.isValidJson("[1,2,3]"))
        assertFalse(api.isValidJson("{a:1}"))
        assertFalse(api.isValidJson("not json"))
    }

    @Test
    fun mergeOverridesFieldsFromLaterObjects() {
        val merged = api.merge("""{"a":1,"b":2}""", """{"b":3,"c":4}""")
        val node = api.parseJsonItem(merged)
        assertEquals(0x1, node.getField("a").asNumber().toInt())
        assertEquals(0x3, node.getField("b").asNumber().toInt())
        assertEquals(0x4, node.getField("c").asNumber().toInt())
    }

    @Test
    fun getNodeValueNavigatesObjectsAndArrays() {
        val json = """{"user":{"name":"x","tags":["a","b"]}}"""
        assertEquals("x", api.getNodeValue(json, "user.name"))
        assertEquals("b", api.getNodeValue(json, "user.tags.1"))
        assertNull(api.getNodeValue(json, "user.missing"))
        assertNull(api.getNodeValue(json, "user.tags.9"))
    }

    @Test
    fun getNodeValueHandlesNullAndMissing() {
        val json = """{"a":null}"""
        assertNull(api.getNodeValue(json, "a"))
        assertNull(api.getNodeValue("not json", "a"))
    }

    @Test
    fun updateNodeValueCreatesMissingStructure() {
        // 对象字段不存在时新增
        val created = api.updateNodeValue("""{"a":1}""", "b.c", 0x2)
        assertEquals("""{"a":1,"b":{"c":2}}""", created)
        // 数组越界时补 null
        val extended = api.updateNodeValue("""{"a":[1]}""", "a.2", 0x3)
        assertEquals("""{"a":[1,null,3]}""", extended)
        // 覆盖已有节点
        val replaced = api.updateNodeValue("""{"a":1}""", "a", """{"x":true}""")
        assertEquals("""{"a":{"x":true}}""", replaced)
    }

    @Test
    fun updateNodeValueReturnsOriginalWhenNotSettable() {
        val json = """{"a":1}"""
        // 父节点不是对象/数组时返回原 JSON
        assertEquals(json, api.updateNodeValue(json, "a.x", 0x2))
        // 根路径替换
        assertEquals("[1,2]", api.updateNodeValue(json, "", "[1,2]"))
    }

    @Test
    fun convertFromStringAndJsonItem() {
        val fromText = api.convert("""{"name":"c","age":5}""", User::class)
        assertEquals(User("c", 0x5), fromText)

        val item = api.parseJsonItem("""{"name":"d","age":6}""")
        val fromItem = api.convert(item, JsonTypeReference.of<User>())
        assertEquals(User("d", 0x6), fromItem)
    }

    @Test
    fun parseJsonItemBuildsTreeModel() {
        val item = api.parseJsonItem("""{"name":"x","tags":["a","b"],"ok":true,"score":1.5,"nil":null}""")

        assertTrue(item.isObject())
        assertEquals("x", item.getField("name").asString())
        assertTrue(item.getField("tags").isArray())
        assertEquals("b", item.getField("tags").getIndex(0x1).asString())
        assertTrue(item.getField("ok").asBoolean())
        assertEquals("1.5", item.getField("score").asNumber().numberString)
        assertTrue(item.getField("nil").isNull())
        assertNotNull(item.getField("missing"))
    }

    @Test
    fun parseFromRawSource() {
        val buffer = Buffer().apply { write("""{"name":"r","age":7}""".encodeToByteArray()) }

        assertEquals(User("r", 0x7), api.parse(buffer, JsonTypeReference.of<User>()))
    }

    @Test
    fun formatWriteToRawSink() {
        val buffer = Buffer()

        api.formatWrite(User("w", 0x9), buffer)

        assertEquals("""{"name":"w","age":9}""", buffer.readByteArray().decodeToString())
    }
}
