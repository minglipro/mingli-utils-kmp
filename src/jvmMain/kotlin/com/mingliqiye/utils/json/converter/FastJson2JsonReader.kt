package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Fastjson2 解析值的 JSON 读取器实现。
 *
 * @param value Fastjson2 解析出的值
 */
class FastJson2JsonReader(private val value: Any?) :
    FastJson2ReaderJudgment(value),
    BaseJsonReader {
    /**
     * 将当前值作为对象读取器返回。
     *
     * @return 对象读取器
     * @throws JsonParserException 当前值不是 JSON 对象时抛出
     */
    override fun getObject(): BaseJsonObjectReader {
        if (value !is JSONObject) {
            throw JsonParserException("current value is not a JSON object")
        }
        return FastJson2JsonObjectReader(value)
    }

    /**
     * 将当前值作为数组读取器返回。
     *
     * @return 数组读取器
     * @throws JsonParserException 当前值不是 JSON 数组时抛出
     */
    override fun getArray(): BaseJsonArrayReader {
        if (value !is JSONArray) {
            throw JsonParserException("current value is not a JSON array")
        }
        return FastJson2JsonArrayReader(value)
    }

    /**
     * 读取当前值为字符串。
     *
     * @return 字符串值
     * @throws JsonParserException 当前值不是字符串时抛出
     */
    override fun getString(): String = value as? String
        ?: throw JsonParserException("current value is not a string")

    /**
     * 读取当前值的布尔值。
     *
     * @return 布尔值
     * @throws JsonParserException 当前值不是布尔值时抛出
     */
    override fun getBoolean(): Boolean = value as? Boolean
        ?: throw JsonParserException("current value is not a boolean")

    /**
     * 读取当前值的 Byte 数值。
     *
     * @return Byte 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getByte(): Byte = number().toByte()

    /**
     * 读取当前值的 Short 数值。
     *
     * @return Short 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getShort(): Short = number().toShort()

    /**
     * 读取当前值的 Int 数值。
     *
     * @return Int 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getInt(): Int = number().toInt()

    /**
     * 读取当前值的 Long 数值。
     *
     * @return Long 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getLong(): Long = number().toLong()

    /**
     * 读取当前值的 Float 数值。
     *
     * @return Float 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getFloat(): Float = number().toFloat()

    /**
     * 读取当前值的 Double 数值。
     *
     * @return Double 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getDouble(): Double = number().toDouble()

    /**
     * 读取当前值为 BigInteger，尽量保留原始整数值。
     *
     * @return BigInteger 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getNumberString(): String = getBigDecimal().toPlainString()

    override fun getBigInteger(): BigInteger = when (val number = number()) {
        is BigInteger -> number
        is BigDecimal -> number.toBigInteger()
        else -> BigDecimal(number.toString()).toBigInteger()
    }

    /**
     * 读取当前值为 BigDecimal，尽量保留原始小数值。
     *
     * @return BigDecimal 数值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    override fun getBigDecimal(): BigDecimal = when (val number = number()) {
        is BigDecimal -> number
        is BigInteger -> number.toBigDecimal()
        else -> BigDecimal(number.toString())
    }

    /**
     * 将当前值读取为数字。
     *
     * @return 数字值
     * @throws JsonParserException 当前值不是数字时抛出
     */
    private fun number(): Number = value as? Number ?: throw JsonParserException("current value is not a number")
}
