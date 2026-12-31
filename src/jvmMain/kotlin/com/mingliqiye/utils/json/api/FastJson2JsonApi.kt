package com.mingliqiye.utils.json.api

import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONFactory
import com.alibaba.fastjson2.JSONReader
import com.alibaba.fastjson2.JSONWriter
import com.alibaba.fastjson2.reader.ObjectReaderProvider
import com.alibaba.fastjson2.writer.ObjectWriterProvider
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
import kotlin.reflect.KClass
import com.alibaba.fastjson2.JSONArray as FastJsonElementArray
import com.alibaba.fastjson2.JSONObject as FastJsonElementObject

/**
 * 基于 Fastjson2 的 [JsonApi] 实现。
 *
 * 使用独立的 [ObjectWriterProvider] / [ObjectReaderProvider]，不会修改 Fastjson2
 * 全局默认 provider；调用方可以注入预注册了自定义转换器的 provider。
 *
 * ### 安全
 * 本实现不启用 `SupportAutoType`，解析 `Object` 时只会得到 [FastJsonElementObject]、
 * [FastJsonElementArray] 和普通值，不会根据 JSON 内容实例化任意类。
 *
 * ### 字段注解
 * Fastjson2 自己的 `@JSONField` 会正常生效；但 JSONA 的
 * `@DateTimeJsonFormat` / `@UUIDJsonFormat` 等字段注解无法通过 Fastjson2 的
 * [com.alibaba.fastjson2.writer.ObjectWriter] 获取，和 Gson 适配器一样需要
 * 在 Bean 字段层自行接管。
 *
 * @constructor 创建使用独立默认 provider 的实例。
 * @see JsonApi
 */
class FastJson2JsonApi : JsonApi {
    /**
     * 对象写出 provider，保存自定义 [ObjectWriterProvider] 注册。
     */
    private val writerProvider: ObjectWriterProvider

    /**
     * 对象读取 provider，保存自定义 [ObjectReaderProvider] 注册。
     */
    private val readerProvider: ObjectReaderProvider

    /**
     * 使用独立的默认 provider 创建实例。
     */
    constructor() : this(ObjectWriterProvider(), ObjectReaderProvider())

    /**
     * 使用调用方提供的 provider 创建实例。
     *
     * @param writerProvider 写出 provider
     * @param readerProvider 读取 provider
     */
    constructor(writerProvider: ObjectWriterProvider, readerProvider: ObjectReaderProvider) {
        this.writerProvider = writerProvider
        this.readerProvider = readerProvider
    }

    /**
     * 获取当前写出 provider。
     *
     * @return 写出 provider
     */
    fun getWriterProvider(): ObjectWriterProvider = writerProvider

    /**
     * 获取当前读取 provider。
     *
     * @return 读取 provider
     */
    fun getReaderProvider(): ObjectReaderProvider = readerProvider

    /**
     * 创建一次写出上下文。
     *
     * @param features 额外写出 Feature
     * @return 写出上下文
     */
    private fun writeContext(vararg features: JSONWriter.Feature): JSONWriter.Context =
        JSONFactory.createWriteContext(writerProvider, *features)

    /**
     * 创建一次读取上下文。
     *
     * @return 读取上下文
     */
    private fun readContext(): JSONReader.Context = JSONFactory.createReadContext(readerProvider)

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
            JSON.parseObject(json, clazz, readContext())
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to ${clazz.simpleName}", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to ${clazz.simpleName}")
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
            JSON.parseObject(json, type.javaType(), readContext())
        } catch (e: Exception) {
            throw JsonException("Failed to parse JSON to type: $type", e)
        }
        return result ?: throw JsonException("Parsed JSON value is null and cannot be converted to type: $type")
    }

    /**
     * 将 UTF-8 字节数组解析为指定类型的对象。
     *
     * @param json JSON 字节数组
     * @param clazz 目标类型
     * @param T 目标类型泛型
     * @return 解析后的对象
     * @throws JsonException 解析失败时抛出
     */
    override fun <T : Any> parse(json: ByteArray, clazz: Class<T>): T = parse(String(json, Charsets.UTF_8), clazz)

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
     * 将对象序列化为紧凑 JSON 字符串。
     *
     * @param obj 待序列化对象
     * @return JSON 字符串
     * @throws JsonException 序列化失败时抛出
     */
    override fun format(obj: Any): String = try {
        JSON.toJSONString(obj, writeContext())
    } catch (e: Exception) {
        throw JsonException("Failed to format object to JSON: ${obj.javaClass.simpleName}", e)
    }

    /**
     * 将对象序列化为带缩进和换行的美化 JSON 字符串。
     *
     * @param obj 待序列化对象
     * @return 美化后的 JSON 字符串
     * @throws JsonException 序列化失败时抛出
     */
    override fun formatPretty(obj: Any): String = try {
        JSON.toJSONString(obj, writeContext(JSONWriter.Feature.PrettyFormat))
    } catch (e: Exception) {
        throw JsonException("Failed to format object to pretty JSON: ${obj.javaClass.simpleName}", e)
    }

    /**
     * 判断字符串是否为有效 JSON。
     *
     * @param json 待验证字符串
     * @return 有效返回 true，否则返回 false
     */
    override fun isValidJson(json: String): Boolean = try {
        parseValue(json)
        true
    } catch (_: Exception) {
        false
    }

    /**
     * 合并多个 JSON 对象字符串。
     *
     * 仅做顶层浅合并，后出现的同名字段覆盖先出现的字段；非法 JSON 或非对象 JSON 会被忽略。
     *
     * @param jsons JSON 对象字符串
     * @return 合并后的 JSON 字符串
     */
    override fun merge(vararg jsons: String): String {
        val result = FastJsonElementObject()
        for (json in jsons) {
            try {
                val value = JSON.parse(json, readContext())
                if (value is FastJsonElementObject) {
                    result.putAll(value)
                }
            } catch (_: Exception) {
                // 与 Jackson2/Gson 实现保持一致：忽略非法 JSON
            }
        }
        return format(result)
    }

    /**
     * 按点号路径读取节点值，例如 `user.name`。路径中的数字段可用于数组下标。
     *
     * @param json JSON 字符串
     * @param path 点号分隔的路径；为空时返回根节点文本
     * @return 节点文本；节点不存在或为 null 时返回 null
     * @throws JsonException JSON 解析失败时抛出
     */
    override fun getNodeValue(json: String, path: String): String? {
        try {
            val root = parseValue(json)
            if (path.isBlank()) {
                return nodeText(root)
            }
            var current: Any? = root
            for (part in path.split('.')) {
                current = child(current, part) ?: return null
            }
            return nodeText(current)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to get node value at path: $path", e)
        }
    }

    /**
     * 按点号路径更新节点值，空路径表示替换整个根节点。
     *
     * 中间路径不存在或父节点不是对象/数组时返回原始 JSON 字符串；
     * 对象字段不存在时会新增该字段。
     *
     * @param json 原始 JSON 字符串
     * @param path 点号分隔的路径
     * @param newValue 新值
     * @return 更新后的 JSON 字符串
     * @throws JsonException JSON 解析或序列化失败时抛出
     */
    override fun updateNodeValue(json: String, path: String, newValue: Any): String {
        try {
            val root = parseValue(json)
            if (path.isBlank()) {
                return format(newValue)
            }
            if (root == null) {
                return json
            }
            val parts = path.split('.')
            var current: Any? = root
            for (i in 0 until parts.size - 1) {
                current = child(current, parts[i]) ?: return json
            }
            val key = parts.last()
            when (current) {
                is FastJsonElementObject -> {
                    current[key] = newValue
                }

                is FastJsonElementArray -> {
                    val index = key.toIntOrNull() ?: return json
                    if (index !in 0 until current.size) {
                        return json
                    }
                    current[index] = newValue
                }

                else -> {
                    return json
                }
            }
            return format(root)
        } catch (e: JsonException) {
            throw e
        } catch (e: Exception) {
            throw JsonException("Failed to update node value at path: $path", e)
        }
    }

    /**
     * 将任意对象转换为指定类型。
     *
     * 实现方式为先序列化为 JSON，再按目标类型反序列化。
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
            JSON.parseObject(
                JSON.toJSONString(normalized, writeContext()),
                destinationClass,
                readContext(),
            )
        } catch (e: Exception) {
            throw JsonException(
                "Failed to convert from ${source.javaClass.simpleName} to ${destinationClass.simpleName}",
                e,
            )
        }
        return result
            ?: throw JsonException(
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
            JSON.parseObject(
                JSON.toJSONString(normalized, writeContext()),
                destinationType.javaType(),
                readContext(),
            )
        } catch (e: Exception) {
            throw JsonException("Failed to convert from ${source.javaClass.simpleName} to type: $destinationType", e)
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
     * 将 JSON 字符串解析为统一的 [JsonItem] 树。
     *
     * @param json JSON 字符串
     * @return 树根节点
     * @throws JsonException 解析失败时抛出
     */
    override fun parseJsonItem(json: String): JsonItem = FastJson2JsonItem.getJsonItem(parseValue(json))

    /**
     * 将 UTF-8 字节数组解析为 [JsonItem] 树。
     *
     * @param byte JSON 字节数组
     * @return 树根节点
     * @throws JsonException 解析失败时抛出
     */
    override fun parseJsonItem(byte: ByteArray): JsonItem = parseJsonItem(String(byte, Charsets.UTF_8))

    /**
     * 解析为 Fastjson2 的通用树。
     *
     * @param json JSON 字符串
     * @return [FastJsonElementObject]、[FastJsonElementArray]、普通值或 null
     * @throws JsonException 解析失败时抛出
     */
    private fun parseValue(json: String): Any? = try {
        if (json.isBlank()) {
            throw JsonException("JSON is empty")
        }
        JSON.parse(json, readContext())
    } catch (e: JsonException) {
        throw e
    } catch (e: Exception) {
        throw JsonException("Failed to parse JSON", e)
    }

    /**
     * 读取容器中的子值。
     *
     * @param current 当前值
     * @param part 字段名或数组下标
     * @return 子值；不存在时返回 null
     */
    private fun child(current: Any?, part: String): Any? = when (current) {
        is FastJsonElementObject -> {
            current[part]
        }

        is FastJsonElementArray -> {
            part.toIntOrNull()?.let { index ->
                if (index in 0 until current.size) current[index] else null
            }
        }

        else -> {
            null
        }
    }

    /**
     * 将任意 JSON 值转为文本。
     *
     * @param value 值
     * @return 文本；null 返回 null；对象/数组返回 JSON 文本
     */
    private fun nodeText(value: Any?): String? = when (value) {
        null -> null
        is String, is Number, is Boolean -> value.toString()
        else -> value.toString()
    }
}

/**
 * 基于 Fastjson2 普通值的 [JsonItem] 工厂。
 */
class FastJson2JsonItem private constructor() {
    /**
     * 提供 Fastjson2 值到 [JsonItem] 的工厂方法
     */
    companion object {
        /**
         * 将 Fastjson2 解析结果转换为统一的 [JsonItem]。
         *
         * @param value Fastjson2 值
         * @return 对应的 [JsonItem]；null 转为 [JsonNull]
         */
        fun getJsonItem(value: Any?): JsonItem = when (value) {
            null -> JsonNull()
            is FastJsonElementObject -> FastJson2JsonObject(value)
            is FastJsonElementArray -> FastJson2JsonArray(value)
            is Boolean -> FastJson2JsonBoolean(value)
            is String -> FastJson2JsonString(value)
            is Number -> FastJson2JsonNumber(value.toString())
            else -> FastJson2JsonString(value.toString())
        }
    }
}

/**
 * 基于 Fastjson2 JSONObject 的 [JsonObject] 实现。
 *
 * @param element Fastjson2 对象
 */
class FastJson2JsonObject(val element: FastJsonElementObject) : JsonObject() {
    /**
     * 根据字段名获取字段值，字段不存在时返回 [JsonNull]。
     *
     * @param name 字段名
     * @return 字段对应的 [JsonItem]
     */
    override fun getField(name: String): JsonItem = FastJson2JsonItem.getJsonItem(element[name])

    /**
     * 遍历对象字段。
     *
     * @return 字段名到 [JsonItem] 的迭代器
     */
    override fun iteratorObject(): Iterator<Map.Entry<String, JsonItem>> = element.entries
        .asSequence()
        .map { entry ->
            object : Map.Entry<String, JsonItem> {
                override val key: String get() = entry.key
                override val value: JsonItem get() = FastJson2JsonItem.getJsonItem(entry.value)
            }
        }.iterator()
}

/**
 * 基于 Fastjson2 JSONArray 的 [JsonArray] 实现。
 *
 * @param element Fastjson2 数组
 */
class FastJson2JsonArray(val element: FastJsonElementArray) : JsonArray() {
    /**
     * 根据索引获取数组元素，越界时返回 [JsonNull]。
     *
     * @param index 数组下标
     * @return 对应位置的 [JsonItem]
     */
    override fun getIndex(index: Int): JsonItem = if (index in 0 until element.size) {
        FastJson2JsonItem.getJsonItem(element[index])
    } else {
        JsonNull()
    }

    /**
     * 按序遍历数组元素。
     *
     * @return 带索引的 [JsonItem] 迭代器
     */
    override fun iteratorArray(): Iterator<IndexedValue<JsonItem>> = element
        .withIndex()
        .map { indexed ->
            IndexedValue(indexed.index, FastJson2JsonItem.getJsonItem(indexed.value))
        }.iterator()
}

/**
 * 基于 Fastjson2 布尔值的 [JsonBoolean] 实现。
 *
 * @param value 布尔值
 */
class FastJson2JsonBoolean(value: Boolean) : JsonBoolean(value)

/**
 * 基于 Fastjson2 字符串的 [JsonString] 实现。
 *
 * @param value 字符串
 */
class FastJson2JsonString(value: String) : JsonString(value)

/**
 * 基于 Fastjson2 数字文本的 [JsonNumber] 实现。
 *
 * @param numberString 数字文本
 */
class FastJson2JsonNumber(numberString: String) : JsonNumber(numberString)
