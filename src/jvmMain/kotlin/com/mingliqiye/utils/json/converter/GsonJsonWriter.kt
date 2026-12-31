package com.mingliqiye.utils.json.converter

import com.google.gson.stream.JsonWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter

/**
 * 基于 Gson [JsonWriter] 的 JSON 写入器实现。
 *
 * 对象/数组写入时自动补全起止标记，值类型通过 Gson 的流式 writer 输出。
 *
 * @param writer Gson 流式 JSON 写入器
 */
class GsonJsonWriter(private val writer: JsonWriter) : BaseJsonWriter {
    /**
     * 写入 JSON 对象，通过回调填充对象字段
     *
     * 回调抛出异常时仍会闭合当前对象后再向外抛出异常。
     *
     * @param objCall 对象写入回调
     */
    override fun setObject(objCall: (BaseJsonObjectWriter) -> BaseJsonObjectWriter) {
        writer.beginObject()
        try {
            objCall(GsonObjectWriter(writer))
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
        writer.beginArray()
        try {
            arrayCall(GsonArrayWriter(writer))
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
        writer.value(string)
    }

    /**
     * 写入数值
     *
     * @param number 待写入的数值
     */
    override fun setNumber(number: Number) {
        writer.value(number)
    }

    /**
     * 写入布尔值
     *
     * @param boolean 待写入的布尔值
     */
    override fun setBoolean(boolean: Boolean) {
        writer.value(boolean)
    }

    /**
     * 写入 null 值
     */
    override fun setNull() {
        writer.nullValue()
    }
}
