package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import com.mingliqiye.utils.json.converters.base.writeNumber
import tools.jackson.core.JsonGenerator
import tools.jackson.databind.SerializationContext

/**
 * 基于 Jackson3 JsonGenerator 的 JSON 对象写入器实现，按字段名追加各类型值
 *
 * @param jsonGenerator Jackson3 的 JSON 生成器
 * @param serializationContext 序列化上下文
 */
class JackSon3ObjectWriter(
    private val jsonGenerator: JsonGenerator,
    private val serializationContext: SerializationContext,
) : BaseJsonObjectWriter {
    /**
     * 写入字段名
     *
     * @param name 字段名
     * @return 当前 JsonGenerator 实例，便于链式调用
     */
    fun writeName(name: String): JsonGenerator = jsonGenerator.writeName(name)

    /**
     * 追加值为 null 的字段
     *
     * @param name 字段名
     * @return 当前对象写入器，便于链式调用
     */
    override fun addNull(name: String): BaseJsonObjectWriter {
        writeName(name)
        jsonGenerator.writeNull()
        return this
    }

    /**
     * 追加字符串字段
     *
     * @param name 字段名
     * @param value 字符串值
     * @return 当前对象写入器，便于链式调用
     */
    override fun addString(name: String, value: String): BaseJsonObjectWriter {
        writeName(name).writeString(value)
        return this
    }

    /**
     * 追加数值字段
     *
     * @param name 字段名
     * @param value 数值
     * @return 当前对象写入器，便于链式调用
     */
    override fun addNumber(name: String, value: Number): BaseJsonObjectWriter {
        writeName(name).writeNumber(value)
        return this
    }

    /**
     * 追加布尔字段
     *
     * @param name 字段名
     * @param value 布尔值
     * @return 当前对象写入器，便于链式调用
     */
    override fun addBoolean(name: String, value: Boolean): BaseJsonObjectWriter {
        writeName(name).writeBoolean(value)
        return this
    }

    /**
     * 追加对象字段，通过回调填充子对象
     *
     * 回调抛出异常时仍会闭合当前子对象后再向外抛出异常。
     *
     * @param name 字段名
     * @param valueCaller 子对象写入回调
     * @return 当前对象写入器，便于链式调用
     */
    override fun addObject(name: String, valueCaller: (BaseJsonObjectWriter) -> Unit): BaseJsonObjectWriter {
        writeName(name)
        jsonGenerator.writeStartObject()
        try {
            valueCaller(JackSon3ObjectWriter(jsonGenerator, serializationContext))
        } finally {
            jsonGenerator.writeEndObject()
        }
        return this
    }

    /**
     * 追加数组字段，通过回调填充数组元素
     *
     * 回调抛出异常时仍会闭合当前子数组后再向外抛出异常。
     *
     * @param name 字段名
     * @param valueCaller 数组写入回调
     * @return 当前对象写入器，便于链式调用
     */
    override fun addArray(name: String, valueCaller: (BaseJsonArrayWriter) -> Unit): BaseJsonObjectWriter {
        writeName(name)
        jsonGenerator.writeStartArray()
        try {
            valueCaller(JackSon3ArrayWriter(jsonGenerator, serializationContext))
        } finally {
            jsonGenerator.writeEndArray()
        }
        return this
    }
}
