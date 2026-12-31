package com.mingliqiye.utils.json.api.tree

/**
 * JSON 数组抽象类
 * 表示有序的 JSON 数组 []
 */
abstract class JsonArray : JsonItem {
    /**
     * 标记当前元素为 JSON 数组类型
     *
     * @return 始终返回 true
     */
    override fun isArray(): Boolean = true

    /**
     * 返回当前元素的类型名称
     *
     * @return 固定为 "array"
     */
    override fun name(): String = "array"

    /**
     * 返回当前数组自身
     *
     * @return 当前 JsonArray 实例
     */
    override fun asArray() = this

    /**
     * 返回形如 `[元素1,元素2]` 的字符串表示；空数组返回 `[]`
     *
     * @return 当前数组的字符串表示
     */
    override fun toString(): String = buildString {
        append("[")
        iteratorArray().forEach {
            append(it.value)
            append(",")
        }
        if (length > 1) drop(length - 1)
        append("]")
    }
}
