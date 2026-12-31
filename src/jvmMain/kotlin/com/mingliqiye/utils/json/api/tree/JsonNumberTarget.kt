package com.mingliqiye.utils.json.api.tree

import java.math.BigDecimal
import java.math.BigInteger

actual interface JsonNumberTarget {
    actual val numberString: String

    fun toBigDecimal(): BigDecimal = BigDecimal(numberString)
    fun toBigInteger(): BigInteger = BigInteger(numberString)
}
