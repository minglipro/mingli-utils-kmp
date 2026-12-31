package com.mingliqiye.utils.json.converters.base

import java.math.BigDecimal
import java.math.BigInteger

/**
 * Jackson 2 的 JsonGenerator：按 [Number] 的具体类型分派到对应重载。
 */
fun com.fasterxml.jackson.core.JsonGenerator.writeNumber(number: Number) {
    when (number) {
        is BigDecimal -> writeNumber(number)
        is BigInteger -> writeNumber(number)
        is Int, is Short, is Byte -> writeNumber(number.toInt())
        is Long -> writeNumber(number.toLong())
        is Float -> writeNumber(number.toFloat())
        is Double -> writeNumber(number.toDouble())
        else -> writeNumber(number.toString())
    }
}

/**
 * Jackson 3 的 JsonGenerator：按 [Number] 的具体类型分派到对应重载。
 */
fun tools.jackson.core.JsonGenerator.writeNumber(number: Number) {
    when (number) {
        is BigDecimal -> writeNumber(number)
        is BigInteger -> writeNumber(number)
        is Int, is Short, is Byte -> writeNumber(number.toInt())
        is Long -> writeNumber(number.toLong())
        is Float -> writeNumber(number.toFloat())
        is Double -> writeNumber(number.toDouble())
        else -> writeNumber(number.toString())
    }
}
