package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.converter.FastJson2ArrayWriter
import com.mingliqiye.utils.json.converter.FastJson2ObjectWriter

/**
 * 基于 Fastjson2 [JSONWriter] 的 JSON 写入器实现。
 *
 * @param writer Fastjson2 流式写入器
 */
class FastJson2JsonWriter(private val writer: JSONWriter) : BaseJsonWriter {
    /**
     * 写入 JSON 对象，通过回调填充对象字段
     *
     * 回调抛出异常时仍会闭合当前对象后再向外抛出异常。
     *
     * @param objCall 对象写入回调
     */
    override fun setObject(objCall: (BaseJsonObjectWriter) -> BaseJsonObjectWriter) {
        writer.startObject()
        try {
            objCall(FastJson2ObjectWriter(writer))
        } finally {
            writer.endObject()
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
        writer.startArray()
        try {
            arrayCall(FastJson2ArrayWriter(writer))
        } finally {
            writer.endArray()
        }
    }

    /**
     * 写入字符串值
     *
     * @param string 待写入的字符串
     */
    override fun setString(string: String) {
        writer.writeString(string)
    }

    /**
     * 写入数值
     *
     * @param number 待写入的数值
     */
    override fun setNumber(number: Number) {
        writer.writeAny(number)
    }

    /**
     * 写入布尔值
     *
     * @param boolean 待写入的布尔值
     */
    override fun setBoolean(boolean: Boolean) {
        writer.writeBool(boolean)
    }

    /**
     * 写入 null 值
     */
    override fun setNull() {
        writer.writeNull()
    }
}
