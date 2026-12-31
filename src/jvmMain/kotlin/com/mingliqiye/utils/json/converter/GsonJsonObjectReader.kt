package com.mingliqiye.utils.json.converter

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayReader
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectReader
import java.math.BigDecimal
import java.math.BigInteger

/**
 * 基于 Gson [JsonObject] 的 JSON 对象读取器实现，按字段名读取各类型值。
 *
 * @param element 待读取的 Gson 对象节点
 */
class GsonJsonObjectReader(private val element: JsonObject) :
    GsonReaderJudgment(element),
    BaseJsonObjectReader {
    /**
     * 读取指定字段；字段不存在时抛出异常。
     *
     * @param key 字段名
     * @return 字段节点
     * @throws JsonParserException 字段不存在时抛出
     */
    private fun field(key: String): JsonElement = element.get(key) ?: throw JsonParserException("field not found: $key")

    /**
     * 读取指定字段并要求它是对象。
     */
    private fun objectField(key: String): JsonObject {
        val value = field(key)
        if (!value.isJsonObject) {
            throw JsonParserException("field $key is not a JSON object")
        }
        return value.asJsonObject
    }

    /**
     * 读取指定字段并要求它是数组。
     */
    private fun arrayField(key: String): JsonArray {
        val value = field(key)
        if (!value.isJsonArray) {
            throw JsonParserException("field $key is not a JSON array")
        }
        return value.asJsonArray
    }

    /**
     * 读取指定字段的对象值。
     *
     * @param key 字段名
     * @return 对象读取器
     * @throws JsonParserException 字段不存在或字段值不是对象时抛出
     */
    override fun getFieldObject(key: String): BaseJsonObjectReader = GsonJsonObjectReader(objectField(key))

    /**
     * 读取指定字段的数组值。
     *
     * @param key 字段名
     * @return 数组读取器
     * @throws JsonParserException 字段不存在或字段值不是数组时抛出
     */
    override fun getFieldArray(key: String): BaseJsonArrayReader = GsonJsonArrayReader(arrayField(key))

    /**
     * 读取指定字段的字符串值。
     *
     * @param key 字段名
     * @return 字段的字符串值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldString(key: String): String = field(key).requireGsonString()

    /**
     * 读取指定字段的布尔值。
     *
     * @param key 字段名
     * @return 字段的布尔值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldBoolean(key: String): Boolean = field(key).requireGsonBoolean()

    /**
     * 读取指定字段的 Byte 数值。
     *
     * @param key 字段名
     * @return 字段的 Byte 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldByte(key: String): Byte = field(key).requireGsonNumber().asByte

    /**
     * 读取指定字段的 Short 数值。
     *
     * @param key 字段名
     * @return 字段的 Short 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldShort(key: String): Short = field(key).requireGsonNumber().asShort

    /**
     * 读取指定字段的 Int 数值。
     *
     * @param key 字段名
     * @return 字段的 Int 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldInt(key: String): Int = field(key).requireGsonNumber().asInt

    /**
     * 读取指定字段的 Long 数值。
     *
     * @param key 字段名
     * @return 字段的 Long 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldLong(key: String): Long = field(key).requireGsonNumber().asLong

    /**
     * 读取指定字段的 Float 数值。
     *
     * @param key 字段名
     * @return 字段的 Float 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldFloat(key: String): Float = field(key).requireGsonNumber().asFloat

    /**
     * 读取指定字段的 Double 数值。
     *
     * @param key 字段名
     * @return 字段的 Double 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldDouble(key: String): Double = field(key).requireGsonNumber().asDouble

    /**
     * 读取指定字段的 BigInteger 数值。
     *
     * @param key 字段名
     * @return 字段的 BigInteger 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldNumberString(key: String): String = getFieldBigDecimal(key).toPlainString()

    override fun getFieldBigInteger(key: String): BigInteger =
        field(key).requireGsonNumber().asBigDecimal.toBigInteger()

    /**
     * 读取指定字段的 BigDecimal 数值。
     *
     * @param key 字段名
     * @return 字段的 BigDecimal 数值
     * @throws JsonParserException 字段不存在时抛出
     */
    override fun getFieldBigDecimal(key: String): BigDecimal = field(key).requireGsonNumber().asBigDecimal

    /**
     * 当前读取器固定表示 JSON 对象。
     */
    override val isObject: Boolean
        get() = true
}
