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
 * 基于 Gson [JsonArray] 的 JSON 数组读取器实现，按索引读取各类型值。
 *
 * @param element 待读取的 Gson 数组节点
 */
class GsonJsonArrayReader(private val element: JsonArray) :
    GsonReaderJudgment(element),
    BaseJsonArrayReader {
    override val isArray: Boolean
        get() = true

    /**
     * 读取指定索引；越界时抛出异常。
     *
     * @param index 数组下标
     * @return 元素节点
     * @throws JsonParserException 下标越界时抛出
     */
    private fun at(index: Int): JsonElement {
        if (index !in 0 until element.size()) {
            throw JsonParserException("array index out of bounds: $index")
        }
        return element.get(index)
    }

    /**
     * 读取指定索引并要求它是对象。
     */
    private fun objectAt(index: Int): JsonObject {
        val value = at(index)
        if (!value.isJsonObject) {
            throw JsonParserException("array element $index is not a JSON object")
        }
        return value.asJsonObject
    }

    /**
     * 读取指定索引并要求它是数组。
     */
    private fun arrayAt(index: Int): JsonArray {
        val value = at(index)
        if (!value.isJsonArray) {
            throw JsonParserException("array element $index is not a JSON array")
        }
        return value.asJsonArray
    }

    /**
     * 读取指定索引的对象元素。
     *
     * @param key 数组索引
     * @return 对象读取器
     * @throws JsonParserException 下标越界或元素不是对象时抛出
     */
    override fun getIndexObject(key: Int): BaseJsonObjectReader = GsonJsonObjectReader(objectAt(key))

    /**
     * 读取指定索引的数组元素。
     *
     * @param key 数组索引
     * @return 数组读取器
     * @throws JsonParserException 下标越界或元素不是数组时抛出
     */
    override fun getIndexArray(key: Int): BaseJsonArrayReader = GsonJsonArrayReader(arrayAt(key))

    /**
     * 读取指定索引的字符串元素。
     *
     * @param key 数组索引
     * @return 元素的字符串值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexString(key: Int): String = at(key).requireGsonString()

    /**
     * 读取指定索引的布尔元素。
     *
     * @param key 数组索引
     * @return 元素的布尔值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexBoolean(key: Int): Boolean = at(key).requireGsonBoolean()

    /**
     * 读取指定索引的 Byte 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Byte 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexByte(key: Int): Byte = at(key).requireGsonNumber().asByte

    /**
     * 读取指定索引的 Short 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Short 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexShort(key: Int): Short = at(key).requireGsonNumber().asShort

    /**
     * 读取指定索引的 Int 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Int 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexInt(key: Int): Int = at(key).requireGsonNumber().asInt

    /**
     * 读取指定索引的 Long 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Long 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexLong(key: Int): Long = at(key).requireGsonNumber().asLong

    /**
     * 读取指定索引的 Float 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Float 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexFloat(key: Int): Float = at(key).requireGsonNumber().asFloat

    /**
     * 读取指定索引的 Double 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 Double 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexDouble(key: Int): Double = at(key).requireGsonNumber().asDouble

    /**
     * 读取指定索引的 BigInteger 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 BigInteger 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexNumberString(key: Int): String = getIndexBigDecimal(key).toPlainString()

    override fun getIndexBigInteger(key: Int): BigInteger = at(key).requireGsonNumber().asBigDecimal.toBigInteger()

    /**
     * 读取指定索引的 BigDecimal 数值元素。
     *
     * @param key 数组索引
     * @return 元素的 BigDecimal 数值
     * @throws JsonParserException 下标越界时抛出
     */
    override fun getIndexBigDecimal(key: Int): BigDecimal = at(key).requireGsonNumber().asBigDecimal
}
