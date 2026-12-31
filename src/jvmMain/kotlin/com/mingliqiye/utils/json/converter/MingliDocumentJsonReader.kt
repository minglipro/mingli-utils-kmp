package com.mingliqiye.utils.json.converter

import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 mingli-document `Node` 的 JSON 读取器。
 *
 * 用于把文档树适配到 [BaseJsonReader]，供
 * [com.mingliqiye.utils.json.converters.base.BaseJsonConverter] 的反序列化逻辑使用。
 *
 * @param node 当前文档节点
 */
open class MingliDocumentJsonReader(protected val node: Node) : BaseJsonReader {
    /** 当前节点是否为 JSON 对象 */
    override val isObject: Boolean
        get() = node.isObject

    /** 当前节点是否为 JSON 数组 */
    override val isArray: Boolean
        get() = node.isArray

    /** 当前节点是否为 JSON 字符串 */
    override val isString: Boolean
        get() = node.isString

    /** 当前节点是否为 JSON 数值 */
    override val isNumber: Boolean
        get() = node.isNumber

    /** 当前节点是否为 JSON 布尔值 */
    override val isBoolean: Boolean
        get() = node.isBoolean

    /** 当前节点是否为 JSON null */
    override val isNull: Boolean
        get() = node.isNull

    /**
     * 将当前节点作为对象读取器返回。
     *
     * @return mingli-document 对象读取器
     * @throws JsonParserException 当前节点不是 JSON 对象时抛出
     */
    override fun getObject(): BaseJsonObjectReader {
        if (!node.isObject) {
            throw JsonParserException("current node is not a JSON object")
        }
        return MingliDocumentJsonObjectReader(node)
    }

    /**
     * 将当前节点作为数组读取器返回。
     *
     * @return mingli-document 数组读取器
     * @throws JsonParserException 当前节点不是 JSON 数组时抛出
     */
    override fun getArray(): BaseJsonArrayReader {
        if (!node.isArray) {
            throw JsonParserException("current node is not a JSON array")
        }
        return MingliDocumentJsonArrayReader(node)
    }

    /**
     * 读取当前节点的字符串值。
     *
     * @return 字符串值
     * @throws JsonParserException 当前节点不是字符串时抛出
     */
    override fun getString(): String = requireString(node)

    /**
     * 读取当前节点的布尔值。
     *
     * @return 布尔值
     * @throws JsonParserException 当前节点不是布尔值时抛出
     */
    override fun getBoolean(): Boolean = requireBoolean(node)

    /**
     * 读取当前节点的 Byte 数值。
     *
     * @return Byte 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getByte(): Byte = requireNumber(node).toByte()

    /**
     * 读取当前节点的 Short 数值。
     *
     * @return Short 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getShort(): Short = requireNumber(node).toShort()

    /**
     * 读取当前节点的 Int 数值。
     *
     * @return Int 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getInt(): Int = requireNumber(node).toInt()

    /**
     * 读取当前节点的 Long 数值。
     *
     * @return Long 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getLong(): Long = requireNumber(node).toLong()

    /**
     * 读取当前节点的 Float 数值。
     *
     * @return Float 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getFloat(): Float = requireNumber(node).toFloat()

    /**
     * 读取当前节点的 Double 数值。
     *
     * @return Double 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getDouble(): Double = requireNumber(node).toDouble()

    /**
     * 读取当前节点的 BigInteger 数值。
     *
     * @return BigInteger 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getNumberString(): String = getBigDecimal().toPlainString()

    override fun getBigInteger(): BigInteger = requireNumber(node).toBigInteger()

    /**
     * 读取当前节点的 BigDecimal 数值。
     *
     * @return BigDecimal 数值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getBigDecimal(): BigDecimal = requireNumber(node).toBigDecimal()
}

/**
 * 要求节点为字符串。
 *
 * @param node 待读取的节点
 * @return 字符串值
 * @throws JsonParserException 节点不是字符串时抛出
 */
internal fun requireString(node: Node): String = node.asStringOrNull()
    ?: throw JsonParserException("Expected string but was ${node.type.value}")

/**
 * 要求节点为布尔值。
 *
 * @param node 待读取的节点
 * @return 布尔值
 * @throws JsonParserException 节点不是布尔值时抛出
 */
internal fun requireBoolean(node: Node): Boolean = node.asBooleanOrNull()
    ?: throw JsonParserException("Expected boolean but was ${node.type.value}")

/**
 * 要求节点为数值。
 *
 * @param node 待读取的节点
 * @return 数值节点
 * @throws JsonParserException 节点不是数字时抛出
 */
internal fun requireNumber(node: Node): NumberNode = node.asNumberOrNull()
    ?: throw JsonParserException("Expected number but was ${node.type.value}")
