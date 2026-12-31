package com.mingliqiye.utils.json.converter

import com.mingliqiye.document.core.Node
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 mingli-document 数组节点的 JSON 数组读取器。
 *
 * @param node 数组节点；非数组节点时通过 [isArray] 返回 `false`
 */
class MingliDocumentJsonArrayReader(node: Node) :
    MingliDocumentJsonReader(node),
    BaseJsonArrayReader {
    /** 当前节点是否为 JSON 数组 */
    override val isArray: Boolean
        get() = node.isArray

    /**
     * 将当前节点作为对象读取器返回。
     *
     * @return mingli-document 对象读取器
     * @throws JsonParserException 当前节点不是 JSON 对象时抛出
     */
    override fun getObject() = super<MingliDocumentJsonReader>.getObject()

    /**
     * 数组读取器不支持直接读取为数组，调用时抛出 [JsonParserException]。
     *
     * @throws JsonParserException 始终抛出
     */
    override fun getArray(): BaseJsonArrayReader =
        throw JsonParserException("not supported getArray on BaseJsonArrayReader")

    /**
     * 读取当前节点的字符串值。
     *
     * @return 字符串值
     * @throws JsonParserException 当前节点不是字符串时抛出
     */
    override fun getString() = super<MingliDocumentJsonReader>.getString()

    /**
     * 读取当前节点的布尔值。
     *
     * @return 布尔值
     * @throws JsonParserException 当前节点不是布尔值时抛出
     */
    override fun getBoolean() = super<MingliDocumentJsonReader>.getBoolean()

    /**
     * 读取当前节点的 Byte 数值。
     *
     * @return Byte 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getByte() = super<MingliDocumentJsonReader>.getByte()

    /**
     * 读取当前节点的 Short 数值。
     *
     * @return Short 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getShort() = super<MingliDocumentJsonReader>.getShort()

    /**
     * 读取当前节点的 Int 数值。
     *
     * @return Int 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getInt() = super<MingliDocumentJsonReader>.getInt()

    /**
     * 读取当前节点的 Long 数值。
     *
     * @return Long 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getLong() = super<MingliDocumentJsonReader>.getLong()

    /**
     * 读取当前节点的 Float 数值。
     *
     * @return Float 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getFloat() = super<MingliDocumentJsonReader>.getFloat()

    /**
     * 读取当前节点的 Double 数值。
     *
     * @return Double 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getDouble() = super<MingliDocumentJsonReader>.getDouble()

    /**
     * 读取当前节点的 BigInteger 数值。
     *
     * @return BigInteger 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getNumberString(): String = getBigDecimal().toPlainString()

    override fun getBigInteger() = super<MingliDocumentJsonReader>.getBigInteger()

    /**
     * 读取当前节点的 BigDecimal 数值。
     *
     * @return BigDecimal 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getBigDecimal() = super<MingliDocumentJsonReader>.getBigDecimal()

    /**
     * 读取指定索引的对象元素。
     *
     * @param key 数组索引
     * @return 对象读取器
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是对象时抛出
     */
    override fun getIndexObject(key: Int): BaseJsonObjectReader {
        val value = element(key)
        if (!value.isObject) {
            throw JsonParserException("array element $key is not a JSON object")
        }
        return MingliDocumentJsonObjectReader(value)
    }

    /**
     * 读取指定索引的数组元素。
     *
     * @param key 数组索引
     * @return 数组读取器
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数组时抛出
     */
    override fun getIndexArray(key: Int): BaseJsonArrayReader {
        val value = element(key)
        if (!value.isArray) {
            throw JsonParserException("array element $key is not a JSON array")
        }
        return MingliDocumentJsonArrayReader(value)
    }

    /**
     * 读取指定索引的字符串元素。
     *
     * @param key 数组索引
     * @return 元素的字符串值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是字符串时抛出
     */
    override fun getIndexString(key: Int): String = requireString(element(key))

    /**
     * 读取指定索引的布尔元素。
     *
     * @param key 数组索引
     * @return 元素的布尔值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是布尔值时抛出
     */
    override fun getIndexBoolean(key: Int): Boolean = requireBoolean(element(key))

    /**
     * 读取指定索引的 Byte 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Byte 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexByte(key: Int): Byte = requireNumber(element(key)).toByte()

    /**
     * 读取指定索引的 Short 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Short 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexShort(key: Int): Short = requireNumber(element(key)).toShort()

    /**
     * 读取指定索引的 Int 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Int 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexInt(key: Int): Int = requireNumber(element(key)).toInt()

    /**
     * 读取指定索引的 Long 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Long 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexLong(key: Int): Long = requireNumber(element(key)).toLong()

    /**
     * 读取指定索引的 Float 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Float 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexFloat(key: Int): Float = requireNumber(element(key)).toFloat()

    /**
     * 读取指定索引的 Double 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Double 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexDouble(key: Int): Double = requireNumber(element(key)).toDouble()

    override fun getIndexNumberString(key: Int): String = element(key).asNumber().raw

    /**
     * 读取指定索引的 BigInteger 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 BigInteger 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexBigInteger(key: Int): BigInteger = requireNumber(element(key)).toBigInteger()

    /**
     * 读取指定索引的 BigDecimal 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 BigDecimal 数值
     * @throws JsonParserException 索引越界、当前节点不是数组或元素不是数字时抛出
     */
    override fun getIndexBigDecimal(key: Int): BigDecimal = requireNumber(element(key)).toBigDecimal()

    /**
     * 读取指定索引的数组元素。
     *
     * @param index 数组索引
     * @return 数组元素
     * @throws JsonParserException 当前节点不是数组或索引越界时抛出
     */
    private fun element(index: Int): Node {
        val arrayNode = node.asArrayOrNull()
            ?: throw JsonParserException("current node is not a JSON array")
        if (index !in 0 until arrayNode.size) {
            throw JsonParserException("array index out of bounds: $index")
        }
        return arrayNode[index] ?: throw JsonParserException("array element $index is missing")
    }
}
