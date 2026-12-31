package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.BeanProperty
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.ser.ContextualSerializer
import kotlin.jvm.java
import kotlin.reflect.KClass

/**
 * Jackson2 序列化适配器，将 [BaseJsonConverter] 包装为 Jackson2 的 [JsonSerializer]。
 *
 * @property property 当前属性信息，用于读取字段注解，可为null
 * @property jsonConverter 实际执行序列化逻辑的转换器
 */
class JackJsonSerializer<T : Any>(val property: BeanProperty?, val jsonConverter: BaseJsonConverter<T>) :
    JsonSerializer<T>(),
    ContextualSerializer {
    /**
     * 注解获取器，从当前属性信息中读取字段注解
     */
    val annotationGetter =
        object : AnnotationGetter {
            override fun <T : Annotation> getAnnotation(clazz: KClass<T>): T? = getAnnotation(clazz.java)

            override fun <T : Annotation> getAnnotation(clazz: Class<T>): T? = property?.getAnnotation(clazz)
        }

    /**
     * 序列化方法：将源对象转换为目标对象，并根据目标对象的类型写入 JSON。
     *
     * @param value 源对象，可能为 null。
     * @param gen JSON 生成器，用于写入 JSON 数据。
     * @param provider 序列化提供者，可选参数。
     */
    override fun serialize(value: T?, gen: JsonGenerator, provider: SerializerProvider?) {
        jsonConverter.convert(value, JackSonJsonWriter(gen, provider), annotationGetter)
    }

    /**
     * 上下文感知方法：设置当前属性信息。
     *
     * @param prov 序列化提供者，可选参数。
     * @param property 当前属性信息。
     * @return 返回当前序列化器实例。
     */
    override fun createContextual(prov: SerializerProvider?, property: BeanProperty?): JsonSerializer<T> =
        JackJsonSerializer(property, this.jsonConverter)
}
