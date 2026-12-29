package com.mingliqiye.utils.json.api.tree

import com.mingliqiye.utils.exception.JsonParserException

/**
 * JSON 数组读取器接口，按索引读取数组中的各类型值。
 *
 * 直接读取当前节点的 getXxx 方法默认抛出 [JsonParserException]，应使用 getIndexXxx 系列方法。
 */
interface BaseJsonArrayReader : BaseJsonReader {
    /** 数组读取器始终表示 JSON 数组 */
    override val isArray: Boolean
        get() = true

    /** 数组读取器不支持直接读取为对象，调用时抛出 [JsonParserException] */
    override fun getObject(): BaseJsonObjectReader =
        throw JsonParserException("not supported getObject on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为数组，调用时抛出 [JsonParserException] */
    override fun getArray(): BaseJsonArrayReader =
        throw JsonParserException("not supported getArray on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为字符串，调用时抛出 [JsonParserException] */
    override fun getString(): String = throw JsonParserException("not supported getString on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为布尔值，调用时抛出 [JsonParserException] */
    override fun getBoolean(): Boolean = throw JsonParserException("not supported getBoolean on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为 Byte，调用时抛出 [JsonParserException] */
    override fun getByte(): Byte = throw JsonParserException("not supported getByte on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为 Short，调用时抛出 [JsonParserException] */
    override fun getShort(): Short = throw JsonParserException("not supported getShort on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为 Int，调用时抛出 [JsonParserException] */
    override fun getInt(): Int = throw JsonParserException("not supported getInt on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为 Long，调用时抛出 [JsonParserException] */
    override fun getLong(): Long = throw JsonParserException("not supported getLong on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为 Float，调用时抛出 [JsonParserException] */
    override fun getFloat(): Float = throw JsonParserException("not supported getFloat on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取为 Double，调用时抛出 [JsonParserException] */
    override fun getDouble(): Double = throw JsonParserException("not supported getDouble on BaseJsonArrayReader")

    /** 数组读取器不支持直接读取数字原文，调用时抛出 [JsonParserException] */
    override fun getNumberString(): String =
        throw JsonParserException("not supported getNumberString on BaseJsonArrayReader")

    /**
     * 读取指定索引的对象元素
     *
     * @param key 数组索引
     * @return 元素对应的 JSON 对象读取器
     */
    fun getIndexObject(key: Int): BaseJsonObjectReader

    /**
     * 读取指定索引的数组元素
     *
     * @param key 数组索引
     * @return 元素对应的 JSON 数组读取器
     */
    fun getIndexArray(key: Int): BaseJsonArrayReader

    /**
     * 读取指定索引的字符串元素
     *
     * @param key 数组索引
     * @return 元素的字符串值
     */
    fun getIndexString(key: Int): String

    /**
     * 读取指定索引的布尔元素
     *
     * @param key 数组索引
     * @return 元素的布尔值
     */
    fun getIndexBoolean(key: Int): Boolean

    /**
     * 读取指定索引的 Byte 数值元素
     *
     * @param key 数组索引
     * @return 元素的 Byte 数值
     */
    fun getIndexByte(key: Int): Byte

    /**
     * 读取指定索引的 Short 数值元素
     *
     * @param key 数组索引
     * @return 元素的 Short 数值
     */
    fun getIndexShort(key: Int): Short

    /**
     * 读取指定索引的 Int 数值元素
     *
     * @param key 数组索引
     * @return 元素的 Int 数值
     */
    fun getIndexInt(key: Int): Int

    /**
     * 读取指定索引的 Long 数值元素
     *
     * @param key 数组索引
     * @return 元素的 Long 数值
     */
    fun getIndexLong(key: Int): Long

    /**
     * 读取指定索引的 Float 数值元素
     *
     * @param key 数组索引
     * @return 元素的 Float 数值
     */
    fun getIndexFloat(key: Int): Float

    /**
     * 读取指定索引的 Double 数值元素
     *
     * @param key 数组索引
     * @return 元素的 Double 数值
     */
    fun getIndexDouble(key: Int): Double

    /**
     * 读取指定索引的数字原文元素
     *
     * 返回 JSON 文本中的原始数字字面量，不丢失精度。
     *
     * @param key 数组索引
     * @return 元素的数字原文
     */
    fun getIndexNumberString(key: Int): String
}
