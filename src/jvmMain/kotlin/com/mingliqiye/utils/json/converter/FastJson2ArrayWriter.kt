package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter

/**
 * 基于 Fastjson2 [JSONWriter] 的 JSON 数组写入器实现。
 *
 * @param writer Fastjson2 流式写入器
 */
class FastJson2ArrayWriter(private val writer: JSONWriter) : BaseJsonArrayWriter {
    /**
     * 追加 null 元素
     *
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNull(): BaseJsonArrayWriter {
        writer.writeNull()
        return this
    }

    /**
     * 追加字符串元素
     *
     * @param value 字符串值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addString(value: String): BaseJsonArrayWriter {
        writer.writeString(value)
        return this
    }

    /**
     * 追加数值元素
     *
     * @param value 数值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNumber(value: Number): BaseJsonArrayWriter {
        writer.writeAny(value)
        return this
    }

    /**
     * 追加布尔元素
     *
     * @param value 布尔值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addBoolean(value: Boolean): BaseJsonArrayWriter {
        writer.writeBool(value)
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
        writer.startObject()
        try {
            value(FastJson2ObjectWriter(writer))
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
        writer.startArray()
        try {
            value(FastJson2ArrayWriter(writer))
        } finally {
            writer.endArray()
        }
        return this
    }
}
