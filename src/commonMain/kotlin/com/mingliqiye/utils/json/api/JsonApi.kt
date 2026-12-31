package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.JsonItem
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import kotlinx.io.Buffer
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.Source
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import kotlin.jvm.JvmStatic
import kotlin.reflect.KClass

expect interface JsonApiTarget {

    /**
     * 将字节数组形式的 JSON 解析为指定泛型类型对象
     *
     * @param json 待解析的 JSON 字节数组
     * @param type 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T

    /**
     * 将 JSON 字符串解析为指定泛型类型对象
     *
     * @param json 待解析的 JSON 字符串
     * @param type 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parse(json: String, type: JsonTypeReference<T>): T
}

/**
 * JSON 处理接口，提供 JSON 字符串与 Kotlin 对象之间的相互转换功能。
 *
 * 多平台抽象：类型信息统一使用 [JsonTypeReference]（基于 kotlin.reflect.KType），
 * 文件与流操作统一使用 kotlinx-io 的 [Path]、[Source] 与 [RawSink]；
 * 各平台（或各 JSON 库）通过实现本接口提供具体能力。
 */
interface JsonApi : JsonApiTarget {

    /**
     * 伴生对象，提供基于 reified 泛型参数的便捷解析与转换扩展函数
     */
    companion object {

        /**
         * 将 JSON 字符串解析为指定泛型类型对象
         *
         * @param json 待解析的 JSON 字符串
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parse(json: String): T = parse(json, JsonTypeReference.of<T>())

        /**
         * 将 JSON 字节数组解析为指定泛型类型对象
         *
         * @param json 待解析的 JSON 字节数组
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parse(json: ByteArray): T = parse(json, JsonTypeReference.of<T>())

        /**
         * 将 JSON 字符串解析为指定泛型类型对象，解析失败时返回默认值
         *
         * @param json 待解析的 JSON 字符串
         * @param defect 解析失败时返回的默认值
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例或默认值
         */
        inline fun <reified T> JsonApi.parse(json: String, defect: T): T =
            parse(json, JsonTypeReference.of<T>(), defect)

        /**
         * 从文件路径读取 JSON 并解析为指定泛型类型对象
         *
         * @param path 文件路径
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parseFrom(path: String): T = parseFrom(path, JsonTypeReference.of<T>())

        /**
         * 从路径读取 JSON 并解析为指定泛型类型对象
         *
         * @param path 路径对象
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parseFrom(path: Path): T = parseFrom(path, JsonTypeReference.of<T>())

        /**
         * 从输入源读取 JSON 并解析为指定泛型类型对象
         *
         * @param source 输入源
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parseFrom(source: Source): T = parseFrom(source, JsonTypeReference.of<T>())

        /**
         * 将 JSON 字符串解析为指定键值类型的 Map 集合
         *
         * @param json 待解析的 JSON 字符串
         * @param K 泛型参数，表示 Map 中键的类型
         * @param V 泛型参数，表示 Map 中值的类型
         * @return 解析后的 Map 集合
         */
        inline fun <reified K, reified V> JsonApi.parseMap(json: String): MutableMap<K, V> =
            parse(json, JsonTypeReference.of<MutableMap<K, V>>())

        /**
         * 使用内联函数和 reified 类型参数将源对象转换为目标类型的对象
         *
         * @param source 需要转换的源对象
         * @param D 目标对象的类型（通过 reified 类型参数推断）
         * @return 转换后的目标类型对象
         */
        @JvmStatic
        inline fun <reified D> JsonApi.convert(source: Any): D = convert(source, JsonTypeReference.of<D>())

        /**
         * 从原始输入源读取 JSON 并解析为指定泛型类型对象
         *
         * @param file 原始输入源
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parse(file: RawSource) = parse(file, JsonTypeReference.of<T>())

        /**
         * 从文件路径读取 JSON 并解析为指定泛型类型对象
         *
         * @param path 文件路径对象
         * @param T 泛型参数，表示目标对象的类型
         * @return 解析后的对象实例
         */
        inline fun <reified T> JsonApi.parse(path: Path) = parse(path, JsonTypeReference.of<T>())
    }

    /**
     * 将 JSON 字符串解析为指定类型的对象
     *
     * @param json 待解析的 JSON 字符串
     * @param kClass 目标对象的 KClass
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T : Any> parse(json: String, kClass: KClass<T>): T

    /**
     * 将字节数组形式的 JSON 解析为指定类型的对象
     *
     * @param json 待解析的 JSON 字节数组
     * @param kClass 目标对象的 KClass
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T : Any> parse(json: ByteArray, kClass: KClass<T>): T

    /**
     * 将对象格式化为 JSON 字符串
     *
     * @param obj 待格式化的对象
     * @return 格式化后的 JSON 字符串
     */
    fun format(obj: Any): String

    /**
     * 将对象格式化为美化格式的 JSON 字符串（带缩进和换行）
     *
     * @param obj 待格式化的对象
     * @return 格式化后的美化 JSON 字符串
     */
    fun formatPretty(obj: Any): String

    /**
     * 从文件路径读取 JSON 并解析为指定类型对象
     *
     * @param path 文件路径
     * @param kClass 目标对象的 KClass
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T : Any> parseFrom(path: String, kClass: KClass<T>): T = parseFrom(Path(path), kClass)

    /**
     * 从路径读取 JSON 并解析为指定类型对象
     *
     * @param path 路径对象
     * @param kClass 目标对象的 KClass
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T : Any> parseFrom(path: Path, kClass: KClass<T>): T {
        SystemFileSystem.source(path).buffered().use { source ->
            return parseFrom(source, kClass)
        }
    }

    /**
     * 从输入源读取 JSON 并解析为指定类型对象
     *
     * @param source 输入源
     * @param kClass 目标对象的 KClass
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T : Any> parseFrom(source: Source, kClass: KClass<T>): T = parse(source.readByteArray(), kClass)

    /**
     * 从文件路径读取 JSON 并解析为指定泛型类型对象
     *
     * @param path 文件路径
     * @param type 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parseFrom(path: String, type: JsonTypeReference<T>): T = parseFrom(Path(path), type)

    /**
     * 从路径读取 JSON 并解析为指定泛型类型对象
     *
     * @param path 路径对象
     * @param type 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parseFrom(path: Path, type: JsonTypeReference<T>): T {
        SystemFileSystem.source(path).buffered().use { source ->
            return parseFrom(source, type)
        }
    }

    /**
     * 从输入源读取 JSON 并解析为指定泛型类型对象
     *
     * @param source 输入源
     * @param type 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parseFrom(source: Source, type: JsonTypeReference<T>): T = parse(source.readByteArray(), type)

    /**
     * 将 JSON 字符串解析为指定类型的对象，解析失败时返回默认值
     *
     * @param json 待解析的 JSON 字符串
     * @param kClass 目标对象的 KClass
     * @param defaultValue 解析失败时返回的默认值
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例或默认值
     */
    fun <T : Any> parse(json: String, kClass: KClass<T>, defaultValue: T): T = try {
        parse(json, kClass)
    } catch (e: Exception) {
        defaultValue
    }

    /**
     * 将 JSON 字符串解析为指定泛型类型对象，解析失败时返回默认值
     *
     * @param json 待解析的 JSON 字符串
     * @param type 目标对象的类型引用（支持泛型）
     * @param defaultValue 解析失败时返回的默认值
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例或默认值
     */
    fun <T> parse(json: String, type: JsonTypeReference<T>, defaultValue: T): T = try {
        parse(json, type)
    } catch (e: Exception) {
        defaultValue
    }

    /**
     * 将对象格式化为 JSON 字节数组
     *
     * @param obj 待格式化的对象
     * @return 格式化后的 JSON 字节数组
     */
    fun formatBytes(obj: Any): ByteArray = format(obj).encodeToByteArray()

    /**
     * 将对象格式化为美化格式的 JSON 字节数组
     *
     * @param obj 待格式化的对象
     * @return 格式化后的美化 JSON 字节数组
     */
    fun formatPrettyBytes(obj: Any): ByteArray = formatPretty(obj).encodeToByteArray()

    /**
     * 将对象格式化为 JSON 并写入指定路径的文件
     *
     * @param obj 待格式化的对象
     * @param path 目标文件路径
     */
    fun format(obj: Any, path: String) {
        format(obj, Path(path))
    }

    /**
     * 将对象格式化为 JSON 并写入指定路径的文件
     *
     * @param obj 待格式化的对象
     * @param path 目标文件路径对象
     */
    fun format(obj: Any, path: Path) {
        SystemFileSystem.sink(path).buffered().use { sink ->
            format(obj, sink)
        }
    }

    /**
     * 将对象格式化为 JSON 并写入输出目标
     *
     * @param obj 待格式化的对象
     * @param sink 目标输出
     */
    fun format(obj: Any, sink: RawSink) {
        val buffer = Buffer().apply { write(formatBytes(obj)) }
        sink.write(buffer, buffer.size)
    }

    /**
     * 将对象格式化为美化 JSON 并写入指定路径的文件
     *
     * @param obj 待格式化的对象
     * @param path 目标文件路径
     */
    fun formatPretty(obj: Any, path: String) {
        formatPretty(obj, Path(path))
    }

    /**
     * 将对象格式化为美化 JSON 并写入指定路径的文件
     *
     * @param obj 待格式化的对象
     * @param path 目标文件路径对象
     */
    fun formatPretty(obj: Any, path: Path) {
        SystemFileSystem.sink(path).buffered().use { sink ->
            formatPretty(obj, sink)
        }
    }

    /**
     * 将对象格式化为美化 JSON 并写入输出目标
     *
     * @param obj 待格式化的对象
     * @param sink 目标输出
     */
    fun formatPretty(obj: Any, sink: RawSink) {
        val buffer = Buffer().apply { write(formatPrettyBytes(obj)) }
        sink.write(buffer, buffer.size)
    }

    /**
     * 将 JSON 字符串解析为指定元素类型的 List 集合
     *
     * @param json 待解析的 JSON 字符串
     * @param elementType List 中元素的类型
     * @param T 泛型参数，表示 List 中元素的类型
     * @return 解析后的 List 集合
     */
    fun <T : Any> parseList(json: String, elementType: ListJsonTypeReference<T>): List<T>

    /**
     * 将 JSON 字符串解析为指定键值类型的 Map 集合
     *
     * @param json 待解析的 JSON 字符串
     * @param K Map 中键的类型
     * @param V Map 中值的类型
     * @param K 泛型参数，表示 Map 中键的类型
     * @param V 泛型参数，表示 Map 中值的类型
     * @return 解析后的可变 Map 集合
     */
    fun <K : Any, V : Any> parseMap(json: String, typeReference: MapJsonTypeReference<K, V>): MutableMap<K, V>

    /**
     * 验证字符串是否为有效的 JSON 格式
     *
     * @param json 待验证的字符串
     * @return 如果是有效的 JSON 格式返回 true，否则返回 false
     */
    fun isValidJson(json: String): Boolean

    /**
     * 将对象转换为 JSON 字节数组
     *
     * @param obj 待转换的对象
     * @return 转换后的 JSON 字节数组
     */
    fun toBytes(obj: Any): ByteArray = format(obj).encodeToByteArray()

    /**
     * 将对象转换为美化格式的 JSON 字节数组
     *
     * @param obj 待转换的对象
     * @return 转换后的美化格式 JSON 字节数组
     */
    fun toBytesPretty(obj: Any): ByteArray = formatPretty(obj).encodeToByteArray()

    /**
     * 合并多个 JSON 字符串为一个 JSON 对象
     *
     * 仅做顶层浅合并，后出现的同名字段覆盖先出现的字段；非法 JSON 或非对象 JSON 会被忽略，
     * 无参数时返回空对象 `{}`。
     *
     * @param jsons 待合并的 JSON 字符串数组
     * @return 合并后的 JSON 字符串
     */
    fun merge(vararg jsons: String): String

    /**
     * 获取 JSON 字符串中指定路径节点的值
     *
     * 路径使用点号分隔，数组下标也以点号分隔（如 `user.name`、`items.0.id`）；
     * 实现可以额外兼容其他路径语法。空路径表示根节点。
     *
     * @param json JSON 字符串
     * @param path 节点路径（如："user.name"）
     * @return 节点值的字符串表示；节点不存在或为 JSON null 时返回 null
     */
    fun getNodeValue(json: String, path: String): String?

    /**
     * 更新 JSON 字符串中指定路径节点的值
     *
     * 路径规则同 [getNodeValue]。空路径表示替换整个根节点；中间路径不存在或父节点
     * 不是对象/数组时返回原始 JSON 字符串；对象字段不存在时会新增该字段。
     *
     * @param json 原始 JSON 字符串
     * @param path 节点路径（如："user.name"）
     * @param newValue 新的节点值
     * @return 更新后的 JSON 字符串
     */
    fun updateNodeValue(json: String, path: String, newValue: Any): String

    /**
     * 将任意对象转换为指定类型的对象
     *
     * @param source 源对象，可以是 JSON 字符串、JsonItem 或其他对象
     * @param destinationClass 目标类型的 KClass
     * @param D 目标类型泛型参数
     * @return 转换后的目标类型对象
     *
     * 字符串会优先按 JSON 文本解析，不是合法 JSON 时按普通字符串值转换；
     * JsonItem 会展开为普通值后再转换。
     */
    fun <D : Any> convert(source: Any, destinationClass: KClass<D>): D

    /**
     * 将任意对象转换为指定泛型类型的对象，用于处理带泛型的复杂类型，如 List<User>、Map<String, User> 等
     *
     * @param source 源对象，可以是 JSON 字符串、JsonItem 或其他对象
     * @param destinationType 目标类型的类型引用，包含泛型信息
     * @param D 目标类型泛型参数
     * @return 转换后的目标类型对象
     *
     * 使用示例：
     * ```
     * val typeRef = JsonTypeReference.of<List<User>>()
     * val userList = converter.convert(jsonString, typeRef)
     * ```
     */
    fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D

    /**
     * 将 JSON 字符串解析为 JsonItem 对象
     *
     * @param json JSON 格式的字符串
     * @return 解析后的 JsonItem 对象，可以是 JsonObject、JsonArray 或 JsonValue
     * @throws JsonParserException 当 JSON 格式错误时抛出
     */
    fun parseJsonItem(json: String): JsonItem

    /**
     * 将字节数组解析为 JsonItem 对象
     *
     * 字节数组会被转换为字符串后再解析
     *
     * @param byte JSON 格式的字节数组（通常是 UTF-8 编码）
     * @return 解析后的 JsonItem 对象
     * @throws JsonParserException 当 JSON 格式错误时抛出
     */
    fun parseJsonItem(byte: ByteArray): JsonItem = parseJsonItem(byte.decodeToString())

    /**
     * 将输入源解析为 JsonItem 对象，会自动关闭输入源
     *
     * @param source JSON 数据的输入源
     * @return 解析后的 JsonItem 对象
     * @throws JsonParserException 当 JSON 格式错误时抛出
     */
    fun parseJsonItem(source: Source): JsonItem {
        source.use {
            return parseJsonItem(it.readByteArray())
        }
    }

    /**
     * 将文件路径解析为 JsonItem 对象
     *
     * @param path 包含 JSON 数据的路径对象
     * @return 解析后的 JsonItem 对象
     */
    fun parseJsonItem(path: Path): JsonItem {
        SystemFileSystem.source(path).buffered().use { source ->
            return parseJsonItem(source.readByteArray())
        }
    }

    /**
     * 从原始输入源读取 JSON 并解析为指定泛型类型对象
     *
     * @param rawSource 原始输入源
     * @param typeReference 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parse(rawSource: RawSource, typeReference: JsonTypeReference<T>): T =
        parse(rawSource.buffered().readByteArray(), typeReference)

    /**
     * 从文件路径读取 JSON 并解析为指定泛型类型对象
     *
     * @param path 文件路径对象
     * @param typeReference 目标对象的类型引用（支持泛型）
     * @param T 泛型参数，表示目标对象的类型
     * @return 解析后的对象实例
     */
    fun <T> parse(path: Path, typeReference: JsonTypeReference<T>): T =
        SystemFileSystem.source(path).buffered().use { parse(it.readByteArray(), typeReference) }

    /**
     * 将对象格式化为 JSON 并写入输出目标
     *
     * @param obj 待格式化的对象，null 时写入 JSON null
     * @param rawSink 目标输出
     */
    fun formatWrite(obj: Any?, rawSink: RawSink) {
        val bytes = if (obj == null) "null".encodeToByteArray() else formatBytes(obj)
        val buffer = Buffer().apply { write(bytes) }
        rawSink.write(buffer, buffer.size)
    }

    /**
     * 将对象格式化为 JSON 并写入指定路径的文件
     *
     * @param obj 待格式化的对象，null 时写入 JSON null
     * @param file 目标文件路径对象
     */
    fun formatWrite(obj: Any?, file: Path) {
        SystemFileSystem.sink(file).buffered().use { formatWrite(obj, it) }
    }
}
