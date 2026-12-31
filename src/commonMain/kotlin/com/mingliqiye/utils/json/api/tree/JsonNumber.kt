package com.mingliqiye.utils.json.api.tree

expect interface JsonNumberTarget {
    val numberString: String
}

/**
 * JSON 数字类型
 * 表示 JSON 中的数字，继承自 Number 以便转换为各种数值类型
 * @param numberString 数字的字符串表示形式
 */
open class JsonNumber(override val numberString: String) :
    Number(),
    JsonNumberTarget,
    JsonItem {
    /**
     * 标记当前元素为 JSON 数字类型
     *
     * @return 始终返回 true
     */
    override fun isNumber(): Boolean = true

    /**
     * 返回当前元素的类型名称
     *
     * @return 固定为 "number"
     */
    override fun name(): String = "number"

    /**
     * 返回当前数字元素自身
     *
     * @return 当前 JsonNumber 实例
     */
    override fun asNumber(): JsonNumber = this

    /**
     * 将数字文本转换为 Double 值
     *
     * @return Double 数值
     * @throws NumberFormatException 当数字文本无法解析为 Double 时抛出
     */
    override fun toDouble(): Double = numberString.toDouble()

    /**
     * 将数字文本转换为 Float 值
     *
     * @return Float 数值
     * @throws NumberFormatException 当数字文本无法解析为 Float 时抛出
     */
    override fun toFloat(): Float = numberString.toFloat()

    /**
     * 将数字文本转换为 Long 值
     *
     * @return Long 数值
     * @throws NumberFormatException 当数字文本无法解析为 Long 时抛出
     */
    override fun toLong(): Long = numberString.toLong()

    /**
     * 将数字文本转换为 Int 值
     *
     * @return Int 数值
     * @throws NumberFormatException 当数字文本无法解析为 Int 时抛出
     */
    override fun toInt(): Int = numberString.toInt()

    /**
     * 将数字文本转换为 Short 值
     *
     * @return Short 数值
     * @throws NumberFormatException 当数字文本无法解析为 Short 时抛出
     */
    override fun toShort(): Short = numberString.toShort()

    /**
     * 将数字文本转换为 Byte 值
     *
     * @return Byte 数值
     * @throws NumberFormatException 当数字文本无法解析为 Byte 时抛出
     */
    override fun toByte(): Byte = numberString.toByte()

    /**
     * 返回原始数字文本
     *
     * @return 数字的字符串表示
     */
    override fun toString(): String = numberString
}
