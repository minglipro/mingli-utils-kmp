package com.mingliqiye.utils.objects

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

/**
 * 判断当前对象是否不为 null。
 *
 * 通过 Kotlin 契约支持智能类型转换：返回 true 后编译器可将接收者视为非空。
 *
 * @return 不为 null 返回 true，否则返回 false
 */
@OptIn(ExperimentalContracts::class)
fun Any?.isNotNull(): Boolean {
    contract {
        returns(true) implies (this@isNotNull != null)
    }
    return !isNull()
}

/**
 * 判断当前对象是否为 null。
 *
 * 通过 Kotlin 契约支持智能类型转换：返回 false 后编译器可将接收者视为非空。
 *
 * @return 为 null 返回 true，否则返回 false
 */
@OptIn(ExperimentalContracts::class)
fun Any?.isNull(): Boolean {
    contract {
        returns(false) implies (this@isNull != null)
    }
    return this == null
}

/**
 * 判断两个对象是否相等，两者均为 null 时也视为相等。
 *
 * @param a 第一个对象
 * @param b 第二个对象
 * @return 相等（含均为 null）返回 true，否则返回 false
 */
fun areEquals(a: Any?, b: Any?) = (a == null && b == null) || (a == b)

/**
 * 判断两个非空对象是否相等，任一为 null 时返回 false。
 *
 * 通过 Kotlin 契约支持智能类型转换：返回 true 后编译器可将两个参数视为非空。
 *
 * @param a 第一个对象
 * @param b 第二个对象
 * @return 两者均非空且相等返回 true，否则返回 false
 */
@OptIn(ExperimentalContracts::class)
fun areEqualsNoNull(a: Any?, b: Any?): Boolean {
    contract {
        returns(true) implies (a != null && b != null)
    }
    return a != null && b != null && a == b
}

/**
 * 布尔条件链式调用的辅助类。
 *
 * 由 [Boolean.ifs] 创建，用于在条件为 false 时执行 else 分支。
 *
 * @param boolean 取反后的条件值，为 true 时表示 if 分支未执行
 */
class BooleanIfFunction(private val boolean: Boolean) {
    /**
     * 当 if 分支未执行（原条件为 false）时执行给定函数。
     *
     * @param function 条件为 false 时要执行的函数
     * @return 原条件为 true 时返回 true，否则返回 false
     */
    fun elses(function: () -> Unit): Boolean {
        if (boolean) {
            function()
        }
        return !boolean
    }
}

/**
 * 布尔值的链式 if 扩展：条件为 true 时立即执行给定函数。
 *
 * 可继续调用 [BooleanIfFunction.elses] 处理条件为 false 的分支。
 *
 * @param function 条件为 true 时要执行的函数
 * @return 用于衔接 else 分支的 [BooleanIfFunction] 实例
 */
inline fun Boolean.ifs(function: () -> Unit): BooleanIfFunction = if (this) {
    function()
    BooleanIfFunction(false)
} else {
    BooleanIfFunction(true)
}
