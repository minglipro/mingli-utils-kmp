package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Fastjson2 [JSONArray] 的 JSON 数组读取器实现。
 *
 * @param element Fastjson2 数组
 */
class FastJson2JsonArrayReader(private val element: JSONArray) :
    FastJson2ReaderJudgment(element),
    BaseJsonArrayReader {
    override val isArray: Boolean
        get() = true

    /**
     * 读取指定索引；越界时抛出异常。
     */
    private fun at(index: Int): Any? {
        if (index !in element.indices) {
            throw JsonParserException("array index out of bounds: $index")
        }
        return element[index]
    }

    /**
     * 读取指定索引并要求它是 Fastjson2 对象。
     *
     * @param index 数组索引
     * @return Fastjson2 对象
     * @throws JsonParserException 下标越界或元素不是 JSON 对象时抛出
     */
    private fun objectAt(index: Int): JSONObject {
        val value = at(index)
        if (value !is JSONObject) {
            throw JsonParserException("array element $index is not a JSON object")
        }
        return value
    }

    /**
     * 读取指定索引并要求它是 Fastjson2 数组。
     *
     * @param index 数组索引
     * @return Fastjson2 数组
     * @throws JsonParserException 下标越界或元素不是 JSON 数组时抛出
     */
    private fun arrayAt(index: Int): JSONArray {
        val value = at(index)
        if (value !is JSONArray) {
            throw JsonParserException("array element $index is not a JSON array")
        }
        return value
    }

    /**
     * 读取指定索引的对象元素。
     *
     * @param key 数组索引
     * @return 对象读取器
     * @throws JsonParserException 下标越界或元素不是 JSON 对象时抛出
     */
    override fun getIndexObject(key: Int): BaseJsonObjectReader = FastJson2JsonObjectReader(objectAt(key))

    /**
     * 读取指定索引的数组元素。
     *
     * @param key 数组索引
     * @return 数组读取器
     * @throws JsonParserException 下标越界或元素不是 JSON 数组时抛出
     */
    override fun getIndexArray(key: Int): BaseJsonArrayReader = FastJson2JsonArrayReader(arrayAt(key))

    /**
     * 读取指定索引的字符串元素。
     *
     * @param key 数组索引
     * @return 元素的字符串值
     * @throws JsonParserException 下标越界或元素不是字符串时抛出
     */
    override fun getIndexString(key: Int): String = at(key) as? String
        ?: throw JsonParserException("array element $key is not a string")

    /**
     * 读取指定索引的布尔元素。
     *
     * @param key 数组索引
     * @return 元素的布尔值
     * @throws JsonParserException 下标越界或元素不是布尔值时抛出
     */
    override fun getIndexBoolean(key: Int): Boolean = at(key) as? Boolean
        ?: throw JsonParserException("array element $key is not a boolean")

    /**
     * 读取指定索引的 Byte 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Byte 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexByte(key: Int): Byte = numberAt(key).toByte()

    /**
     * 读取指定索引的 Short 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Short 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexShort(key: Int): Short = numberAt(key).toShort()

    /**
     * 读取指定索引的 Int 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Int 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexInt(key: Int): Int = numberAt(key).toInt()

    /**
     * 读取指定索引的 Long 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Long 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexLong(key: Int): Long = numberAt(key).toLong()

    /**
     * 读取指定索引的 Float 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Float 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexFloat(key: Int): Float = numberAt(key).toFloat()

    /**
     * 读取指定索引的 Double 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Double 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexDouble(key: Int): Double = numberAt(key).toDouble()
    override fun getIndexNumberString(key: Int): String = numberAt(key).toString()

    /**
     * 读取指定索引的 BigInteger 数值元素，尽量保留原始整数值。
     *
     * @param key 数组索引
     * @return 元素的 BigInteger 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexBigInteger(key: Int): BigInteger = when (val number = numberAt(key)) {
        is BigInteger -> number
        is BigDecimal -> number.toBigInteger()
        else -> BigDecimal(number.toString()).toBigInteger()
    }

    /**
     * 读取指定索引的 BigDecimal 数值元素，尽量保留原始小数值。
     *
     * @param key 数组索引
     * @return 元素的 BigDecimal 数值
     * @throws JsonParserException 下标越界或元素不是数字时抛出
     */
    override fun getIndexBigDecimal(key: Int): BigDecimal = when (val number = numberAt(key)) {
        is BigDecimal -> number
        is BigInteger -> number.toBigDecimal()
        else -> BigDecimal(number.toString())
    }

    /**
     * 读取数字元素。
     */
    private fun numberAt(index: Int): Number =
        at(index) as? Number ?: throw JsonParserException("array element $index is not a number")
}
