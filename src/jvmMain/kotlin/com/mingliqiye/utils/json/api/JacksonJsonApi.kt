package com.mingliqiye.utils.json.api

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.ObjectReader
import com.fasterxml.jackson.databind.node.ArrayNode
import com.fasterxml.jackson.databind.node.JsonNodeType
import com.fasterxml.jackson.databind.node.ObjectNode
import com.mingliqiye.utils.exception.JsonException
import com.mingliqiye.utils.json.api.JackSonJsonItem.Companion.getJsonItem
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
import kotlin.reflect.KClass

/**
 * 基于Jackson的JSON处理实现类，提供JSON字符串解析、格式化、合并、节点操作等功能。
 */
class JacksonJsonApi : JsonApi {
    /**
     * 内部使用的 ObjectMapper 实例
     */
    private val objectMapper: ObjectMapper

    /**
     * 使用默认的ObjectMapper构造实例。
     *
     * 默认 Mapper 不注册 Kotlin 模块，并保留 Jackson 默认的未知字段严格校验；
     * 解析 Kotlin data class 或需要与 Gson/FastJson2 一样忽略未知字段时，
     * 请传入自定义 ObjectMapper。
     */
    constructor() {
        this.objectMapper = ObjectMapper()
    }

    /**
     * 获取内部使用的ObjectMapper实例
     *
     * @return 当前的ObjectMapper实例
     */
    fun getObjectMapper() = objectMapper

    /**
     * 使用指定的ObjectMapper构造实例
     *
     * @param objectMapper 自定义的ObjectMapper实例
     */
    constructor(objectMapper: ObjectMapper) {
        this.objectMapper = objectMapper
    }

    /**
     * 将JSON字符串解析为指定类型的对象
     *
     * @param json  待解析的JSON字符串
     * @param clazz 目标对象类型
     * @param <T>   泛型参数，表示目标对象类型
     * @return 解析后的对象
     * @throws JsonException 当解析失败时抛出异常
     */
    override fun <T : Any> parse(json: String, clazz: Class<T>): T {
        val result: T? = try {
            objectMapper.readValue(json, clazz)
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON string", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to ${clazz.simpleName}")
    }

    /**
     * 将JSON字符串解析为复杂泛型结构的对象（如List、Map等）
     *
     * @param json JSON字符串
     * @param type 泛型类型引用
     * @param <T>  泛型参数，表示目标对象类型
     * @return 解析后的对象
     * @throws JsonException 当解析失败时抛出异常
     */
    override fun <T> parse(json: String, type: JsonTypeReference<T>): T {
        val result: T? = try {
            val reader: ObjectReader =
                objectMapper.readerFor(
                    objectMapper.constructType(type.javaType()),
                )
            reader.readValue(json)
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON string", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to $type")
    }

    /**
     * 将 UTF-8 字节数组解析为指定泛型类型的对象。
     *
     * @param json JSON 字节数组
     * @param type 泛型类型引用
     * @param T 目标类型泛型
     * @return 解析后的对象
     * @throws JsonException 解析失败时抛出
     */
    override fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T = parse(String(json, Charsets.UTF_8), type)

    /**
     * 将对象格式化为JSON字符串
     *
     * @return 格式化后的JSON字符串
     * @throws JsonException 当格式化失败时抛出异常
     */
    override fun format(obj: Any): String = try {
        objectMapper.writeValueAsString(obj)
    } catch (e: Exception) {
        throw JsonException(
            "Failed to format object to JSON string",
            e,
        )
    }

    /**
     * 将对象格式化为JSON字符串，非ASCII字符以Unicode转义形式输出
     *
     * @param obj 待格式化的对象
     * @return 格式化后的JSON字符串
     * @throws JsonException 当格式化失败时抛出异常
     */
    fun formatUnicode(obj: Any): String = try {
        objectMapper.writer().with(JsonGenerator.Feature.ESCAPE_NON_ASCII).writeValueAsString(obj)
    } catch (e: Exception) {
        throw JsonException(throwable = e)
    }

    /**
     * 将对象格式化为美化（带缩进）的JSON字符串
     *
     * @return 美化后的JSON字符串
     * @throws JsonException 当格式化失败时抛出异常
     */
    override fun formatPretty(obj: Any): String = try {
        objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj)
    } catch (e: Exception) {
        throw JsonException(
            "Failed to format object to pretty JSON string",
            e,
        )
    }

    /**
     * 将对象格式化为美化（带缩进）的JSON字符串，非ASCII字符以Unicode转义形式输出
     *
     * @param obj 待格式化的对象
     * @return 美化后的JSON字符串
     * @throws JsonException 当格式化失败时抛出异常
     */
    fun formatPrettyUnicode(obj: Any): String = try {
        objectMapper
            .writerWithDefaultPrettyPrinter()
            .with(JsonGenerator.Feature.ESCAPE_NON_ASCII)
            .writeValueAsString(obj)
    } catch (e: Exception) {
        throw JsonException(
            "Failed to format object to pretty JSON string",
            e,
        )
    }

    /**
     * 判断给定字符串是否是有效的JSON格式
     *
     * @param json 待验证的字符串
     * @return 如果是有效JSON返回true，否则返回false
     */
    override fun isValidJson(json: String): Boolean = try {
        if (json.isBlank()) {
            false
        } else {
            val node = objectMapper
                .readerFor(JsonNode::class.java)
                .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .readTree(json)
            node != null && !node.isMissingNode
        }
    } catch (_: Exception) {
        false
    }

    /**
     * 合并多个JSON字符串为一个JSON对象
     *
     * @param jsons 多个JSON字符串
     * @return 合并后的JSON字符串
     * @throws JsonException 当合并失败时抛出异常
     */
    override fun merge(vararg jsons: String): String {
        val result: ObjectNode = objectMapper.createObjectNode()
        for (json in jsons) {
            try {
                val node: JsonNode = objectMapper.readTree(json)
                if (node.isObject) {
                    result.setAll<JsonNode>(node as ObjectNode)
                }
            } catch (_: Exception) {
            }
        }
        return try {
            objectMapper.writeValueAsString(result)
        } catch (e: JsonProcessingException) {
            throw JsonException("Failed to merge JSON strings", e)
        }
    }

    /**
     * 按点号路径读取节点值，例如 `user.name`；路径中的数字段可作为数组下标，例如 `items.0.id`。
     *
     * 空路径返回根节点文本；节点不存在或为 JSON null 时返回 null。
     *
     * @param json JSON 字符串
     * @param path 点号分隔的路径
     * @return 节点文本；容器节点返回其 JSON 文本，节点不存在或为 JSON null 时返回 null
     * @throws JsonException 当解析或获取节点值失败时抛出
     */
    override fun getNodeValue(json: String, path: String): String? {
        try {
            val root: JsonNode =
                objectMapper.readTree(json)?.takeUnless { it.isMissingNode }
                    ?: throw JsonException("JSON is empty")
            if (path.isBlank()) {
                return nodeText(root)
            }
            var current: JsonNode = root
            for (part in path.split('.')) {
                current = child(current, part) ?: return null
                if (current.isNull) {
                    return null
                }
            }
            return nodeText(current)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to get node value", e)
        }
    }

    /**
     * 按点号路径更新节点值，空路径表示替换整个根节点。
     *
     * 支持对象字段与数组下标；中间路径不存在或父节点不是对象/数组时返回原始 JSON 字符串；
     * 对象字段不存在时会新增该字段。
     *
     * @param json     原始 JSON 字符串
     * @param path     点号分隔的路径
     * @param newValue 新的节点值
     * @return 更新后的 JSON 字符串
     * @throws JsonException 当解析或序列化失败时抛出
     */
    override fun updateNodeValue(json: String, path: String, newValue: Any): String {
        return try {
            val root: JsonNode =
                objectMapper.readTree(json)?.takeUnless { it.isMissingNode }
                    ?: throw JsonException("JSON is empty")
            if (path.isBlank()) {
                return format(newValue)
            }
            val parts = path.split('.')
            var current: JsonNode = root
            for (i in 0 until parts.size - 1) {
                current = child(current, parts[i]) ?: return json
            }
            val key = parts.last()
            val valueNode: JsonNode = objectMapper.valueToTree<JsonNode>(newValue)
            when {
                current is ObjectNode -> {
                    current.set<JsonNode>(key, valueNode)
                }

                current is ArrayNode -> {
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
            objectMapper.writeValueAsString(root)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to update node value", e)
        }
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
        node.isValueNode -> node.asText()
        else -> node.toString()
    }

    /**
     * 在不同对象类型之间进行转换
     *
     * @param source           源对象
     * @param destinationClass 目标对象类型
     * @param <T>              源对象类型
     * @param <D>              目标对象类型
     * @return 转换后的对象
     */
    override fun <D : Any> convert(source: Any, destinationClass: Class<D>): D {
        val normalized = normalizeConvertSource(source)
        val result: D? = try {
            objectMapper.convertValue(normalized, destinationClass)
        } catch (e: Exception) {
            throw JsonException("Failed to convert to ${destinationClass.simpleName}", e)
        }
        return result
            ?: throw JsonException(
                "Converted JSON value is null and cannot be converted to ${destinationClass.simpleName}",
            )
    }

    /**
     * 在不同泛型对象类型之间进行转换
     *
     * @param source          源对象
     * @param destinationType 目标对象的泛型类型引用
     * @param <T>             源对象类型
     * @param <D>             目标对象类型
     * @return 转换后的对象
     */
    override fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D {
        val normalized = normalizeConvertSource(source)
        val result: D? = try {
            objectMapper.convertValue(
                normalized,
                objectMapper.constructType(destinationType.javaType()),
            )
        } catch (e: Exception) {
            throw JsonException("Failed to convert to $destinationType", e)
        }
        return result ?: throw JsonException("Converted JSON value is null and cannot be converted to $destinationType")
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
     * 将JSON字符串解析为JsonItem对象，解析失败时包装为JsonException抛出
     */
    override fun parseJsonItem(json: String): JsonItem {
        try {
            return getJsonItem(objectMapper.readTree(json))
        } catch (e: Exception) {
            throw JsonException("Failed to parseJsonItem", e)
        }
    }
}

/**
 * 基于Jackson2的JsonItem标记实现类，通过伴生对象工厂方法创建具体的JsonItem
 */
class JackSonJsonItem : JsonItem {
    /**
     * 伴生对象，提供JsonNode到JsonItem的工厂方法
     */
    companion object {
        /**
         * 根据JsonNode的节点类型创建对应的JsonItem实例
         *
         * @param node Jackson2的JsonNode节点
         * @return 与节点类型对应的JsonItem实例
         * @throws IllegalStateException 当节点类型未知时抛出
         */
        fun getJsonItem(node: JsonNode): JsonItem = when (node.nodeType) {
            JsonNodeType.OBJECT -> JackSonJsonObject(node)
            JsonNodeType.ARRAY -> JackSonJsonArray(node)
            JsonNodeType.BOOLEAN -> JackSonJsonBoolean(node)
            JsonNodeType.NULL -> JsonNull()
            JsonNodeType.NUMBER -> JackSonJsonNumber(node)
            JsonNodeType.STRING -> JackSonJsonString(node)
            else -> throw IllegalStateException("unknown type ${node.nodeType}")
        }
    }
}

/**
 * 基于Jackson2节点的JSON数字类型
 *
 * @param node 数字类型的JsonNode节点
 */
class JackSonJsonNumber(node: JsonNode) : JsonNumber(node.asText())

/**
 * 基于Jackson2节点的JSON布尔类型
 *
 * @param node 布尔类型的JsonNode节点
 */
class JackSonJsonBoolean(node: JsonNode) : JsonBoolean(node.asBoolean())

/**
 * 基于Jackson2节点的JSON字符串类型
 *
 * @param node 字符串类型的JsonNode节点
 */
class JackSonJsonString(node: JsonNode) : JsonString(node.asText())

/**
 * 基于Jackson2节点的JSON数组类型
 *
 * @property node 数组类型的JsonNode节点
 */
class JackSonJsonArray(val node: JsonNode) : JsonArray() {
    /**
     * 根据索引获取数组元素，越界时返回 [JsonNull]。
     *
     * @param index 数组下标
     * @return 对应位置的 [JsonItem]
     */
    override fun getIndex(index: Int): JsonItem =
        if (index in 0 until node.size()) getJsonItem(node.get(index)) else JsonNull()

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
 * 基于Jackson2节点的JSON对象类型
 *
 * @property node 对象类型的JsonNode节点
 */
class JackSonJsonObject(val node: JsonNode) : JsonObject() {
    /**
     * 根据字段名获取字段值，字段不存在时返回 [JsonNull]。
     *
     * @param name 字段名
     * @return 字段对应的 [JsonItem]
     */
    override fun getField(name: String): JsonItem {
        val field = node.get(name) ?: return JsonNull()
        return getJsonItem(field)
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
                        get() = getJsonItem(utem.value)
                }
            }

            override fun hasNext(): Boolean = it.hasNext()
        }
    }
}
