package com.mingliqiye.utils.json.converter

import com.mingliqiye.document.core.Node
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 mingli-document 对象节点的 JSON 对象读取器。
 *
 * @param node 对象节点；非对象节点时通过 [isObject] 返回 `false`
 */
class MingliDocumentJsonObjectReader(node: Node) :
    MingliDocumentJsonReader(node),
    BaseJsonObjectReader {
    /** 当前节点是否为 JSON 对象 */
    override val isObject: Boolean
        get() = node.isObject

    /**
     * 对象读取器不支持直接读取为对象，调用时抛出 [JsonParserException]。
     *
     * @throws JsonParserException 始终抛出
     */
    override fun getObject(): BaseJsonObjectReader =
        throw JsonParserException("not supported getObject on BaseJsonObjectReader")

    /**
     * 将当前节点作为数组读取器返回。
     *
     * @return mingli-document 数组读取器
     * @throws JsonParserException 当前节点不是 JSON 数组时抛出
     */
    override fun getArray() = super<MingliDocumentJsonReader>.getArray()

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
     * 读取指定字段的对象值。
     *
     * @param key 字段名
     * @return 对象读取器
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是对象时抛出
     */
    override fun getFieldObject(key: String): BaseJsonObjectReader {
        val value = field(key)
        if (!value.isObject) {
            throw JsonParserException("field $key is not a JSON object")
        }
        return MingliDocumentJsonObjectReader(value)
    }

    /**
     * 读取指定字段的数组值。
     *
     * @param key 字段名
     * @return 数组读取器
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数组时抛出
     */
    override fun getFieldArray(key: String): BaseJsonArrayReader {
        val value = field(key)
        if (!value.isArray) {
            throw JsonParserException("field $key is not a JSON array")
        }
        return MingliDocumentJsonArrayReader(value)
    }

    /**
     * 读取指定字段的字符串值。
     *
     * @param key 字段名
     * @return 字段的字符串值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是字符串时抛出
     */
    override fun getFieldString(key: String): String = requireString(field(key))

    /**
     * 读取指定字段的布尔值。
     *
     * @param key 字段名
     * @return 字段的布尔值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是布尔值时抛出
     */
    override fun getFieldBoolean(key: String): Boolean = requireBoolean(field(key))

    /**
     * 读取指定字段的 Byte 数值。
     *
     * @param key 字段名
     * @return 字段的 Byte 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldByte(key: String): Byte = requireNumber(field(key)).toByte()

    /**
     * 读取指定字段的 Short 数值。
     *
     * @param key 字段名
     * @return 字段的 Short 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldShort(key: String): Short = requireNumber(field(key)).toShort()

    /**
     * 读取指定字段的 Int 数值。
     *
     * @param key 字段名
     * @return 字段的 Int 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldInt(key: String): Int = requireNumber(field(key)).toInt()

    /**
     * 读取指定字段的 Long 数值。
     *
     * @param key 字段名
     * @return 字段的 Long 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldLong(key: String): Long = requireNumber(field(key)).toLong()

    /**
     * 读取指定字段的 Float 数值。
     *
     * @param key 字段名
     * @return 字段的 Float 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldFloat(key: String): Float = requireNumber(field(key)).toFloat()

    /**
     * 读取指定字段的 Double 数值。
     *
     * @param key 字段名
     * @return 字段的 Double 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldDouble(key: String): Double = requireNumber(field(key)).toDouble()
    override fun getFieldNumberString(key: String): String = field(key).asNumber().raw

    /**
     * 读取指定字段的 BigInteger 数值。
     *
     * @param key 字段名
     * @return 字段的 BigInteger 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldBigInteger(key: String): BigInteger = requireNumber(field(key)).toBigInteger()

    /**
     * 读取指定字段的 BigDecimal 数值。
     *
     * @param key 字段名
     * @return 字段的 BigDecimal 数值
     * @throws JsonParserException 字段不存在、当前节点不是对象或字段值不是数字时抛出
     */
    override fun getFieldBigDecimal(key: String): BigDecimal = requireNumber(field(key)).toBigDecimal()

    /**
     * 读取指定字段的节点。
     *
     * @param key 字段名
     * @return 字段节点
     * @throws JsonParserException 当前节点不是对象或字段不存在时抛出
     */
    private fun field(key: String): Node {
        val objectNode = node.asObjectOrNull()
            ?: throw JsonParserException("current node is not a JSON object")
        return objectNode[key] ?: throw JsonParserException("field not found: $key")
    }
}
