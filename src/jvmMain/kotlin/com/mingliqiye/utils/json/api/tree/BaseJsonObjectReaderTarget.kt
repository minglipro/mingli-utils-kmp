package com.mingliqiye.utils.json.api.tree

import java.math.BigDecimal
import java.math.BigInteger

actual interface BaseJsonObjectReaderTarget {
    actual fun getFieldNumberString(key: String): String

    /** 读取指定字段的 BigInteger 数值（小数截断）。 */
    fun getFieldBigInteger(key: String): BigInteger = BigDecimal(getFieldNumberString(key)).toBigInteger()

    /** 读取指定字段的 BigDecimal 数值。 */
    fun getFieldBigDecimal(key: String): BigDecimal = BigDecimal(getFieldNumberString(key))
}
