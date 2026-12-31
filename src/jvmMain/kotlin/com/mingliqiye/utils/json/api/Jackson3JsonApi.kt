package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.exception.JsonException
import com.mingliqiye.utils.json.api.JackSon3JsonItem.Companion.getJsonItem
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
import com.mingliqiye.utils.json.api.type.from
import kotlinx.io.Buffer
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.node.ArrayNode
import tools.jackson.databind.node.JsonNodeType
import tools.jackson.databind.node.ObjectNode
import java.lang.reflect.Type
import kotlin.reflect.KClass

/**
 * 基于Jackson3的JSON处理实现类，提供JSON字符串解析、格式化、合并、节点操作等功能。
 *
 * 节点路径操作（[getNodeValue]、[updateNodeValue]）使用点号路径（如"user.name"），
 * 同时兼容 JSON Pointer 风格路径（如"/user/name"）。
 * ObjectMapper支持直接持有，也支持通过get/set回调间接访问外部实例。
 */
class Jackson3JsonApi : JsonApi {
    /**
     * ObjectMapper的获取回调，默认返回内部持有的实例
     */
    var get: () -> ObjectMapper = { _prObjectMapper!! }

    /**
     * ObjectMapper的设置回调，默认写入内部持有的实例
     */
    var set: (ObjectMapper) -> Unit = { _prObjectMapper = it }

    /**
     * 内部直接持有的 ObjectMapper 实例；通过回调构造时可能为 null
     */
    @Suppress("ktlint:standard:backing-property-naming")
    private var _prObjectMapper: ObjectMapper? = null

    /**
     * 当前使用的ObjectMapper实例，读写均通过[get]/[set]回调转发
     */
    var objectMapper: ObjectMapper
        get() = get()
        private set(value) = set(value)

    /**
     * 使用指定的ObjectMapper构造实例
     *
     * @param objectMapper 自定义的ObjectMapper实例
     */
    constructor(objectMapper: ObjectMapper) {
        _prObjectMapper = objectMapper
    }

    /**
     * 使用获取/设置回调构造实例，ObjectMapper由外部管理
     *
     * @param get ObjectMapper的获取回调
     * @param set ObjectMapper的设置回调
     */
    constructor(
        get: () -> ObjectMapper,
        set: (ObjectMapper) -> Unit,
    ) {
        this.get = get
        this.set = set
    }

    /**
     * 使用默认的ObjectMapper构造实例。
     *
     * 默认 Mapper 不注册 Kotlin 模块，并保留 Jackson 默认的未知字段严格校验；
     * 解析 Kotlin data class 或需要与 Gson/FastJson2 一样忽略未知字段时，
     * 请传入自定义 ObjectMapper。
     */
    constructor() {
        _prObjectMapper = ObjectMapper()
    }

    /**
     * 将 JSON 字符串解析为指定类型的对象。
     *
     * @param json JSON 字符串
     * @param clazz 目标类型
     * @param T 目标类型泛型
     * @return 解析后的对象
     * @throws JsonException 解析失败时抛出
     */
    override fun <T : Any> parse(json: String, clazz: Class<T>): T {
        val result: T? = try {
            objectMapper.readValue(json, clazz)
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to ${clazz.simpleName}", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to ${clazz.simpleName}")
    }

    override fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T {
        val result: T? = try {
            objectMapper.readValue(
                json,
                object : TypeReference<T>() {
                    override fun getType(): Type = type.javaType()
                },
            )
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to type: $type", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to type: $type")
    }

    /**
     * 将 JSON 字符串解析为指定泛型类型的对象。
     *
     * @param json JSON 字符串
     * @param type 泛型类型引用
     * @param T 目标类型泛型
     * @return 解析后的对象
     * @throws JsonException 解析失败时抛出
     */
    override fun <T> parse(json: String, type: JsonTypeReference<T>): T {
        val result: T? = try {
            objectMapper.readValue(
                json,
                object : TypeReference<T>() {
                    override fun getType(): Type = type.javaType()
                },
            )
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to type: $type", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to type: $type")
    }

    override fun <T : Any> parse(json: String, kClass: KClass<T>): T = parse(json, kClass.java)

    override fun <T : Any> parse(json: ByteArray, kClass: KClass<T>): T = parse(json, kClass.java)

    /**
     * 将对象序列化为紧凑 JSON 字符串。
     *
     * @param obj 待序列化对象
     * @return JSON 字符串
     * @throws JsonException 序列化失败时抛出
     */
    override fun format(obj: Any): String {
        try {
            return objectMapper.writeValueAsString(obj)
        } catch (e: Exception) {
            throw JsonException("Failed to format object to JSON: ${obj.javaClass.simpleName}", e)
        }
    }

    /**
     * 将对象序列化为带缩进和换行的美化 JSON 字符串。
     *
     * @param obj 待序列化对象
     * @return 美化后的 JSON 字符串
     * @throws JsonException 序列化失败时抛出
     */
    override fun formatPretty(obj: Any): String {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj)
        } catch (e: Exception) {
            throw JsonException("Failed to format object to pretty JSON: ${obj.javaClass.simpleName}", e)
        }
    }

    override fun <T : Any> parseList(json: String, elementType: ListJsonTypeReference<T>): List<T> =
        parse(json, elementType as JsonTypeReference<List<T>>)

    override fun <T : Any> parseList(json: String, elementType: Class<T>): List<T> =
        parseList(json, ListJsonTypeReference.from(elementType.kotlin))

    override fun <K : Any, V : Any> parseMap(
        json: String,
        typeReference: MapJsonTypeReference<K, V>,
    ): MutableMap<K, V> = parse(json, typeReference).toMutableMap()

    override fun <K : Any, V : Any> parseMap(json: String, keyType: Class<K>, valueType: Class<V>): MutableMap<K, V> =
        parse(json, MapJsonTypeReference.from(keyType.kotlin, valueType.kotlin)).toMutableMap()

    /**
     * 判断字符串是否为有效 JSON。
     *
     * @param json 待验证字符串
     * @return 有效返回 true，否则返回 false
     */
    override fun isValidJson(json: String): Boolean = try {
        if (json.isBlank()) {
            false
        } else {
            val node = objectMapper.readerFor(JsonNode::class.java).with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .readTree(json)
            node != null && !node.isMissingNode
        }
    } catch (_: Exception) {
        false
    }

    /**
     * 合并多个 JSON 对象字符串。
     *
     * 仅做顶层浅合并，后出现的同名字段覆盖先出现的字段；非法 JSON 或非对象 JSON 会被忽略，
     * 无参数时返回空对象 `{}`。
     */
    override fun merge(vararg jsons: String): String {
        try {
            if (jsons.isEmpty()) return "{}"

            val resultNode = objectMapper.createObjectNode()

            for (json in jsons) {
                try {
                    val node = objectMapper.readTree(json)
                    if (node is ObjectNode) {
                        resultNode.setAll(node)
                    }
                } catch (_: Exception) {
                    // 与其他实现保持一致：忽略非法 JSON 或非对象 JSON
                }
            }

            return objectMapper.writeValueAsString(resultNode)
        } catch (e: Exception) {
            throw JsonException("Failed to merge JSON objects", e)
        }
    }

    /**
     * 按路径读取节点值。
     *
     * 支持点号路径（如 `user.name`、`items.0.id`）和 JSON Pointer 风格路径（如 `/user/name`）。
     * 空路径或 `/` 表示根节点；节点缺失或为 JSON null 时返回 null。
     *
     * @param json JSON 字符串
     * @param path 节点路径
     * @return 节点文本；容器节点返回其 JSON 文本，节点缺失或为 JSON null 时返回 null
     * @throws JsonException JSON 解析失败时抛出
     */
    override fun getNodeValue(json: String, path: String): String? {
        try {
            val rootNode: JsonNode =
                objectMapper.readTree(json)?.takeUnless { it.isMissingNode } ?: throw JsonException("JSON is empty")
            var current: JsonNode = rootNode
            for (part in parsePathSegments(path)) {
                current = child(current, part) ?: return null
                if (current.isNull) {
                    return null
                }
            }
            return nodeText(current)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to get node value at path: $path", e)
        }
    }

    /**
     * 按路径更新节点值。
     *
     * 支持点号路径和 JSON Pointer 风格路径；空路径（或 `/`）表示替换整个根节点。
     * 支持对象字段与数组下标；中间路径不存在或父节点不是对象/数组时返回原始 JSON 字符串；
     * 对象字段不存在时会新增该字段。
     *
     * @param json 原始 JSON 字符串
     * @param path 节点路径
     * @param newValue 新值
     * @return 更新后的 JSON 字符串
     * @throws JsonException 解析或序列化失败时抛出
     */
    override fun updateNodeValue(json: String, path: String, newValue: Any): String {
        try {
            val rootNode: JsonNode =
                objectMapper.readTree(json)?.takeUnless { it.isMissingNode } ?: throw JsonException("JSON is empty")
            val parts = parsePathSegments(path)
            if (parts.isEmpty()) {
                return objectMapper.writeValueAsString(newValue)
            }
            var current: JsonNode = rootNode
            for (i in 0 until parts.size - 1) {
                current = child(current, parts[i]) ?: return json
            }
            val key = parts.last()
            val valueNode = objectMapper.valueToTree<JsonNode>(newValue)
            when (current) {
                is ObjectNode -> {
                    current.replace(key, valueNode)
                }

                is ArrayNode -> {
                    val index = key.toIntOrNull() ?: return json
                    if (index !in 0 until current.size()) {
                        return json
                    }
                    current.set(index, valueNode)
                }

                else -> {
                    return json
                }
            }
            return objectMapper.writeValueAsString(rootNode)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to update node value at path: $path", e)
        }
    }

    override fun <D : Any> convert(source: Any, destinationClass: KClass<D>): D = convert(source, destinationClass.java)

    /**
     * 将路径解析为路径段列表。
     *
     * 以 `/` 开头的路径按 JSON Pointer 风格解析，并支持 `~1` => `/`、`~0` => `~` 转义；
     * 其余路径按点号分隔解析。空路径或 `/` 返回空列表，表示根节点。
     *
     * @param path 节点路径
     * @return 路径段列表
     */
    private fun parsePathSegments(path: String): List<String> = when {
        path.isBlank() -> emptyList()

        path.startsWith("/") -> path.split('/').filter { it.isNotEmpty() }.map {
            it.replace("~1", "/").replace("~0", "~")
        }

        else -> path.split('.')
    }

    /**
     * 读取对象字段或数组下标对应的子节点。
     *
     * @param node 当前节点
     * @param part 字段名或数组下标
     * @return 子节点；节点不存在时返回 null
     */
    private fun child(node: JsonNode, part: String): JsonNode? = when {
        node.isObject -> node.get(part)

        node.isArray -> part.toIntOrNull()?.let { index ->
            if (index in 0 until node.size()) node.get(index) else null
        }

        else -> null
    }

    /**
     * 将节点转换为文本表示。
     *
     * 原始值节点返回文本，对象/数组返回 JSON 文本，JSON null 或缺失节点返回 null。
     *
     * @param node 节点
     * @return 文本表示或 null
     */
    private fun nodeText(node: JsonNode): String? = when {
        node.isNull || node.isMissingNode -> null
        node.isValueNode -> node.asString()
        else -> node.toString()
    }

    /**
     * 将任意对象转换为指定类型。
     *
     * @param source 源对象
     * @param destinationClass 目标类型
     * @param D 目标类型泛型
     * @return 转换后的对象
     * @throws JsonException 转换失败时抛出
     */
    override fun <D : Any> convert(source: Any, destinationClass: Class<D>): D {
        val normalized = normalizeConvertSource(source)
        val result: D? = try {
            objectMapper.convertValue(normalized, destinationClass)
        } catch (e: Exception) {
            throw JsonException(
                "Failed to convert from ${source.javaClass.simpleName} to ${destinationClass.simpleName}",
                e,
            )
        }
        return result ?: throw JsonException(
            "Converted JSON value is null and cannot be converted to ${destinationClass.simpleName}",
        )
    }

    /**
     * 将任意对象转换为指定泛型类型。
     *
     * @param source 源对象
     * @param destinationType 目标泛型类型引用
     * @param D 目标类型泛型
     * @return 转换后的对象
     * @throws JsonException 转换失败时抛出
     */
    override fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D {
        val normalized = normalizeConvertSource(source)
        val result: D? = try {
            objectMapper.convertValue(
                normalized,
                object : TypeReference<D>() {
                    override fun getType(): Type = destinationType.javaType()
                },
            )
        } catch (e: Exception) {
            throw JsonException("Failed to convert from ${source.javaClass.simpleName} to type: $destinationType", e)
        }
        return result
            ?: throw JsonException("Converted JSON value is null and cannot be converted to type: $destinationType")
    }

    /**
     * 将JSON字符串解析为JsonItem对象，解析失败时包装为JsonException抛出
     */
    override fun parseJsonItem(json: String): JsonItem {
        try {
            return getJsonItem(objectMapper.readTree(json))
        } catch (e: Exception) {
            throw JsonException("Failed to parseJsonItem", e)
        }
    }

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
}

/**
 * 基于Jackson3的JsonItem标记实现类，通过伴生对象工厂方法创建具体的JsonItem
 */
class JackSon3JsonItem : JsonItem {
    /**
     * 伴生对象，提供JsonNode到JsonItem的工厂方法
     */
    companion object {
        /**
         * 根据JsonNode的节点类型创建对应的JsonItem实例
         *
         * @param node Jackson3的JsonNode节点
         * @return 与节点类型对应的JsonItem实例
         * @throws IllegalStateException 当节点类型未知时抛出
         */
        fun getJsonItem(node: JsonNode): JsonItem = when (node.nodeType) {
            JsonNodeType.OBJECT -> JackSon3JsonObject(node)
            JsonNodeType.ARRAY -> JackSon3JsonArray(node)
            JsonNodeType.BOOLEAN -> JackSon3JsonBoolean(node)
            JsonNodeType.NULL -> JsonNull()
            JsonNodeType.NUMBER -> JackSon3JsonNumber(node)
            JsonNodeType.STRING -> JackSon3JsonString(node)
            else -> throw IllegalStateException("unknown type ${node.nodeType}")
        }
    }
}

/**
 * 基于Jackson3节点的JSON数字类型
 *
 * @param node 数字类型的JsonNode节点
 */
class JackSon3JsonNumber(node: JsonNode) : JsonNumber(node.asString())

/**
 * 基于Jackson3节点的JSON布尔类型
 *
 * @param node 布尔类型的JsonNode节点
 */
class JackSon3JsonBoolean(node: JsonNode) : JsonBoolean(node.asBoolean())

/**
 * 基于Jackson3节点的JSON字符串类型
 *
 * @param node 字符串类型的JsonNode节点
 */
class JackSon3JsonString(node: JsonNode) : JsonString(node.asString())

/**
 * 基于Jackson3节点的JSON数组类型
 *
 * @property node 数组类型的JsonNode节点
 */
class JackSon3JsonArray(val node: JsonNode) : JsonArray() {
    /**
     * 根据索引获取数组元素，越界时返回 [JsonNull]。
     *
     * @param index 数组下标
     * @return 对应位置的 [JsonItem]
     */
    override fun getIndex(index: Int): JsonItem =
        if (index in 0 until node.size()) JackSon3JsonItem.getJsonItem(node.get(index)) else JsonNull()

    /**
     * 按序遍历数组元素。
     *
     * @return 带索引的 [JsonItem] 迭代器
     */
    override fun iteratorArray(): Iterator<IndexedValue<JsonItem>> {
        val iteet = node.iterator().withIndex()
        return object : Iterator<IndexedValue<JsonItem>> {
            override fun next(): IndexedValue<JsonItem> {
                val it = iteet.next()
                return IndexedValue(it.index, getJsonItem(it.value))
            }

            override fun hasNext(): Boolean = iteet.hasNext()
        }
    }
}

/**
 * 基于Jackson3节点的JSON对象类型
 *
 * @property node 对象类型的JsonNode节点
 */
class JackSon3JsonObject(val node: JsonNode) : JsonObject() {
    /**
     * 根据字段名获取字段值，字段不存在时返回 [JsonNull]。
     *
     * @param name 字段名
     * @return 字段对应的 [JsonItem]
     */
    override fun getField(name: String): JsonItem {
        val field = node.get(name) ?: return JsonNull()
        return JackSon3JsonItem.getJsonItem(field)
    }

    /**
     * 遍历对象字段。
     *
     * @return 字段名到 [JsonItem] 的迭代器
     */
    override fun iteratorObject(): Iterator<Map.Entry<String, JsonItem>> {
        return object : Iterator<Map.Entry<String, JsonItem>> {
            val it = node.properties().iterator()

            override fun next(): Map.Entry<String, JsonItem> {
                val utem = it.next()
                return object : Map.Entry<String, JsonItem> {
                    override val key: String
                        get() = utem.key
                    override val value: JsonItem
                        get() = JackSon3JsonItem.getJsonItem(utem.value)
                }
            }

            override fun hasNext(): Boolean = it.hasNext()
        }
    }
}

/**
 * 将统一的 JSON 树转换为可由各 JSON 库继续转换的普通值。
 */
internal fun jsonItemToPlainValue(item: JsonItem): Any? = when {
    item.isNull() -> null

    item.isBoolean() -> item.asBoolean()

    item.isNumber() -> item.asNumber().toBigDecimal()

    item.isString() -> item.asString()

    item.isArray() -> item.asArray().toList().map { jsonItemToPlainValue(it) }

    item.isObject() -> {
        val map = LinkedHashMap<String, Any?>()
        item.asObject().forEachObject { key, value -> map[key] = jsonItemToPlainValue(value) }
        map
    }

    else -> null
}

/**
 * 统一 convert 的源对象：JSON 字符串按 JSON 文本解析，[JsonItem] 展开为普通值。
 *
 * 字符串不是合法 JSON 时按普通字符串值处理，以兼容把 String 作为普通对象转换的场景。
 */
internal fun JsonApi.normalizeConvertSource(source: Any): Any? = when (source) {
    is JsonItem -> jsonItemToPlainValue(source)

    is String -> try {
        jsonItemToPlainValue(parseJsonItem(source))
    } catch (_: JsonException) {
        source
    }

    else -> source
}
