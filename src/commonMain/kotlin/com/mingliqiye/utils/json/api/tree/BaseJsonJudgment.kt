package com.mingliqiye.utils.json.api.tree

/**
 * JSON 值类型判断接口，各库实现的读取器通过它暴露当前值的类型。
 */
interface BaseJsonJudgment {

    /** 是否为 JSON 对象。 */
    val isObject: Boolean

    /** 是否为 JSON 数组。 */
    val isArray: Boolean

    /** 是否为字符串。 */
    val isString: Boolean

    /** 是否为数字。 */
    val isNumber: Boolean

    /** 是否为布尔值。 */
    val isBoolean: Boolean

    /** 是否为 JSON null。 */
    val isNull: Boolean

    /** 是否不为 JSON null。 */
    val isNotNull: Boolean
        get() = !isNull
}
