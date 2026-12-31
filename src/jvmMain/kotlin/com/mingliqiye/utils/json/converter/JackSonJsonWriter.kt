package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.converters.base.writeNumber

/**
 * 基于 Jackson2 JsonGenerator 的 JSON 写入器实现，对象/数组写入时自动补全起止标记
 *
 * @param jsonGenerator Jackson2 的 JSON 生成器
 * @param serializationContext 序列化上下文，可为null
 */
class JackSonJsonWriter(
    private val jsonGenerator: JsonGenerator,
    private val serializationContext: SerializerProvider?,
) : BaseJsonWriter {
    /**
     * 写入 JSON 对象，通过回调填充对象字段
     *
     * 回调抛出异常时仍会闭合当前对象后再向外抛出异常。
     *
     * @param objCall 对象写入回调
     */
    override fun setObject(objCall: (BaseJsonObjectWriter) -> BaseJsonObjectWriter) {
        jsonGenerator.writeStartObject()
        try {
            objCall(
                JackSonObjectWriter(
                    jsonGenerator,
                    serializationContext,
                ),
            )
        } finally {
            jsonGenerator.writeEndObject()
        }
    }

    /**
     * 写入 JSON 数组，通过回调填充数组元素
     *
     * 回调抛出异常时仍会闭合当前数组后再向外抛出异常。
     *
     * @param arrayCall 数组写入回调
     */
    override fun setArray(arrayCall: (BaseJsonArrayWriter) -> BaseJsonArrayWriter) {
        jsonGenerator.writeStartArray()
        try {
            arrayCall(JackSonArrayWriter(jsonGenerator, serializationContext))
        } finally {
            jsonGenerator.writeEndArray()
        }
    }

    /**
     * 写入字符串值
     *
     * @param string 待写入的字符串
     */
    override fun setString(string: String) {
        jsonGenerator.writeString(string)
    }

    /**
     * 写入数值
     *
     * @param number 待写入的数值
     */
    override fun setNumber(number: Number) {
        jsonGenerator.writeNumber(number)
    }

    /**
     * 写入布尔值
     *
     * @param boolean 待写入的布尔值
     */
    override fun setBoolean(boolean: Boolean) {
        jsonGenerator.writeBoolean(boolean)
    }

    /**
     * 写入 null 值
     */
    override fun setNull() {
        jsonGenerator.writeNull()
    }
}
