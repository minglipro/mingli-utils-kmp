package com.mingliqiye.utils.json.api.tree

/**
 * JSON 布尔类型
 * @param value 布尔值
 */
open class JsonBoolean(val value: Boolean) : JsonItem {
    /**
     * 标记当前元素为 JSON 布尔类型
     *
     * @return 始终返回 true
     */
    override fun isBoolean(): Boolean = true

    /**
     * 返回当前元素的类型名称
     *
     * @return 固定为 "boolean"
     */
    override fun name(): String = "boolean"

    /**
     * 返回当前布尔值
     *
     * @return 布尔值
     */
    override fun asBoolean(): Boolean = value

    /**
     * 返回布尔值的字符串形式
     *
     * @return "true" 或 "false"
     */
    override fun toString(): String = value.toString()
}
