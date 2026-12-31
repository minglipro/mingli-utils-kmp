package com.mingliqiye.utils.json.api.tree

import com.mingliqiye.utils.exception.JsonFormatException

/**
 * JSON 写入器基础接口，继承类型判断能力，定义将当前节点写为各种类型值的方法
 */
interface BaseJsonWriter : BaseJsonJudgment {

    /** 写入器不支持对象判断，调用时抛出 [JsonFormatException] */
    override val isObject: Boolean
        get() = throw JsonFormatException("isObject is not supported on writer")

    /** 写入器不支持数组判断，调用时抛出 [JsonFormatException] */
    override val isArray: Boolean
        get() = throw JsonFormatException("isArray is not supported on writer")

    /** 写入器不支持字符串判断，调用时抛出 [JsonFormatException] */
    override val isString: Boolean
        get() = throw JsonFormatException("isString is not supported on writer")

    /** 写入器不支持数字判断，调用时抛出 [JsonFormatException] */
    override val isNumber: Boolean
        get() = throw JsonFormatException("isNumber is not supported on writer")

    /** 写入器不支持布尔判断，调用时抛出 [JsonFormatException] */
    override val isBoolean: Boolean
        get() = throw JsonFormatException("isBoolean is not supported on writer")

    /** 写入器不支持 null 判断，调用时抛出 [JsonFormatException] */
    override val isNull: Boolean
        get() = throw JsonFormatException("isNull is not supported on writer")

    /**
     * 写入一个 JSON 对象，通过回调填充对象字段
     *
     * @param objCall 对象写入回调，接收对象写入器并返回它
     */
    fun setObject(objCall: (BaseJsonObjectWriter) -> BaseJsonObjectWriter)

    /**
     * 写入一个 JSON 数组，通过回调填充数组元素
     *
     * @param arrayCall 数组写入回调，接收数组写入器并返回它
     */
    fun setArray(arrayCall: (BaseJsonArrayWriter) -> BaseJsonArrayWriter)

    /**
     * 写入字符串值
     *
     * @param string 待写入的字符串
     */
    fun setString(string: String)

    /**
     * 写入数值
     *
     * @param number 待写入的数值
     */
    fun setNumber(number: Number)

    /**
     * 写入布尔值
     *
     * @param boolean 待写入的布尔值
     */
    fun setBoolean(boolean: Boolean)

    /**
     * 写入 null 值
     */
    fun setNull()
}
