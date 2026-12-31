package com.mingliqiye.utils.json.converter

import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Gson [JsonElement] 的 JSON 读取器实现，将节点值读取为各种类型。
 *
 * @param element 待读取的 Gson 节点
 */
class GsonJsonReader(private val element: JsonElement) :
    GsonReaderJudgment(element),
    BaseJsonReader {
    /**
     * 将当前节点作为对象读取器返回。
     *
     * @return 对象读取器
     * @throws JsonParserException 当前节点不是对象时抛出
     */
    override fun getObject(): BaseJsonObjectReader {
        if (!element.isJsonObject) {
            throw JsonParserException("current element is not a JSON object")
        }
        return GsonJsonObjectReader(element.asJsonObject)
    }

    /**
     * 将当前节点作为数组读取器返回。
     *
     * @return 数组读取器
     * @throws JsonParserException 当前节点不是数组时抛出
     */
    override fun getArray(): BaseJsonArrayReader {
        if (!element.isJsonArray) {
            throw JsonParserException("current element is not a JSON array")
        }
        return GsonJsonArrayReader(element.asJsonArray)
    }

    /**
     * 读取当前节点的字符串值。
     *
     * @return 字符串值
     * @throws JsonParserException 当前节点不是字符串时抛出
     */
    override fun getString(): String = element.requireGsonString()

    /**
     * 读取当前节点的布尔值。
     *
     * @return 布尔值
     * @throws JsonParserException 当前节点不是布尔值时抛出
     */
    override fun getBoolean(): Boolean = element.requireGsonBoolean()

    /**
     * 读取当前节点的 Byte 值。
     *
     * @return Byte 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getByte(): Byte = element.requireGsonNumber().asByte

    /**
     * 读取当前节点的 Short 值。
     *
     * @return Short 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getShort(): Short = element.requireGsonNumber().asShort

    /**
     * 读取当前节点的 Int 值。
     *
     * @return Int 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getInt(): Int = element.requireGsonNumber().asInt

    /**
     * 读取当前节点的 Long 值。
     *
     * @return Long 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getLong(): Long = element.requireGsonNumber().asLong

    /**
     * 读取当前节点的 Float 值。
     *
     * @return Float 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getFloat(): Float = element.requireGsonNumber().asFloat

    /**
     * 读取当前节点的 Double 值。
     *
     * @return Double 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getDouble(): Double = element.requireGsonNumber().asDouble

    /**
     * 读取当前节点的 BigInteger 值。
     *
     * @return BigInteger 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getNumberString(): String = getBigDecimal().toPlainString()

    override fun getBigInteger(): BigInteger = element.requireGsonNumber().asBigDecimal.toBigInteger()

    /**
     * 读取当前节点的 BigDecimal 值。
     *
     * @return BigDecimal 值
     * @throws JsonParserException 当前节点不是数字时抛出
     */
    override fun getBigDecimal(): BigDecimal = element.requireGsonNumber().asBigDecimal
}

/**
 * 要求当前元素为 Gson 字符串。
 */
internal fun JsonElement.requireGsonString(): String {
    if (!isJsonPrimitive || !asJsonPrimitive.isString) {
        throw JsonParserException("current element is not a string")
    }
    return asString
}

/**
 * 要求当前元素为 Gson 布尔值。
 */
internal fun JsonElement.requireGsonBoolean(): Boolean {
    if (!isJsonPrimitive || !asJsonPrimitive.isBoolean) {
        throw JsonParserException("current element is not a boolean")
    }
    return asBoolean
}

/**
 * 要求当前元素为 Gson 数字。
 */
internal fun JsonElement.requireGsonNumber(): JsonPrimitive {
    if (!isJsonPrimitive || !asJsonPrimitive.isNumber) {
        throw JsonParserException("current element is not a number")
    }
    return asJsonPrimitive
}
