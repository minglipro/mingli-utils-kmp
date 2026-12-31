package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.BeanProperty
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.deser.ContextualDeserializer
import kotlin.jvm.java
import kotlin.reflect.KClass

/**
 * Jackson2 反序列化适配器，将 [BaseJsonConverter] 包装为 Jackson2 的 [JsonDeserializer]。
 *
 * @property property 当前属性信息，用于读取字段注解，可为null
 * @property jsonConverter 实际执行反序列化逻辑的转换器
 */
class JackJsonDeserializer<T : Any>(val property: BeanProperty? = null, val jsonConverter: BaseJsonConverter<T>) :
    JsonDeserializer<T>(),
    ContextualDeserializer {
    /**
     * 注解获取器，从当前属性信息中读取字段注解
     */
    val annotationGetter =
        object : AnnotationGetter {
            override fun <T : Annotation> getAnnotation(clazz: KClass<T>): T? = getAnnotation(clazz.java)

            override fun <T : Annotation> getAnnotation(clazz: Class<T>): T? = property?.getAnnotation(clazz)
        }

    /**
     * 反序列化方法：将 JSON 树交给转换器还原为目标对象。
     *
     * @param p JSON 解析器。
     * @param ctxt 反序列化上下文，可选参数。
     * @return 还原后的对象，可能为null。
     */
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext?): T? =
        jsonConverter.deConvert(JackSonJsonReader(p.readValueAsTree()), annotationGetter)

    /**
     * 上下文感知方法：设置当前属性信息。
     *
     * @param ctxt 反序列化上下文，可选参数。
     * @param property 当前属性信息。
     * @return 携带属性信息的新反序列化器实例。
     */
    override fun createContextual(ctxt: DeserializationContext?, property: BeanProperty?): JackJsonDeserializer<T> =
        JackJsonDeserializer(property, jsonConverter)
}
