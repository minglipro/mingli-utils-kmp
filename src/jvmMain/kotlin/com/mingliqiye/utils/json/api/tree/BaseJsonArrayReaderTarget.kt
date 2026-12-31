package com.mingliqiye.utils.json.api.tree

import java.math.BigDecimal
import java.math.BigInteger

actual interface BaseJsonArrayReaderTarget {
    actual fun getIndexNumberString(key: Int): String

    /** 读取指定索引的 BigInteger 数值元素（小数截断）。 */
    fun getIndexBigInteger(key: Int): BigInteger = BigDecimal(getIndexNumberString(key)).toBigInteger()

    /** 读取指定索引的 BigDecimal 数值元素。 */
    fun getIndexBigDecimal(key: Int): BigDecimal = BigDecimal(getIndexNumberString(key))
}
