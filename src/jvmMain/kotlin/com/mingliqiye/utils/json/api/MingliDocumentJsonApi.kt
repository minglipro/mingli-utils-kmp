package com.mingliqiye.utils.json.api

import com.mingliqiye.document.core.ArrayNode
import com.mingliqiye.document.core.DocumentTypeReference
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NodeType
import com.mingliqiye.document.core.ObjectNode
import com.mingliqiye.document.format.json.JsonMapper
import com.mingliqiye.utils.exception.JsonException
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
import java.util.Base64
import java.util.LinkedHashMap
import kotlin.reflect.KClass

/**
 * 基于 `mingli-document` [JsonMapper] 的 [JsonApi] 实现。
 *
 * 该实现把 mingli-document 的 JSON 树（`Node`）适配为 mingli-utils 的
 * [JsonItem]，因此可以在不引入 Jackson / Gson / Fastjson2 的情况下使用
 * mingli-utils 的统一 JSON 门面。
 *
 * ### 使用示例
 * ```kotlin
 * val api = MingliDocumentJsonApi()
 * val user = api.parse("""{"name":"mingli"}""", User::class.java)
 * val json = api.format(user)
 * val node = api.parseJsonItem(json)
 * ```
 *
 * @constructor 使用默认 [JsonMapper] 创建实例。
 * @see JsonMapper
 * @see JsonApi
 */
class MingliDocumentJsonApi : JsonApi {
    /**
     * 内部使用的 JsonMapper 实例
     */
    private val mapper: JsonMapper

    /**
     * 使用默认 [JsonMapper] 创建实例。
     */
    constructor() {
        this.mapper = JsonMapper()
    }

    /**
     * 使用调用方提供的 [JsonMapper] 创建实例。
     *
     * @param mapper 已配置的 JSON Mapper
     */
    constructor(mapper: JsonMapper) {
        this.mapper = mapper
    }

    /**
     * 获取内部使用的 [JsonMapper]。
     *
     * @return 当前 JSON Mapper
     */
    fun getMapper(): JsonMapper = mapper

    /**
     * 将 JSON 字符串解析为指定类型。
     *
     * @param json JSON 字符串
     * @param clazz 目标类型
     * @param T 目标类型泛型
     * @return 解析结果
     * @throws JsonException 解析失败时抛出
     */
    override fun <T : Any> parse(json: String, clazz: Class<T>): T {
        val result: T? = try {
            mapper.parse(json, clazz)
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to ${clazz.simpleName}", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to ${clazz.simpleName}")
    }

    /**
     * 将 JSON 字符串解析为指定泛型类型。
     *
     * @param json JSON 字符串
     * @param type 目标类型引用
     * @param T 目标类型泛型
     * @return 解析结果
     * @throws JsonException 解析失败时抛出
     */
    override fun <T> parse(json: String, type: JsonTypeReference<T>): T {
        val result: T? = try {
            mapper.parse(json, DocumentTypeReference.of<T>(type.javaType()))
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to type: $type", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to type: $type")
    }

    /**
     * 将 UTF-8 字节数组解析为指定类型。
     *
     * @param json JSON 字节数组
     * @param clazz 目标类型
     * @param T 目标类型泛型
     * @return 解析结果
     */
    override fun <T : Any> parse(json: ByteArray, clazz: Class<T>): T = parse(String(json, Charsets.UTF_8), clazz)

    /**
     * 将 UTF-8 字节数组解析为指定泛型类型。
     *
     * @param json JSON 字节数组
     * @param type 目标类型引用
     * @param T 目标类型泛型
     * @return 解析结果
     */
    override fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T = parse(String(json, Charsets.UTF_8), type)

    /**
     * 将对象格式化为 JSON 字符串。
     *
     * @param obj 待格式化对象
     * @return JSON 字符串
     * @throws JsonException 格式化失败时抛出
     */
    override fun format(obj: Any): String = try {
        mapper.format(obj)
    } catch (e: Exception) {
        throw JsonException("Failed to format object to JSON string", e)
    }

    /**
     * 将对象格式化为带缩进的 JSON 字符串。
     *
     * @param obj 待格式化对象
     * @return 美化后的 JSON 字符串
     * @throws JsonException 格式化失败时抛出
     */
    override fun formatPretty(obj: Any): String = try {
        mapper.formatPretty(obj)
    } catch (e: Exception) {
        throw JsonException("Failed to format object to pretty JSON string", e)
    }

    /**
     * 判断字符串是否为合法 JSON。
     *
     * @param json 待验证字符串
     * @return 合法时返回 `true`
     */
    override fun isValidJson(json: String): Boolean = try {
        if (json.isBlank()) {
            false
        } else {
            mapper.readTree(json)
            true
        }
    } catch (_: Exception) {
        false
    }

    /**
     * 合并多个 JSON 对象字符串。
     *
     * 只合并顶层对象字段，后出现的同名字段覆盖先出现的字段。
     *
     * @param jsons JSON 字符串
     * @return 合并后的 JSON 字符串
     */
    override fun merge(vararg jsons: String): String {
        val result = LinkedHashMap<String, Node>()
        for (json in jsons) {
            try {
                val node = mapper.readTree(json)
                if (node is ObjectNode) {
                    result.putAll(node.asMap())
                }
            } catch (_: Exception) {
                // 与其它 JsonApi 实现保持一致：跳过非法输入。
            }
        }
        return try {
            mapper.format(ObjectNode.from(result))
        } catch (e: Exception) {
            throw JsonException("Failed to merge JSON strings", e)
        }
    }

    /**
     * 读取点号路径上的节点值。
     *
     * 支持对象字段与数组下标，例如 `user.name`、`items.0.id`；空路径返回根节点文本。
     *
     * @param json JSON 字符串
     * @param path 节点路径
     * @return 节点文本表示；不存在或为 JSON null 时返回 `null`
     * @throws JsonException JSON 解析失败时抛出
     */
    override fun getNodeValue(json: String, path: String): String? {
        return try {
            val root = mapper.readTree(json)
            if (path.isBlank()) {
                return nodeText(root)
            }
            var current: Node = root
            for (segment in path.split('.')) {
                current =
                    when (current) {
                        is ObjectNode -> current[segment] ?: return null

                        is ArrayNode -> {
                            val index = segment.toIntOrNull() ?: return null
                            if (index !in 0 until current.size) return null
                            current[index] ?: return null
                        }

                        else -> return null
                    }
            }
            nodeText(current)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to get node value", e)
        }
    }

    /**
     * 更新点号路径上的节点值，空路径表示替换整个根节点。
     *
     * 支持对象字段与数组下标；中间路径不存在或父节点不是对象/数组时原样返回输入 JSON；
     * 对象字段不存在时会新增该字段。
     *
     * @param json 原始 JSON 字符串
     * @param path 节点路径
     * @param newValue 新值
     * @return 更新后的 JSON 字符串
     * @throws JsonException JSON 解析或序列化失败时抛出
     */
    override fun updateNodeValue(json: String, path: String, newValue: Any): String {
        return try {
            val root = mapper.readTree(json)
            if (path.isBlank()) {
                return mapper.format(mapper.toNode(newValue))
            }
            val segments = path.split('.')
            val updated = replaceNode(root, segments, 0, mapper.toNode(newValue)) ?: return json
            mapper.format(updated)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to update node value", e)
        }
    }

    /**
     * 将文档节点转换为节点值文本。
     *
     * @param node 文档节点
     * @return 原始类型返回文本；对象/数组返回 JSON 文本；null 节点返回 null
     */
    private fun nodeText(node: Node): String? = when {
        node.isNull -> null
        node.isString -> node.asString()
        node.isNumber -> node.asNumber().raw
        node.isBoolean -> node.asBoolean().toString()
        else -> mapper.format(node)
    }

    /**
     * 将源对象转换为目标类型。
     *
     * @param source 源对象，支持 JSON 字符串、[Node]、[JsonItem] 或普通对象
     * @param destinationClass 目标类型
     * @param D 目标类型泛型
     * @return 转换结果
     */
    override fun <D : Any> convert(source: Any, destinationClass: Class<D>): D {
        val result: D? = try {
            mapper.fromNode(toNode(source), destinationClass)
        } catch (e: Exception) {
            throw JsonException("Failed to convert to ${destinationClass.simpleName}", e)
        }
        return result
            ?: throw JsonException(
                "Converted JSON value is null and cannot be converted to ${destinationClass.simpleName}",
            )
    }

    /**
     * 将源对象转换为目标泛型类型。
     *
     * @param source 源对象，支持 JSON 字符串、[Node]、[JsonItem] 或普通对象
     * @param destinationType 目标类型引用
     * @param D 目标类型泛型
     * @return 转换结果
     */
    override fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D {
        val result: D? = try {
            mapper.fromNode(toNode(source), DocumentTypeReference.of<D>(destinationType.javaType()))
        } catch (e: Exception) {
            throw JsonException("Failed to convert to type: $destinationType", e)
        }
        return result
            ?: throw JsonException("Converted JSON value is null and cannot be converted to type: $destinationType")
    }

    override fun <D : Any> convert(source: Any, destinationClass: KClass<D>): D = convert(source, destinationClass.java)

    override fun <T : Any> parse(json: String, kClass: KClass<T>): T = parse(json, kClass.java)

    override fun <T : Any> parse(json: ByteArray, kClass: KClass<T>): T = parse(json, kClass.java)

    override fun <T : Any> parseList(json: String, elementType: ListJsonTypeReference<T>): List<T> =
        parse(json, elementType)

    override fun <K : Any, V : Any> parseMap(
        json: String,
        typeReference: MapJsonTypeReference<K, V>,
    ): MutableMap<K, V> = parse(json, typeReference).toMutableMap()

    /**
     * 将 JSON 字符串解析为 [JsonItem] 树。
     *
     * @param json JSON 字符串
     * @return JSON 树
     * @throws JsonException 解析失败时抛出
     */
    override fun parseJsonItem(json: String): JsonItem = try {
        toJsonItem(mapper.readTree(json))
    } catch (e: Exception) {
        throw JsonException("Failed to parse JSON item", e)
    }

    /**
     * 将 UTF-8 字节数组解析为 [JsonItem] 树。
     *
     * @param byte JSON 字节数组
     * @return JSON 树
     */
    override fun parseJsonItem(byte: ByteArray): JsonItem = parseJsonItem(String(byte, Charsets.UTF_8))

    /**
     * 将外部传入的对象转换为 mingli-document 节点。
     *
     * 支持直接传入 [Node]、[JsonItem]、JSON 字符串或其他由 Mapper 处理的对象。
     *
     * @param source 源对象
     * @return 转换后的节点
     */
    private fun toNode(source: Any): Node = when (source) {
        is Node -> source

        is JsonItem -> mapper.toNode(jsonItemToValue(source))

        is String -> try {
            mapper.readTree(source)
        } catch (_: Exception) {
            mapper.toNode(source)
        }

        else -> mapper.toNode(source)
    }

    /**
     * 将 [JsonItem] 递归转换为 mingli-document 可接受的普通值。
     *
     * @param item 待转换的 JSON 元素
     * @return 对应的普通值（Map、List、基础类型或 null）
     */
    private fun jsonItemToValue(item: JsonItem): Any? = when {
        item.isNull() -> {
            null
        }

        item.isBoolean() -> {
            item.asBoolean()
        }

        item.isNumber() -> {
            item.asNumber().toBigDecimal()
        }

        item.isString() -> {
            item.asString()
        }

        item.isArray() -> {
            item.asArray().toList().map { jsonItemToValue(it) }
        }

        item.isObject() -> {
            val map = LinkedHashMap<String, Any?>()
            item.asObject().forEachObject { key, value -> map[key] = jsonItemToValue(value) }
            map
        }

        else -> {
            null
        }
    }

    /**
     * 递归替换指定路径上的节点。
     *
     * 对象字段不存在时会新增；数组下标必须已存在，中间路径不存在或父节点类型不符时返回 null。
     *
     * @param node 当前节点
     * @param segments 路径段列表
     * @param index 当前处理的路径段下标
     * @param newValue 新节点值
     * @return 替换后的新节点；路径不存在时返回 null
     */
    private fun replaceNode(node: Node, segments: List<String>, index: Int, newValue: Node): Node? {
        val segment = segments[index]
        val last = index == segments.lastIndex
        return when (node) {
            is ObjectNode -> {
                val map = LinkedHashMap(node.asMap())
                map[segment] =
                    if (last) {
                        newValue
                    } else {
                        replaceNode(node[segment] ?: return null, segments, index + 1, newValue) ?: return null
                    }
                ObjectNode.from(map)
            }

            is ArrayNode -> {
                val arrayIndex = segment.toIntOrNull() ?: return null
                if (arrayIndex !in 0 until node.size) {
                    return null
                }
                val list = node.asList().toMutableList()
                list[arrayIndex] =
                    if (last) {
                        newValue
                    } else {
                        replaceNode(list[arrayIndex], segments, index + 1, newValue) ?: return null
                    }
                ArrayNode.from(list)
            }

            else -> {
                null
            }
        }
    }
}

/**
 * 基于 mingli-document 对象节点的 [JsonObject]。
 *
 * @property node 对象节点
 */
class MingliDocumentJsonObject(val node: ObjectNode) : JsonObject() {
    /**
     * 根据字段名获取字段值，字段不存在时返回 [JsonNull]。
     *
     * @param name 字段名
     * @return 字段对应的 [JsonItem]
     */
    override fun getField(name: String): JsonItem = node[name]?.let(::toJsonItem) ?: JsonNull()

    /**
     * 遍历对象字段。
     *
     * @return 字段名到 [JsonItem] 的迭代器
     */
    override fun iteratorObject(): Iterator<Map.Entry<String, JsonItem>> {
        val iterator = node.entries().iterator()
        return object : Iterator<Map.Entry<String, JsonItem>> {
            override fun hasNext(): Boolean = iterator.hasNext()

            override fun next(): Map.Entry<String, JsonItem> {
                val entry = iterator.next()
                return object : Map.Entry<String, JsonItem> {
                    override val key: String get() = entry.key
                    override val value: JsonItem get() = toJsonItem(entry.value)
                }
            }
        }
    }
}

/**
 * 基于 mingli-document 数组节点的 [JsonArray]。
 *
 * @property node 数组节点
 */
class MingliDocumentJsonArray(val node: ArrayNode) : JsonArray() {
    /**
     * 根据索引获取数组元素，越界时返回 [JsonNull]。
     *
     * @param index 数组下标
     * @return 对应位置的 [JsonItem]
     */
    override fun getIndex(index: Int): JsonItem =
        if (index in 0 until node.size) toJsonItem(node[index]) else JsonNull()

    /**
     * 按序遍历数组元素。
     *
     * @return 带索引的 [JsonItem] 迭代器
     */
    override fun iteratorArray(): Iterator<IndexedValue<JsonItem>> =
        node.asList().mapIndexed { index, item -> IndexedValue(index, toJsonItem(item)) }.iterator()
}

/**
 * 将 mingli-document 节点转换为统一的 [JsonItem]。
 *
 * 二进制节点会被编码为 Base64 字符串。
 *
 * @param node 文档节点
 * @return 对应的 [JsonItem]
 */
private fun toJsonItem(node: Node): JsonItem = when (node.type) {
    NodeType.OBJECT -> MingliDocumentJsonObject(node.asObject())
    NodeType.ARRAY -> MingliDocumentJsonArray(node.asArray())
    NodeType.STRING -> JsonString(node.asString())
    NodeType.NUMBER -> JsonNumber(node.asNumber().raw)
    NodeType.BOOLEAN -> JsonBoolean(node.asBoolean())
    NodeType.BINARY -> JsonString(Base64.getEncoder().encodeToString(node.asBinary()))
    NodeType.NULL -> JsonNull()
}
