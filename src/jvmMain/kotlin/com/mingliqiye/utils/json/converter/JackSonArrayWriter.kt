package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import com.mingliqiye.utils.json.converters.base.writeNumber

/**
 * 基于 Jackson2 JsonGenerator 的 JSON 数组写入器实现，向数组追加各类型元素
 *
 * @param jsonGenerator Jackson2 的 JSON 生成器
 * @param serializationContext 序列化上下文，可为null
 */
class JackSonArrayWriter(
    private val jsonGenerator: JsonGenerator,
    private val serializationContext: SerializerProvider?,
) : BaseJsonArrayWriter {
    /**
     * 追加 null 元素
     *
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNull(): JackSonArrayWriter {
        jsonGenerator.writeNull()
        return this
    }

    /**
     * 追加字符串元素
     *
     * @param value 字符串值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addString(value: String): JackSonArrayWriter {
        jsonGenerator.writeString(value)
        return this
    }

    /**
     * 追加数值元素
     *
     * @param value 数值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNumber(value: Number): JackSonArrayWriter {
        jsonGenerator.writeNumber(value)
        return this
    }

    /**
     * 追加布尔元素
     *
     * @param value 布尔值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addBoolean(value: Boolean): JackSonArrayWriter {
        jsonGenerator.writeBoolean(value)
        return this
    }

    /**
     * 追加对象元素，通过回调填充子对象
     *
     * 回调抛出异常时仍会闭合当前子对象后再向外抛出异常。
     *
     * @param value 子对象写入回调
     * @return 当前数组写入器，便于链式调用
     */
    override fun addObject(value: (BaseJsonObjectWriter) -> Unit): JackSonArrayWriter {
        jsonGenerator.writeStartObject()
        try {
            value(JackSonObjectWriter(jsonGenerator, serializationContext))
        } finally {
            jsonGenerator.writeEndObject()
        }
        return this
    }

    /**
     * 追加数组元素，通过回调填充子数组
     *
     * 回调抛出异常时仍会闭合当前子数组后再向外抛出异常。
     *
     * @param value 子数组写入回调
     * @return 当前数组写入器，便于链式调用
     */
    override fun addArray(value: (BaseJsonArrayWriter) -> Unit): JackSonArrayWriter {
        jsonGenerator.writeStartArray()
        try {
            value(JackSonArrayWriter(jsonGenerator, serializationContext))
        } finally {
            jsonGenerator.writeEndArray()
        }
        return this
    }
}
