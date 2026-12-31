package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.databind.JsonNode
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Jackson2 JsonNode 的 JSON 数组读取器实现，按索引读取各类型值
 *
 * @param treeNode 待读取的 Jackson2 JsonNode 数组节点
 */
class JackSonJsonArrayReader(private val treeNode: JsonNode) :
    JackSonReaderJudgment(treeNode),
    BaseJsonArrayReader {
    override val isArray: Boolean
        get() = true

    /**
     * 读取指定索引的对象元素。
     *
     * @param key 数组索引
     * @return 对象读取器
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是对象时抛出
     */
    override fun getIndexObject(key: Int): BaseJsonObjectReader = JackSonJsonObjectReader(objectAt(key))

    /**
     * 读取指定索引的数组元素。
     *
     * @param key 数组索引
     * @return 数组读取器
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数组时抛出
     */
    override fun getIndexArray(key: Int): BaseJsonArrayReader = JackSonJsonArrayReader(arrayAt(key))

    /**
     * 读取指定索引的字符串元素。
     *
     * @param key 数组索引
     * @return 元素的字符串值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是字符串时抛出
     */
    override fun getIndexString(key: Int): String = stringAt(key)

    /**
     * 读取指定索引的布尔元素。
     *
     * @param key 数组索引
     * @return 元素的布尔值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是布尔值时抛出
     */
    override fun getIndexBoolean(key: Int): Boolean = booleanAt(key)

    /**
     * 读取指定索引的 Byte 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Byte 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexByte(key: Int): Byte = numberAt(key).toByte()

    /**
     * 读取指定索引的 Short 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Short 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexShort(key: Int): Short = numberAt(key).toShort()

    /**
     * 读取指定索引的 Int 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Int 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexInt(key: Int): Int = numberAt(key).toInt()

    /**
     * 读取指定索引的 Long 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Long 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexLong(key: Int): Long = numberAt(key).toLong()

    /**
     * 读取指定索引的 Float 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Float 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexFloat(key: Int): Float = numberAt(key).toFloat()

    /**
     * 读取指定索引的 Double 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Double 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexDouble(key: Int): Double = numberAt(key).toDouble()
    override fun getIndexNumberString(key: Int): String = stringAt(key)

    /**
     * 读取指定索引的 BigInteger 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 BigInteger 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexBigInteger(key: Int): BigInteger = when (val number = numberAt(key)) {
        is BigInteger -> number
        is BigDecimal -> number.toBigInteger()
        else -> BigDecimal(number.toString()).toBigInteger()
    }

    /**
     * 读取指定索引的 BigDecimal 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 BigDecimal 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexBigDecimal(key: Int): BigDecimal = when (val number = numberAt(key)) {
        is BigDecimal -> number
        is BigInteger -> number.toBigDecimal()
        else -> BigDecimal(number.toString())
    }

    /**
     * 读取指定索引；越界或当前节点不是数组时抛出异常。
     *
     * @param index 数组索引
     * @return 元素节点
     * @throws JsonParserException 索引越界或当前节点不是数组时抛出
     */
    private fun at(index: Int): JsonNode =
        treeNode[index] ?: throw JsonParserException("array index out of bounds: $index")

    /**
     * 读取指定索引并要求它是对象。
     *
     * @param index 数组索引
     * @return 对象节点
     * @throws JsonParserException 索引越界或元素不是对象时抛出
     */
    private fun objectAt(index: Int): JsonNode {
        val value = at(index)
        if (!value.isObject) {
            throw JsonParserException("array element $index is not a JSON object")
        }
        return value
    }

    /**
     * 读取指定索引并要求它是数组。
     *
     * @param index 数组索引
     * @return 数组节点
     * @throws JsonParserException 索引越界或元素不是数组时抛出
     */
    private fun arrayAt(index: Int): JsonNode {
        val value = at(index)
        if (!value.isArray) {
            throw JsonParserException("array element $index is not a JSON array")
        }
        return value
    }

    /**
     * 读取指定索引并要求它是字符串。
     *
     * @param index 数组索引
     * @return 字符串值
     * @throws JsonParserException 索引越界或元素不是字符串时抛出
     */
    private fun stringAt(index: Int): String {
        val value = at(index)
        if (!value.isTextual) {
            throw JsonParserException("array element $index is not a string")
        }
        return value.textValue()
    }

    /**
     * 读取指定索引并要求它是布尔值。
     *
     * @param index 数组索引
     * @return 布尔值
     * @throws JsonParserException 索引越界或元素不是布尔值时抛出
     */
    private fun booleanAt(index: Int): Boolean {
        val value = at(index)
        if (!value.isBoolean) {
            throw JsonParserException("array element $index is not a boolean")
        }
        return value.booleanValue()
    }

    /**
     * 读取指定索引并要求它是数字。
     *
     * @param index 数组索引
     * @return 数字值
     * @throws JsonParserException 索引越界或元素不是数字时抛出
     */
    private fun numberAt(index: Int): Number {
        val value = at(index)
        if (!value.isNumber) {
            throw JsonParserException("array element $index is not a number")
        }
        return value.numberValue()
    }
}
