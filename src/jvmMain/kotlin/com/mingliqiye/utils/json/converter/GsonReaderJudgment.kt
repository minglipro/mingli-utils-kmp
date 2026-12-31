package com.mingliqiye.utils.json.converter

import com.google.gson.JsonElement
import com.mingliqiye.utils.json.api.tree.BaseJsonJudgment

/**
 * 基于 Gson [JsonElement] 的类型判断实现，各判定属性直接委托给节点自身。
 *
 * @param element 待判断的 Gson 节点
 */
open class GsonReaderJudgment(private val element: JsonElement) : BaseJsonJudgment {
    /**
     * 当前节点是否为 JSON 对象。
     */
    override val isObject: Boolean
        get() = element.isJsonObject

    /**
     * 当前节点是否为 JSON 数组。
     */
    override val isArray: Boolean
        get() = element.isJsonArray

    /**
     * 当前节点是否为 JSON 字符串。
     */
    override val isString: Boolean
        get() = element.isJsonPrimitive && element.asJsonPrimitive.isString

    /**
     * 当前节点是否为 JSON 数字。
     */
    override val isNumber: Boolean
        get() = element.isJsonPrimitive && element.asJsonPrimitive.isNumber

    /**
     * 当前节点是否为 JSON 布尔值。
     */
    override val isBoolean: Boolean
        get() = element.isJsonPrimitive && element.asJsonPrimitive.isBoolean

    /**
     * 当前节点是否为 JSON null。
     */
    override val isNull: Boolean
        get() = element.isJsonNull
}
