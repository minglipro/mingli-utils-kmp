package com.mingliqiye.utils.json.api.tree

import java.math.BigDecimal
import java.math.BigInteger

actual interface BaseJsonReaderTarget {

    actual fun getNumberString(): String

    /** 读取当前节点的 BigInteger 数值 */
    fun getBigInteger(): BigInteger = BigInteger(getNumberString())

    /** 读取当前节点的 BigDecimal 数值 */
    fun getBigDecimal(): BigDecimal = BigDecimal(getNumberString())
}
