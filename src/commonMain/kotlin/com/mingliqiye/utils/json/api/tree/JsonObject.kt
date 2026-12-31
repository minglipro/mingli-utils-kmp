package com.mingliqiye.utils.json.api.tree

/**
 * JSON 对象抽象类
 * 表示键值对形式的 JSON 对象 {}
 */
abstract class JsonObject : JsonItem {
    /**
     * 标记当前元素为 JSON 对象类型
     *
     * @return 始终返回 true
     */
    override fun isObject(): Boolean = true

    /**
     * 返回当前元素的类型名称
     *
     * @return 固定为 "object"
     */
    override fun name(): String = "object"

    /**
     * 返回当前对象自身
     *
     * @return 当前 JsonObject 实例
     */
    override fun asObject(): JsonObject = this

    /**
     * 返回形如 `{key=value,...}` 的键值对字符串表示；空对象返回 `{}`
     *
     * @return 当前对象的字符串表示
     */
    override fun toString(): String = StringBuilder()
        .apply {
            append("{")
            iteratorObject().forEach {
                append(it.key)
                append("=")
                append(it.value)
                append(",")
            }
            if (length > 0x1) setLength(length - 0x1)
            append("}")
        }.toString()
}
