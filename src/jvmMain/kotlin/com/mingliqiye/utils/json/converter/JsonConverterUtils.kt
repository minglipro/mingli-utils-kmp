@file:JvmName("JsonConverterUtils")

package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONReader
import com.alibaba.fastjson2.JSONWriter
import com.alibaba.fastjson2.reader.ObjectReader
import com.alibaba.fastjson2.reader.ObjectReaderProvider
import com.alibaba.fastjson2.writer.ObjectWriter
import com.alibaba.fastjson2.writer.ObjectWriterProvider
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.reflect.TypeToken
import com.mingliqiye.document.core.DocumentTypeReference
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.serialization.DeserializationContext
import com.mingliqiye.document.serialization.DocumentBaseConverter
import com.mingliqiye.document.serialization.DocumentBaseDeserializer
import com.mingliqiye.document.serialization.DocumentBaseSerializer
import com.mingliqiye.document.serialization.DocumentProperty
import com.mingliqiye.document.serialization.SerializationContext
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import java.math.BigDecimal
import java.math.BigInteger
import kotlin.jvm.java
import kotlin.reflect.KClass
import com.fasterxml.jackson.core.JsonGenerator as JackSon2JsonGenerator
import com.fasterxml.jackson.databind.module.SimpleModule as JackSon2SimpleModule
import com.google.gson.stream.JsonReader as GsonStreamReader
import com.google.gson.stream.JsonWriter as GsonStreamWriter
import tools.jackson.core.JsonGenerator as JackSon3JsonGenerator
import tools.jackson.databind.module.SimpleModule as JackSon3SimpleModule

/**
 * 校验 Jackson/Fastjson2 桥接的转换器目标类型。
 *
 * Jackson 的 `SimpleModule` 与 Fastjson2 的 provider 只按原始类注册，无法表达
 * 参数化目标类型；允许泛型转换器继续按 raw type 注册会把它错误应用到其他类型参数上，
 * 因此这里在注册阶段直接拒绝，而不是静默扩大适用范围。
 *
 * @param operation 触发校验的操作名，用于异常信息
 * @return 非泛型目标类
 * @throws IllegalArgumentException 目标类型是参数化类型、泛型数组、通配符或类型变量时抛出
 */
@Suppress("UNCHECKED_CAST")
private fun <T : Any> BaseJsonConverter<T>.requireSimpleTargetClass(operation: String): Class<T> {
    val targetType = getType().javaType()
    if (targetType !is Class<*>) {
        throw IllegalArgumentException(
            "$operation only supports converters with a non-generic class target, " +
                "but got target type <$targetType>. Use a converter for a concrete class; " +
                "the Gson bridge supports full generic target types.",
        )
    }
    return targetType as Class<T>
}

/**
 * 将转换器包装为 Jackson2 的 SimpleModule，注册对应的序列化器与反序列化器。
 *
 * 模块名使用目标类的全限定名，避免不同包下同名类（simpleName 相同）注册模块时
 * 因模块 ID 冲突而被 Jackson 跳过或覆盖。
 *
 * @return 注册了当前转换器的 Jackson2 模块
 * @throws IllegalArgumentException 转换器目标类型是泛型类型时抛出
 */
fun <T : Any> BaseJsonConverter<T>.getJacksonModule(): JackSon2SimpleModule {
    val targetClass = requireSimpleTargetClass("getJacksonModule()")
    return JackSon2SimpleModule("${targetClass.name}Module")
        .addSerializer(targetClass, JackJsonSerializer(null, this))
        .addDeserializer(targetClass, JackJsonDeserializer(null, this))
}

/**
 * 将转换器包装为 Jackson3 的 SimpleModule，注册对应的序列化器与反序列化器。
 *
 * 模块名使用目标类的全限定名，避免不同包下同名类注册模块时因模块 ID 冲突而互相覆盖。
 *
 * @return 注册了当前转换器的 Jackson3 模块
 * @throws IllegalArgumentException 转换器目标类型是泛型类型时抛出
 */
fun <T : Any> BaseJsonConverter<T>.getJackson3Module(): JackSon3SimpleModule {
    val targetClass = requireSimpleTargetClass("getJackson3Module()")
    return JackSon3SimpleModule("${targetClass.name}Module")
        .addSerializer(targetClass, JackJson3Serializer(null, this))
        .addDeserializer(targetClass, JackJson3Deserializer(null, this))
}

/**
 * 根据 reified 泛型参数获取指定类型的注解。
 *
 * @param T 注解类型
 * @return 注解实例，不存在时返回null
 */
inline fun <reified T : Annotation> AnnotationGetter.getAnnotation(): T? = getAnnotation(T::class.java)

/**
 * 按数值的实际类型写入 JSON 数字（Jackson3），支持常见数值类型。
 *
 * @param value 待写入的数值
 * @return 当前 JsonGenerator 实例，便于链式调用
 * @throws IllegalArgumentException 当数值类型不是受支持的类型时抛出
 */
fun JackSon3JsonGenerator.writeNumber(value: Number): JackSon3JsonGenerator {
    when (value) {
        is Long -> this.writeNumber(value)
        is Short -> this.writeNumber(value)
        is Byte -> this.writeNumber(value.toShort())
        is Int -> this.writeNumber(value)
        is BigDecimal -> this.writeNumber(value)
        is BigInteger -> this.writeNumber(value)
        is Float -> this.writeNumber(value)
        is Double -> this.writeNumber(value)
        else -> throw IllegalArgumentException("Unsupported Number type: ${value.javaClass.name}")
    }
    return this
}

/**
 * 按数值的实际类型写入 JSON 数字（Jackson2），支持常见数值类型。
 *
 * @param value 待写入的数值
 * @return 当前 JsonGenerator 实例，便于链式调用
 * @throws IllegalArgumentException 当数值类型不是受支持的类型时抛出
 */
fun JackSon2JsonGenerator.writeNumber(value: Number): JackSon2JsonGenerator {
    when (value) {
        is Long -> this.writeNumber(value)
        is Short -> this.writeNumber(value)
        is Byte -> this.writeNumber(value.toShort())
        is Int -> this.writeNumber(value)
        is BigDecimal -> this.writeNumber(value)
        is BigInteger -> this.writeNumber(value)
        is Float -> this.writeNumber(value)
        is Double -> this.writeNumber(value)
        else -> throw IllegalArgumentException("Unsupported Number type: ${value.javaClass.name}")
    }
    return this
}

/**
 * 将转换器注册到 Fastjson2 的写出/读取 provider。
 *
 * 注册后，Fastjson2 在遇到转换器目标类型时会分别调用
 * [FastJson2ConverterObjectWriter] 和 [FastJson2ConverterObjectReader]。
 *
 * 注意：Fastjson2 的 [ObjectWriter]/[ObjectReader] 无法获取字段上下文，因此与 Gson
 * 适配器一样，`@DateTimeJsonFormat`、`@UUIDJsonFormat` 等字段级注解会被**静默忽略**，
 * 不会报错。需要按字段注解决定格式时，请使用 Jackson2、Jackson3 或 mingli-document
 * 适配器；本适配器不提供字段注解回退。
 *
 * @param writerProvider Fastjson2 写出 provider
 * @param readerProvider Fastjson2 读取 provider
 * @throws IllegalArgumentException 转换器目标类型是泛型类型时抛出
 */
fun <T : Any> BaseJsonConverter<T>.registerToFastJson2(
    writerProvider: ObjectWriterProvider,
    readerProvider: ObjectReaderProvider,
) {
    val targetClass = requireSimpleTargetClass("registerToFastJson2(writerProvider, readerProvider)")
    writerProvider.register(targetClass, FastJson2ConverterObjectWriter(this))
    readerProvider.register(targetClass, FastJson2ConverterObjectReader(this))
}

/**
 * 将转换器注册到 Fastjson2 全局默认 provider。
 *
 * 此方法直接通过 [JSON.register] 修改 Fastjson2 的全局注册表；
 * 需要隔离注册时请使用带 provider 参数的重载。字段注解在 Fastjson2 路径同样会被
 * 静默忽略，详见带 provider 参数重载的说明。
 *
 * @throws IllegalArgumentException 转换器目标类型是泛型类型时抛出
 */
fun <T : Any> BaseJsonConverter<T>.registerToFastJson2() {
    val targetClass = requireSimpleTargetClass("registerToFastJson2()")
    JSON.register(targetClass, FastJson2ConverterObjectWriter(this))
    JSON.register(targetClass, FastJson2ConverterObjectReader(this))
}

/**
 * 将 [BaseJsonConverter] 适配为 Fastjson2 [ObjectWriter]。
 *
 * @param converter 实际转换器
 */
private class FastJson2ConverterObjectWriter<T : Any>(private val converter: BaseJsonConverter<T>) : ObjectWriter<T> {
    /**
     * Fastjson2 无法提供字段上下文，注解获取器返回 null。
     */
    private val annotationGetter = AnnotationGetter

    /**
     * 将待写入对象交给转换器写出。
     *
     * @param jsonWriter Fastjson2 JSON 写入器
     * @param obj 待写入对象
     * @param fieldName 字段名（Fastjson2 提供，当前未使用）
     * @param fieldType 字段类型（Fastjson2 提供，当前未使用）
     * @param features 写出特性（Fastjson2 提供，当前未使用）
     */
    @Suppress("UNCHECKED_CAST")
    override fun write(jsonWriter: JSONWriter, obj: Any?, fieldName: Any?, fieldType: Type?, features: Long) {
        converter.convert(obj as T?, FastJson2JsonWriter(jsonWriter), annotationGetter)
    }
}

/**
 * 将 [BaseJsonConverter] 适配为 Fastjson2 [ObjectReader]。
 *
 * @param converter 实际转换器
 */
private class FastJson2ConverterObjectReader<T : Any>(private val converter: BaseJsonConverter<T>) : ObjectReader<T> {
    /**
     * Fastjson2 无法提供字段上下文，注解获取器返回 null。
     */
    private val annotationGetter = AnnotationGetter

    /**
     * 读取文本 JSON 并交给转换器还原对象。
     *
     * @param jsonReader Fastjson2 JSON 读取器
     * @param fieldType 字段类型（当前未使用）
     * @param fieldName 字段名（当前未使用）
     * @param features 读取特性（当前未使用）
     * @return 还原的对象，JSON 为 null 时可能返回 null
     */
    override fun readObject(jsonReader: JSONReader, fieldType: Type?, fieldName: Any?, features: Long): T? =
        converter.deConvert(FastJson2JsonReader(jsonReader.readAny()), annotationGetter)

    /**
     * 读取 JSONB 并交给转换器还原对象。
     *
     * 默认的 [ObjectReader.readJSONBObject] 会把输入当作 JSONB 对象按字段循环读取，
     * 不适用于字符串编码的标量类型；这里显式复用与文本 JSON 相同的转换路径。
     *
     * @param jsonReader Fastjson2 JSONB 读取器
     * @param fieldType 字段类型（当前未使用）
     * @param fieldName 字段名（当前未使用）
     * @param features 读取特性（当前未使用）
     * @return 还原的对象，JSONB 为 null 时可能返回 null
     */
    override fun readJSONBObject(jsonReader: JSONReader, fieldType: Type?, fieldName: Any?, features: Long): T? =
        converter.deConvert(FastJson2JsonReader(jsonReader.readAny()), annotationGetter)
}

/**
 * 将转换器包装为 Gson 的 [TypeAdapterFactory]。
 *
 * 注册到 [GsonBuilder] 后，目标类型的序列化/反序列化会委托给当前转换器。
 * 匹配时比较完整的声明类型（包括泛型参数），因此泛型转换器只会处理参数完全一致的
 * 类型，不会再按 raw type 命中其他参数化类型。
 *
 * ### 字段注解限制
 * Gson 的 [TypeAdapter] 无法获取所属字段的注解，因此这里的 [AnnotationGetter]
 * 始终返回 `null`。`@DateTimeJsonFormat`、`@UUIDJsonFormat` 等字段级注解会被
 * **静默忽略**、不会报错；需要注解驱动转换时应使用 Jackson2、Jackson3 或
 * mingli-document 适配器。
 *
 * @return 适配当前转换器目标类型的 Gson 工厂
 */
fun <T : Any> BaseJsonConverter<T>.getGsonTypeAdapterFactory(): TypeAdapterFactory =
    GsonConverterTypeAdapterFactory(this)

/**
 * 将转换器注册到 [GsonBuilder]。
 *
 * 字段注解限制与 [getGsonTypeAdapterFactory] 相同：Gson 路径不会读取字段注解。
 *
 * @param builder 目标 Gson 构建器
 * @return 当前构建器，便于链式调用
 */
fun <T : Any> BaseJsonConverter<T>.registerToGson(builder: GsonBuilder): GsonBuilder =
    builder.registerTypeAdapterFactory(getGsonTypeAdapterFactory())

/**
 * 将 [BaseJsonConverter] 适配为 Gson [TypeAdapterFactory]。
 *
 * @param converter 实际转换器
 */
private class GsonConverterTypeAdapterFactory<T : Any>(private val converter: BaseJsonConverter<T>) :
    TypeAdapterFactory {
    /**
     * 转换器目标类型的完整声明类型，在工厂创建时固定，避免每次类型查询都反射重建。
     */
    private val targetType: Type = converter.getType().javaType()

    /**
     * 仅为声明类型与转换器目标类型完全一致的 Gson 类型创建适配器。
     *
     * 使用完整类型而非 raw type 进行比较，避免 `List<String>` 转换器误用于
     * `List<Integer>` 或 `Map<String, User>` 等其他参数化类型。
     *
     * @param gson 当前 Gson 实例
     * @param type 待适配的类型
     * @return 声明类型完全匹配时返回适配器，否则返回 null
     */
    override fun <R> create(gson: Gson, type: TypeToken<R>): TypeAdapter<R>? {
        if (normalizeWildcard(type.type) != targetType) {
            return null
        }
        @Suppress("UNCHECKED_CAST")
        return GsonConverterTypeAdapter(gson, converter) as TypeAdapter<R>
    }

    /**
     * Gson 解析 `Map<String, ? extends DateTime>` 等通配符时可能把上界当作待适配类型。
     * 转换为上界后再与转换器目标类型比较，避免精确匹配失效。
     */
    private fun normalizeWildcard(type: Type): Type =
        if (type is WildcardType) type.upperBounds.firstOrNull() ?: Any::class.java else type
}

/**
 * 将 [BaseJsonConverter] 适配为 Gson [TypeAdapter]。
 *
 * @param gson 当前 Gson 实例，用于读取 JSON 树
 * @param converter 实际转换器
 */
private class GsonConverterTypeAdapter<T : Any>(private val gson: Gson, private val converter: BaseJsonConverter<T>) :
    TypeAdapter<T>() {
    /**
     * Gson 无法提供字段上下文，因此注解获取器始终返回 null。
     */
    private val annotationGetter = AnnotationGetter

    /**
     * 使用转换器将值写入 JSON 流。
     *
     * @param out Gson JSON 写入器
     * @param value 待写入对象
     */
    override fun write(out: GsonStreamWriter, value: T?) {
        converter.convert(value, GsonJsonWriter(out), annotationGetter)
    }

    /**
     * 从 JSON 流读取 JSON 树并交给转换器还原对象。
     *
     * @param input Gson JSON 读取器
     * @return 还原的对象，JSON 为 null 时可能返回 null
     */
    override fun read(input: GsonStreamReader): T? {
        val element: JsonElement = gson.fromJson(input, JsonElement::class.java) ?: JsonNull.INSTANCE
        return converter.deConvert(GsonJsonReader(element), annotationGetter)
    }
}

/**
 * 把 mingli-utils 的 [BaseJsonConverter] 适配为 mingli-document 的
 * [DocumentBaseConverter]。
 *
 * 字段上下文中的注解通过 [DocumentProperty.getAnnotation] 提供给转换器。
 *
 * @param converter mingli-utils 转换器
 * @param T 转换类型
 */
class MingliDocumentJsonConverter<T : Any>(private val converter: BaseJsonConverter<T>) : DocumentBaseConverter<T> {
    /**
     * 文档序列化器，负责将对象写出为文档节点
     */
    private val serializer: DocumentBaseSerializer<T> = MingliDocumentJsonSerializer(converter)

    /**
     * 文档反序列化器，负责从文档节点还原对象
     */
    private val deserializer: DocumentBaseDeserializer<T> = MingliDocumentJsonDeserializer(converter)

    /**
     * 获取当前转换器处理的文档类型。
     *
     * @return 文档类型引用
     */
    override fun getType(): DocumentTypeReference<T> = serializer.getType()

    /**
     * 将对象序列化为文档节点。
     *
     * @param value 待序列化对象
     * @param context 序列化上下文，提供字段注解信息
     * @return 序列化后的文档节点
     */
    override fun serialize(value: T, context: SerializationContext): Node = serializer.serialize(value, context)

    /**
     * 将文档节点反序列化为对象。
     *
     * @param node 待反序列化的文档节点
     * @param context 反序列化上下文，提供字段注解信息
     * @return 还原后的对象
     */
    override fun deserialize(node: Node, context: DeserializationContext): T? = deserializer.deserialize(node, context)
}

/**
 * 基于 [BaseJsonConverter] 的 mingli-document 序列化器。
 *
 * @param converter mingli-utils 转换器
 * @param T 转换类型
 */
class MingliDocumentJsonSerializer<T : Any>(private val converter: BaseJsonConverter<T>) : DocumentBaseSerializer<T> {
    /**
     * 获取序列化器处理的文档类型。
     *
     * @return 文档类型引用
     */
    override fun getType(): DocumentTypeReference<T> = DocumentTypeReference.of<T>(converter.getType().javaType())

    /**
     * 使用转换器将对象写出为文档节点。
     *
     * @param value 待序列化对象
     * @param context 序列化上下文，提供字段注解信息
     * @return 写出的文档节点
     */
    override fun serialize(value: T, context: SerializationContext): Node {
        val writer = MingliDocumentJsonWriter()
        converter.convert(value, writer, DocumentAnnotationGetter(context.property))
        return writer.getNode()
    }
}

/**
 * 基于 [BaseJsonConverter] 的 mingli-document 反序列化器。
 *
 * @param converter mingli-utils 转换器
 * @param T 转换类型
 */
class MingliDocumentJsonDeserializer<T : Any>(private val converter: BaseJsonConverter<T>) :
    DocumentBaseDeserializer<T> {
    /**
     * 获取反序列化器处理的文档类型。
     *
     * @return 文档类型引用
     */
    override fun getType(): DocumentTypeReference<T> = DocumentTypeReference.of<T>(converter.getType().javaType())

    /**
     * 从文档节点还原对象。
     *
     * @param node 待反序列化的文档节点
     * @param context 反序列化上下文，提供字段注解信息
     * @return 还原后的对象
     */
    override fun deserialize(node: Node, context: DeserializationContext): T? =
        converter.deConvert(MingliDocumentJsonReader(node), DocumentAnnotationGetter(context.property))
}

/**
 * 将 mingli-utils [BaseJsonConverter] 转为 mingli-document [DocumentBaseConverter]。
 *
 * @param T 转换类型
 * @return 文档转换器
 */
fun <T : Any> BaseJsonConverter<T>.toDocumentConverter(): DocumentBaseConverter<T> = MingliDocumentJsonConverter(this)

/**
 * 基于 [DocumentProperty] 的注解获取器。
 */
private class DocumentAnnotationGetter(private val property: DocumentProperty?) : AnnotationGetter {
    /**
     * 从当前文档属性读取指定类型的注解。
     *
     * @param clazz 注解类型
     * @return 注解实例；属性为空或注解不存在时返回 null
     */
    override fun <T : Annotation> getAnnotation(clazz: KClass<T>): T? = getAnnotation(clazz.java)

    /**
     * 从当前文档属性读取指定类型的注解（Java 便捷方法）。
     *
     * @param clazz 注解类型
     * @return 注解实例；属性为空或注解不存在时返回 null
     */
    override fun <T : Annotation> getAnnotation(clazz: Class<T>): T? = property?.getAnnotation(clazz)
}
