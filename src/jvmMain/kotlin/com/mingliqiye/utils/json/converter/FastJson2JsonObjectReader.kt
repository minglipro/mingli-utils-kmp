package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader

/**
 * 基于 Fastjson2 [JSONObject] 的 JSON 对象读取器实现。
 *
 * @param element Fastjson2 对象
 */
class FastJson2JsonObjectReader(private val element: JSONObject) :
    FastJson2ReaderJudgment(element),
    BaseJsonObjectReader {
    /**
     * 读取字段；字段不存在时抛出异常。
     */
    private fun field(key: String): Any? {
        if (!element.containsKey(key)) {
            throw JsonParserException("field not found: $key")
        }
        return element[key]
    }

    /**
     * 读取指定字段并要求它是 Fastjson2 对象。
     *
     * @param key 字段名
     * @return Fastjson2 对象
     * @throws JsonParserException 字段不存在或字段值不是 JSON 对象时抛出
     */
    private fun objectField(key: String): JSONObject {
        val value = field(key)
        if (value !is JSONObject) {
            throw JsonParserException("field $key is not a JSON object")
        }
        return value
    }

    /**
     * 读取指定字段并要求它是 Fastjson2 数组。
     *
     * @param key 字段名
     * @return Fastjson2 数组
     * @throws JsonParserException 字段不存在或字段值不是 JSON 数组时抛出
     */
    private fun arrayField(key: String): JSONArray {
        val value = field(key)
        if (value !is JSONArray) {
            throw JsonParserException("field $key is not a JSON array")
        }
        return value
    }

    /**
     * 读取指定字段的对象值。
     *
     * @param key 字段名
     * @return 对象读取器
     * @throws JsonParserException 字段不存在或字段值不是 JSON 对象时抛出
     */
    override fun getFieldObject(key: String): BaseJsonObjectReader = FastJson2JsonObjectReader(objectField(key))

    /**
     * 读取指定字段的数组值。
     *
     * @param key 字段名
     * @return 数组读取器
     * @throws JsonParserException 字段不存在或字段值不是 JSON 数组时抛出
     */
    override fun getFieldArray(key: String): BaseJsonArrayReader = FastJson2JsonArrayReader(arrayField(key))

    /**
     * 读取指定字段的字符串值。
     *
     * @param key 字段名
     * @return 字段的字符串值
     * @throws JsonParserException 字段不存在或字段值不是字符串时抛出
     */
    override fun getFieldString(key: String): String = field(key) as? String
        ?: throw JsonParserException("field $key is not a string")

    /**
     * 读取指定字段的布尔值。
     *
     * @param key 字段名
     * @return 字段的布尔值
     * @throws JsonParserException 字段不存在或字段值不是布尔值时抛出
     */
    override fun getFieldBoolean(key: String): Boolean = field(key) as? Boolean
        ?: throw JsonParserException("field $key is not a boolean")

    /**
     * 读取指定字段的 Byte 数值。
     *
     * @param key 字段名
     * @return 字段的 Byte 数值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    override fun getFieldByte(key: String): Byte = numberField(key).toByte()

    /**
     * 读取指定字段的 Short 数值。
     *
     * @param key 字段名
     * @return 字段的 Short 数值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    override fun getFieldShort(key: String): Short = numberField(key).toShort()

    /**
     * 读取指定字段的 Int 数值。
     *
     * @param key 字段名
     * @return 字段的 Int 数值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    override fun getFieldInt(key: String): Int = numberField(key).toInt()

    /**
     * 读取指定字段的 Long 数值。
     *
     * @param key 字段名
     * @return 字段的 Long 数值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    override fun getFieldLong(key: String): Long = numberField(key).toLong()

    /**
     * 读取指定字段的 Float 数值。
     *
     * @param key 字段名
     * @return 字段的 Float 数值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    override fun getFieldFloat(key: String): Float = numberField(key).toFloat()

    /**
     * 读取指定字段的 Double 数值。
     *
     * @param key 字段名
     * @return 字段的 Double 数值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    override fun getFieldDouble(key: String): Double = numberField(key).toDouble()

    override fun getFieldNumberString(key: String): String = numberField(key).toString()

    /** 对象读取器始终表示 JSON 对象 */
    override val isObject: Boolean
        get() = true

    /**
     * 读取数字字段。
     */
    private fun numberField(key: String): Number =
        field(key) as? Number ?: throw JsonParserException("field $key is not a number")
}
