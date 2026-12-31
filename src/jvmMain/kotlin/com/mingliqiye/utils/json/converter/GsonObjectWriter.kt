package com.mingliqiye.utils.json.converter

import com.google.gson.stream.JsonWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter

/**
 * 基于 Gson [JsonWriter] 的 JSON 对象写入器实现，按字段名追加各类型值。
 *
 * @param writer Gson 流式 JSON 写入器
 */
class GsonObjectWriter(private val writer: JsonWriter) : BaseJsonObjectWriter {
    /**
     * 追加值为 null 的字段
     *
     * @param name 字段名
     * @return 当前对象写入器，便于链式调用
     */
    override fun addNull(name: String): BaseJsonObjectWriter {
        writer.name(name)
        writer.nullValue()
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
        writer.name(name)
        writer.value(value)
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
        writer.name(name)
        writer.value(value)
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
        writer.name(name)
        writer.value(value)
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
        writer.name(name)
        writer.beginObject()
        try {
            valueCaller(GsonObjectWriter(writer))
        } finally {
            writer.endObject()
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
        writer.name(name)
        writer.beginArray()
        try {
            valueCaller(GsonArrayWriter(writer))
        } finally {
            writer.endArray()
        }
        return this
    }
}
