package com.mingliqiye.utils.json.converter

import tools.jackson.core.JsonParser
import tools.jackson.databind.BeanProperty
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.ValueDeserializer
import kotlin.jvm.java
import kotlin.reflect.KClass

/**
 * Jackson3 反序列化适配器，将 [BaseJsonConverter] 包装为 Jackson3 的 [ValueDeserializer]。
 *
 * @property property 当前属性信息，用于读取字段注解，可为null
 * @property jsonConverter 实际执行反序列化逻辑的转换器
 */
class JackJson3Deserializer<T : Any>(val property: BeanProperty? = null, val jsonConverter: BaseJsonConverter<T>) :
    ValueDeserializer<T>() {
    /**
     * 注解获取器，从当前属性信息中读取字段注解
     */
    val annotationGetter =
        object : AnnotationGetter {
            override fun <T : Annotation> getAnnotation(clazz: KClass<T>): T? = property?.getAnnotation(clazz.java)
        }

    /**
     * 反序列化方法：将 JSON 树交给转换器还原为目标对象。
     *
     * @param p JSON 解析器。
     * @param ctxt 反序列化上下文，可选参数。
     * @return 还原后的对象，可能为null。
     */
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext?): T? =
        jsonConverter.deConvert(JackSon3JsonReader(p.readValueAsTree()), annotationGetter)

    /**
     * 上下文感知方法：设置当前属性信息。
     *
     * @param ctxt 反序列化上下文，可选参数。
     * @param property 当前属性信息。
     * @return 返回当前反序列化器实例。
     */
    override fun createContextual(ctxt: DeserializationContext?, property: BeanProperty?): JackJson3Deserializer<T> =
        JackJson3Deserializer(property, jsonConverter)
}
