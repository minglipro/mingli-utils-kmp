package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.databind.JsonNode
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Jackson2 JsonNode 的 JSON 对象读取器实现，按字段名读取各类型值
 *
 * @param treeNode 待读取的 Jackson2 JsonNode 对象节点
 */
class JackSonJsonObjectReader(private val treeNode: JsonNode) :
    JackSonReaderJudgment(treeNode),
    BaseJsonObjectReader {
    /**
     * 读取指定字段的对象值。
     *
     * @param key 字段名
     * @return 对象读取器
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是对象时抛出
     */
    override fun getFieldObject(key: String): BaseJsonObjectReader = JackSonJsonObjectReader(objectField(key))

    /**
     * 读取指定字段的数组值。
     *
     * @param key 字段名
     * @return 数组读取器
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数组时抛出
     */
    override fun getFieldArray(key: String): BaseJsonArrayReader = JackSonJsonArrayReader(arrayField(key))

    /**
     * 读取指定字段的字符串值。
     *
     * @param key 字段名
     * @return 字段的字符串值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是字符串时抛出
     */
    override fun getFieldString(key: String): String = stringField(key)

    /**
     * 读取指定字段的布尔值。
     *
     * @param key 字段名
     * @return 字段的布尔值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是布尔值时抛出
     */
    override fun getFieldBoolean(key: String): Boolean = booleanField(key)

    /**
     * 读取指定字段的 Byte 数值。
     *
     * @param key 字段名
     * @return 字段的 Byte 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldByte(key: String): Byte = numberField(key).toByte()

    /**
     * 读取指定字段的 Short 数值。
     *
     * @param key 字段名
     * @return 字段的 Short 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldShort(key: String): Short = numberField(key).toShort()

    /**
     * 读取指定字段的 Int 数值。
     *
     * @param key 字段名
     * @return 字段的 Int 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldInt(key: String): Int = numberField(key).toInt()

    /**
     * 读取指定字段的 Long 数值。
     *
     * @param key 字段名
     * @return 字段的 Long 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldLong(key: String): Long = numberField(key).toLong()

    /**
     * 读取指定字段的 Float 数值。
     *
     * @param key 字段名
     * @return 字段的 Float 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldFloat(key: String): Float = numberField(key).toFloat()

    /**
     * 读取指定字段的 Double 数值。
     *
     * @param key 字段名
     * @return 字段的 Double 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldDouble(key: String): Double = numberField(key).toDouble()
    override fun getFieldNumberString(key: String): String = stringField(key)

    /**
     * 读取指定字段的 BigInteger 数值。
     *
     * @param key 字段名
     * @return 字段的 BigInteger 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldBigInteger(key: String): BigInteger = when (val number = numberField(key)) {
        is BigInteger -> number
        is BigDecimal -> number.toBigInteger()
        else -> BigDecimal(number.toString()).toBigInteger()
    }

    /**
     * 读取指定字段的 BigDecimal 数值。
     *
     * @param key 字段名
     * @return 字段的 BigDecimal 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldBigDecimal(key: String): BigDecimal = when (val number = numberField(key)) {
        is BigDecimal -> number
        is BigInteger -> number.toBigDecimal()
        else -> BigDecimal(number.toString())
    }

    /** 当前节点是否为 JSON 对象 */
    override val isObject: Boolean
        get() = treeNode.isObject

    /**
     * 读取指定字段；字段不存在时抛出异常。
     *
     * @param key 字段名
     * @return 字段节点
     * @throws JsonParserException 字段不存在或当前节点不是对象时抛出
     */
    private fun field(key: String): JsonNode = treeNode[key] ?: throw JsonParserException("field not found: $key")

    /**
     * 读取指定字段并要求它是对象。
     *
     * @param key 字段名
     * @return 对象节点
     * @throws JsonParserException 字段不存在或字段值不是对象时抛出
     */
    private fun objectField(key: String): JsonNode {
        val value = field(key)
        if (!value.isObject) {
            throw JsonParserException("field $key is not a JSON object")
        }
        return value
    }

    /**
     * 读取指定字段并要求它是数组。
     *
     * @param key 字段名
     * @return 数组节点
     * @throws JsonParserException 字段不存在或字段值不是数组时抛出
     */
    private fun arrayField(key: String): JsonNode {
        val value = field(key)
        if (!value.isArray) {
            throw JsonParserException("field $key is not a JSON array")
        }
        return value
    }

    /**
     * 读取指定字段并要求它是字符串。
     *
     * @param key 字段名
     * @return 字符串值
     * @throws JsonParserException 字段不存在或字段值不是字符串时抛出
     */
    private fun stringField(key: String): String {
        val value = field(key)
        if (!value.isTextual) {
            throw JsonParserException("field $key is not a string")
        }
        return value.textValue()
    }

    /**
     * 读取指定字段并要求它是布尔值。
     *
     * @param key 字段名
     * @return 布尔值
     * @throws JsonParserException 字段不存在或字段值不是布尔值时抛出
     */
    private fun booleanField(key: String): Boolean {
        val value = field(key)
        if (!value.isBoolean) {
            throw JsonParserException("field $key is not a boolean")
        }
        return value.booleanValue()
    }

    /**
     * 读取指定字段并要求它是数字。
     *
     * @param key 字段名
     * @return 数字值
     * @throws JsonParserException 字段不存在或字段值不是数字时抛出
     */
    private fun numberField(key: String): Number {
        val value = field(key)
        if (!value.isNumber) {
            throw JsonParserException("field $key is not a number")
        }
        return value.numberValue()
    }
}
