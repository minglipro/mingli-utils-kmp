package com.mingliqiye.utils.json.converter

import com.alibaba.fastjson2.JSONArray
import com.alibaba.fastjson2.JSONObject
import com.mingliqiye.utils.json.api.tree.BaseJsonJudgment

/**
 * 基于 Fastjson2 解析值的类型判断实现。
 *
 * @param value Fastjson2 解析出的值
 */
open class FastJson2ReaderJudgment(private val value: Any?) : BaseJsonJudgment {
    /**
     * 当前节点是否为 Fastjson2 JSON 对象。
     */
    override val isObject: Boolean
        get() = value is JSONObject

    /**
     * 当前节点是否为 Fastjson2 JSON 数组。
     */
    override val isArray: Boolean
        get() = value is JSONArray

    /**
     * 当前节点是否为字符串。
     */
    override val isString: Boolean
        get() = value is String

    /**
     * 当前节点是否为数字。
     */
    override val isNumber: Boolean
        get() = value is Number

    /**
     * 当前节点是否为布尔值。
     */
    override val isBoolean: Boolean
        get() = value is Boolean

    /**
     * 当前节点是否为 null。
     */
    override val isNull: Boolean
        get() = value == null
}
