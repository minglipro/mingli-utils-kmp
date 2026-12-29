package com.mingliqiye.utils.json.api.tree

/**
 * JSON 字符串类型
 * @param value 字符串值
 */
open class JsonString(val value: String) : JsonItem {
    /**
     * 标记当前元素为 JSON 字符串类型
     *
     * @return 始终返回 true
     */
    override fun isString(): Boolean = true

    /**
     * 返回当前元素的类型名称
     *
     * @return 固定为 "string"
     */
    override fun name(): String = "string"

    /**
     * 返回当前字符串值
     *
     * @return 字符串值
     */
    override fun asString(): String = value

    /**
     * 返回原始字符串值
     *
     * @return 字符串值
     */
    override fun toString(): String = value
}
