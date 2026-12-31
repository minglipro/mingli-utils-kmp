package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.databind.JsonNode
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Jackson2 JsonNode 的 JSON 读取器实现，将节点值读取为各种类型
 *
 * @param treeNode 待读取的 Jackson2 JsonNode 节点
 */
class JackSonJsonReader(private val treeNode: JsonNode) :
    JackSonReaderJudgment(treeNode),
    BaseJsonReader {
    /**
     * 将当前节点作为对象读取器返回。
     *
     * @return Jackson2 对象读取器
     * @throws JsonParserException 当前节点不是 JSON 对象时抛出
     */
    override fun getObject(): BaseJsonObjectReader {
        if (!treeNode.isObject) {
            throw JsonParserException("current node is not a JSON object")
        }
        return JackSonJsonObjectReader(treeNode)
    }

    /**
     * 将当前节点作为数组读取器返回。
     *
     * @return Jackson2 数组读取器
     * @throws JsonParserException 当前节点不是 JSON 数组时抛出
     */
    override fun getArray(): BaseJsonArrayReader {
        if (!treeNode.isArray) {
            throw JsonParserException("current node is not a JSON array")
        }
        return JackSonJsonArrayReader(treeNode)
    }

    /**
     * 读取当前节点的字符串值。
     *
     * @return 字符串值
     * @throws JsonParserException 当前节点不是字符串时抛出
     */
    override fun getString(): String = readString()

    /**
     * 读取当前节点的布尔值。
     *
     * @return 布尔值
     * @throws JsonParserException 当前节点不是布尔值时抛出
     */
    override fun getBoolean(): Boolean = readBoolean()

    /**
     * 读取当前节点的 Byte 值。
     *
     * @return Byte 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getByte(): Byte = readNumber().toByte()

    /**
     * 读取当前节点的 Short 值。
     *
     * @return Short 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getShort(): Short = readNumber().toShort()

    /**
     * 读取当前节点的 Int 值。
     *
     * @return Int 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getInt(): Int = readNumber().toInt()

    /**
     * 读取当前节点的 Long 值。
     *
     * @return Long 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getLong(): Long = readNumber().toLong()

    /**
     * 读取当前节点的 Float 值。
     *
     * @return Float 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getFloat(): Float = readNumber().toFloat()

    /**
     * 读取当前节点的 Double 值。
     *
     * @return Double 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getDouble(): Double = readNumber().toDouble()
    override fun getNumberString(): String {
        TODO("Not yet implemented")
    }

    /**
     * 读取当前节点的 BigInteger 值。
     *
     * @return BigInteger 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getBigInteger(): BigInteger = when (val number = readNumber()) {
        is BigInteger -> number
        is BigDecimal -> number.toBigInteger()
        else -> BigDecimal(number.toString()).toBigInteger()
    }

    /**
     * 读取当前节点的 BigDecimal 值。
     *
     * @return BigDecimal 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getBigDecimal(): BigDecimal = when (val number = readNumber()) {
        is BigDecimal -> number
        is BigInteger -> number.toBigDecimal()
        else -> BigDecimal(number.toString())
    }

    /**
     * 读取当前节点并要求它是字符串。
     *
     * @return 字符串值
     * @throws JsonParserException 当前节点不是字符串时抛出
     */
    private fun readString(): String {
        if (!treeNode.isTextual) {
            throw JsonParserException("current node is not a string")
        }
        return treeNode.textValue()
    }

    /**
     * 读取当前节点并要求它是布尔值。
     *
     * @return 布尔值
     * @throws JsonParserException 当前节点不是布尔值时抛出
     */
    private fun readBoolean(): Boolean {
        if (!treeNode.isBoolean) {
            throw JsonParserException("current node is not a boolean")
        }
        return treeNode.booleanValue()
    }

    /**
     * 读取当前节点并要求它是数字。
     *
     * @return 数字值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    private fun readNumber(): Number {
        if (!treeNode.isNumber) {
            throw JsonParserException("current node is not a number")
        }
        return treeNode.numberValue()
    }
}
