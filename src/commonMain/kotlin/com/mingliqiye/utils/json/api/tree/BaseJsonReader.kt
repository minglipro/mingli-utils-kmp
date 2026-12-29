package com.mingliqiye.utils.json.api.tree

/**
 * JSON 读取器基础接口，继承类型判断能力，定义将当前节点读取为各种类型值的方法
 */
interface BaseJsonReader : BaseJsonJudgment {
    /**
     * 将当前节点作为对象读取器返回
     *
     * @return JSON 对象读取器
     */
    fun getObject(): BaseJsonObjectReader

    /**
     * 将当前节点作为数组读取器返回
     *
     * @return JSON 数组读取器
     */
    fun getArray(): BaseJsonArrayReader

    /**
     * 读取当前节点的字符串值
     *
     * @return 字符串值
     */
    fun getString(): String

    /**
     * 读取当前节点的布尔值
     *
     * @return 布尔值
     */
    fun getBoolean(): Boolean

    /**
     * 读取当前节点的 Byte 数值
     *
     * @return Byte 数值
     */
    fun getByte(): Byte

    /**
     * 读取当前节点的 Short 数值
     *
     * @return Short 数值
     */
    fun getShort(): Short

    /**
     * 读取当前节点的 Int 数值
     *
     * @return Int 数值
     */
    fun getInt(): Int

    /**
     * 读取当前节点的 Long 数值
     *
     * @return Long 数值
     */
    fun getLong(): Long

    /**
     * 读取当前节点的 Float 数值
     *
     * @return Float 数值
     */
    fun getFloat(): Float

    /**
     * 读取当前节点的 Double 数值
     *
     * @return Double 数值
     */
    fun getDouble(): Double

    /**
     * 读取当前节点的数字原文
     *
     * 返回 JSON 文本中的原始数字字面量（如 "3.141592653589793"），不丢失精度；
     * JVM 平台可通过 jvmMain 的扩展函数转换为 BigInteger / BigDecimal。
     *
     * @return 数字原文
     */
    fun getNumberString(): String
}
