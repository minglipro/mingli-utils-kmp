package com.mingliqiye.utils.json.converter

import com.google.gson.stream.JsonWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter

/**
 * 基于 Gson [JsonWriter] 的 JSON 数组写入器实现，向数组追加各类型元素。
 *
 * @param writer Gson 流式 JSON 写入器
 */
class GsonArrayWriter(private val writer: JsonWriter) : BaseJsonArrayWriter {
    /**
     * 追加 null 元素
     *
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNull(): BaseJsonArrayWriter {
        writer.nullValue()
        return this
    }

    /**
     * 追加字符串元素
     *
     * @param value 字符串值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addString(value: String): BaseJsonArrayWriter {
        writer.value(value)
        return this
    }

    /**
     * 追加数值元素
     *
     * @param value 数值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNumber(value: Number): BaseJsonArrayWriter {
        writer.value(value)
        return this
    }

    /**
     * 追加布尔元素
     *
     * @param value 布尔值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addBoolean(value: Boolean): BaseJsonArrayWriter {
        writer.value(value)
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
    override fun addObject(value: (BaseJsonObjectWriter) -> Unit): BaseJsonArrayWriter {
        writer.beginObject()
        try {
            value(GsonObjectWriter(writer))
        } finally {
            writer.endObject()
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
    override fun addArray(value: (BaseJsonArrayWriter) -> Unit): BaseJsonArrayWriter {
        writer.beginArray()
        try {
            value(GsonArrayWriter(writer))
        } finally {
            writer.endArray()
        }
        return this
    }
}
