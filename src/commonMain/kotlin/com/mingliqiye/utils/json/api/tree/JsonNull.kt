package com.mingliqiye.utils.json.api.tree

/**
 * JSON null 类型
 * 表示 JSON 中的 null 值
 */
open class JsonNull : JsonItem {
    /**
     * 标记当前元素为 JSON null 类型
     *
     * @return 始终返回 true
     */
    override fun isNull(): Boolean = true

    /**
     * 返回当前元素的类型名称
     *
     * @return 固定为 "null"
     */
    override fun name(): String = "null"

    /**
     * 返回字符串 "null"
     *
     * @return 固定的 null 文本
     */
    override fun toString(): String = "null"
}
