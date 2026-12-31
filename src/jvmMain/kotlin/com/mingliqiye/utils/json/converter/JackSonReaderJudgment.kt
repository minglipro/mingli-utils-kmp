package com.mingliqiye.utils.json.converter

import com.fasterxml.jackson.databind.JsonNode
import com.mingliqiye.utils.json.api.tree.BaseJsonJudgment

/**
 * 基于 Jackson2 JsonNode 的类型判断实现，各判定属性直接委托给节点自身
 *
 * @param treeNode 待判断的 Jackson2 JsonNode 节点
 */
open class JackSonReaderJudgment(private val treeNode: JsonNode) : BaseJsonJudgment {
    /**
     * 当前节点是否为 Jackson2 JSON 对象。
     */
    override val isObject: Boolean
        get() = treeNode.isObject

    /**
     * 当前节点是否为 Jackson2 JSON 数组。
     */
    override val isArray: Boolean
        get() = treeNode.isArray

    /**
     * 当前节点是否为文本节点。
     */
    override val isString: Boolean
        get() = treeNode.isTextual

    /**
     * 当前节点是否为数字。
     */
    override val isNumber: Boolean
        get() = treeNode.isNumber

    /**
     * 当前节点是否为布尔值。
     */
    override val isBoolean: Boolean
        get() = treeNode.isBoolean

    /**
     * 当前节点是否为 null。
     */
    override val isNull: Boolean
        get() = treeNode.isNull
}
