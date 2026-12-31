package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.tree.JsonArray
import com.mingliqiye.utils.json.api.tree.JsonBoolean
import com.mingliqiye.utils.json.api.tree.JsonItem
import com.mingliqiye.utils.json.api.tree.JsonNull
import com.mingliqiye.utils.json.api.tree.JsonNumber
import com.mingliqiye.utils.json.api.tree.JsonObject
import com.mingliqiye.utils.json.api.tree.JsonString
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import kotlinx.io.Buffer
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlinx.serialization.json.JsonArray as SerialJsonArray
import kotlinx.serialization.json.JsonNull as SerialJsonNull
import kotlinx.serialization.json.JsonObject as SerialJsonObject

/**
 * 基于 kotlinx-serialization 的 [JsonApi] 实现，适用于 Kotlin Multiplatform 的全部目标平台。
 *
 * 类型解析以 [JsonTypeReference] 持有的 [KType] 为桥梁获取 kotlinx-serialization 的
 * KSerializer，天然支持泛型（如 List<User>、Map<String, User>）。
 *
 * 使用示例：
 * ```
 * val api = KotlinxJsonApi()
 * val users = api.parse(jsonText, JsonTypeReference.of<List<User>>())
 * val text = api.format(user)
 * ```
 *
 * 限制说明：
 * - [format] 依赖运行时类型查找序列化器，只支持标注了 @Serializable 的类实例
 *   （以及 JsonElement / JsonItem 值）；泛型集合请使用带 [JsonTypeReference] 的转换方法。
 * - 对象/数组写入 [JsonTypeReference] 泛型信息，解析结果与具体实现一致。
 *
 * @param json 底层的 kotlinx-serialization Json 配置，默认使用 [Json.Default]
 */
@OptIn(ExperimentalSerializationApi::class, InternalSerializationApi::class)
class KotlinxJsonApi(private val json: Json = Json.Default) : JsonApi {

    /** 美化输出的 Json 配置，与 [json] 共享除 prettyPrint 外的全部选项。 */
    private val prettyJson: Json by lazy { Json(json) { prettyPrint = true } }

    @Suppress("UNCHECKED_CAST")
    override fun <T> parse(json: String, type: JsonTypeReference<T>): T =
        this.json.decodeFromString(serializerFor(type.type), json) as T

    override fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T = parse(json.decodeToString(), type)

    override fun <T : Any> parse(json: String, kClass: KClass<T>): T =
        this.json.decodeFromString(kClass.serializer(), json)

    override fun <T : Any> parse(json: ByteArray, kClass: KClass<T>): T = parse(json.decodeToString(), kClass)

    override fun <T : Any> parseList(json: String, elementType: ListJsonTypeReference<T>): List<T> =
        parse(json, elementType)

    override fun <K : Any, V : Any> parseMap(
        json: String,
        typeReference: MapJsonTypeReference<K, V>,
    ): MutableMap<K, V> = parse(json, typeReference).toMutableMap()

    override fun format(obj: Any): String = json.encodeToString(serializerForValue(obj), obj)

    override fun formatPretty(obj: Any): String = prettyJson.encodeToString(serializerForValue(obj), obj)

    override fun isValidJson(json: String): Boolean = try {
        this.json.parseToJsonElement(json)
        true
    } catch (e: Exception) {
        false
    }

    override fun merge(vararg jsons: String): String {
        val merged = LinkedHashMap<String, JsonElement>()
        for (text in jsons) {
            val element = try {
                json.parseToJsonElement(text)
            } catch (e: Exception) {
                continue
            }
            if (element is SerialJsonObject) {
                for ((key, value) in element) {
                    merged[key] = value
                }
            }
        }
        return SerialJsonObject(merged).toString()
    }

    override fun getNodeValue(json: String, path: String): String? {
        val element = try {
            this.json.parseToJsonElement(json)
        } catch (e: Exception) {
            return null
        }
        val node = navigate(element, path) ?: return null
        return when (node) {
            SerialJsonNull -> null
            is JsonPrimitive -> node.content
            else -> node.toString()
        }
    }

    override fun updateNodeValue(json: String, path: String, newValue: Any): String {
        val element = try {
            this.json.parseToJsonElement(json)
        } catch (e: Exception) {
            return json
        }
        val newElement = newValue.toJsonElement()
        if (path.isEmpty()) {
            return newElement.toString()
        }
        val updated = setAtPath(element, path, newElement) ?: return json
        return updated.toString()
    }

    override fun <D : Any> convert(source: Any, destinationClass: KClass<D>): D =
        json.decodeFromJsonElement(destinationClass.serializer(), source.toJsonElement())

    @Suppress("UNCHECKED_CAST")
    override fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D =
        json.decodeFromJsonElement(serializerFor(destinationType.type), source.toJsonElement()) as D

    override fun parseJsonItem(json: String): JsonItem = this.json.parseToJsonElement(json).toJsonItem()

    override fun <T> parse(rawSource: RawSource, typeReference: JsonTypeReference<T>): T =
        parse(rawSource.buffered().readByteArray(), typeReference)

    override fun <T> parse(path: Path, typeReference: JsonTypeReference<T>): T =
        SystemFileSystem.source(path).buffered().use { parse(it.readByteArray(), typeReference) }

    override fun formatWrite(obj: Any?, rawSink: RawSink) {
        val bytes = if (obj == null) "null".encodeToByteArray() else formatBytes(obj)
        val buffer = Buffer().apply { write(bytes) }
        rawSink.write(buffer, buffer.size)
    }

    override fun formatWrite(obj: Any?, file: Path) {
        SystemFileSystem.sink(file).buffered().use { formatWrite(obj, it) }
    }

    // ----------------------------------------------------------------------------------
    // 内部实现
    // ----------------------------------------------------------------------------------

    /** 将 KType 转换为 kotlinx-serialization 的序列化器。 */
    private fun serializerFor(type: KType): KSerializer<Any?> = json.serializersModule.serializer(type)

    /** 根据值的运行时类型查找序列化器（仅支持 @Serializable 类实例）。 */
    @Suppress("UNCHECKED_CAST")
    private fun serializerForValue(value: Any): KSerializer<Any?> =
        (value::class as KClass<Any>).serializer() as KSerializer<Any?>

    /** 将任意 Kotlin 值转换为 JsonElement（JSON 文本、JsonItem、JsonElement、@Serializable 对象）。 */
    private fun Any?.toJsonElement(): JsonElement = when (this) {
        null -> SerialJsonNull

        is JsonElement -> this

        is JsonObject -> SerialJsonObject(toMap().mapValues { it.value.toJsonElement() })

        is JsonArray -> SerialJsonArray(toList().map { it.toJsonElement() })

        is JsonString -> JsonPrimitive(value)

        is JsonBoolean -> JsonPrimitive(value)

        is JsonNumber -> numberString.toLongOrNull()?.let { JsonPrimitive(it) }
            ?: numberString.toDoubleOrNull()?.let { JsonPrimitive(it) }
            ?: JsonPrimitive(numberString)

        is String -> try {
            json.parseToJsonElement(this)
        } catch (e: Exception) {
            JsonPrimitive(this)
        }

        is Boolean -> JsonPrimitive(this)

        is Number -> JsonPrimitive(this)

        else -> json.encodeToJsonElement(serializerForValue(this), this)
    }

    /** 将 JsonElement 转换为 tree 模型 JsonItem。 */
    private fun JsonElement.toJsonItem(): JsonItem = when (this) {
        SerialJsonNull -> JsonNull()

        is SerialJsonObject -> KotlinxJsonObject(
            LinkedHashMap<String, JsonItem>().also { map ->
                entries.forEach { map[it.key] = it.value.toJsonItem() }
            },
        )

        is SerialJsonArray -> KotlinxJsonArray(map { it.toJsonItem() }.toMutableList())

        is JsonPrimitive -> when {
            isString -> JsonString(content)
            content == "true" || content == "false" -> JsonBoolean(content == "true")
            else -> JsonNumber(content)
        }
    }

    /** 按点路径导航（数字段为数组下标），路径为空返回根节点。 */
    private fun navigate(root: JsonElement, path: String): JsonElement? {
        var current: JsonElement? = root
        for (segment in path.split('.')) {
            current = when (val node = current) {
                is SerialJsonObject -> node[segment]
                is SerialJsonArray -> segment.toIntOrNull()?.let { node.getOrNull(it) }
                else -> null
            } ?: return null
        }
        return current
    }

    /**
     * 在 JSON 树中设置路径节点的值，返回新的根元素；
     * 中间路径不存在时自动创建骨架，父节点不是对象/数组时返回 null。
     */
    private fun setAtPath(node: JsonElement, path: String, value: JsonElement): JsonElement? {
        if (path.isEmpty()) {
            return value
        }
        val dot = path.indexOf('.')
        val segment = if (dot < 0x0) path else path.substring(0x0, dot)
        val rest = if (dot < 0x0) "" else path.substring(dot + 0x1)
        return when (node) {
            is SerialJsonObject -> {
                val existing = node[segment]
                val child = if (existing == null) {
                    buildSkeleton(rest, value)
                } else {
                    setAtPath(existing, rest, value) ?: return null
                }
                SerialJsonObject(node.toMutableMap().apply { put(segment, child) })
            }

            is SerialJsonArray -> {
                val index = segment.toIntOrNull() ?: return null
                if (index < 0x0) return null
                val list = node.toMutableList()
                if (index < list.size) {
                    val child = setAtPath(list[index], rest, value) ?: return null
                    list[index] = child
                } else {
                    if (rest.isNotEmpty()) return null
                    while (list.size < index) {
                        list.add(SerialJsonNull)
                    }
                    list.add(value)
                }
                SerialJsonArray(list)
            }

            else -> null
        }
    }

    /** 为剩余路径构建中间骨架（数字段为数组、其余为对象）。 */
    private fun buildSkeleton(path: String, leaf: JsonElement): JsonElement {
        if (path.isEmpty()) {
            return leaf
        }
        val dot = path.indexOf('.')
        val segment = if (dot < 0x0) path else path.substring(0x0, dot)
        val rest = if (dot < 0x0) "" else path.substring(dot + 0x1)
        val child = buildSkeleton(rest, leaf)
        return if (segment.toIntOrNull() != null) {
            SerialJsonArray(listOf(child))
        } else {
            SerialJsonObject(mapOf(segment to child))
        }
    }

    /** JsonObject 的具体实现：以 LinkedHashMap 存储字段。 */
    private class KotlinxJsonObject(private val map: LinkedHashMap<String, JsonItem>) : JsonObject() {
        override fun iteratorObject(): Iterator<Map.Entry<String, JsonItem>> = map.entries.iterator()
        override fun getField(name: String): JsonItem = map[name] ?: JsonNull()
    }

    /** JsonArray 的具体实现：以 MutableList 存储元素。 */
    private class KotlinxJsonArray(private val list: MutableList<JsonItem>) : JsonArray() {
        override fun iteratorArray(): Iterator<IndexedValue<JsonItem>> = list.withIndex().iterator()
        override fun getIndex(index: Int): JsonItem = list.getOrNull(index) ?: JsonNull()
    }
}
