package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter

/**
 * 基于 Fastjson2 [JSONWriter] 的 JSON 对象写入器实现。
 *
 * @param writer Fastjson2 流式写入器
 */
class FastJson2ObjectWriter(private val writer: JSONWriter) : BaseJsonObjectWriter {
    /**
     * 追加值为 null 的字段
     *
     * @param name 字段名
     * @return 当前对象写入器，便于链式调用
     */
    override fun addNull(name: String): BaseJsonObjectWriter {
        writer.writeName(name)
        writer.writeNull()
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
        writer.writeName(name)
        writer.writeString(value)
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
        writer.writeName(name)
        writer.writeAny(value)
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
        writer.writeName(name)
        writer.writeBool(value)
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
        writer.writeName(name)
        writer.startObject()
        try {
            valueCaller(FastJson2ObjectWriter(writer))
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
        writer.writeName(name)
        writer.startArray()
        try {
            valueCaller(FastJson2ArrayWriter(writer))
        } finally {
            writer.endArray()
        }
        return this
    }
}
