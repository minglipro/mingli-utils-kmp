package com.mingliqiye.utils.json.api.tree

import java.math.BigDecimal
import java.math.BigInteger

/**
 * JVM 平台扩展：将数字原文读取接口转换为 BigInteger / BigDecimal。
 *
 * commonMain 的数字接口使用 [BaseJsonReader.getNumberString] 保真返回 JSON 原始
 * 数字字面量；JVM 平台通过本文件扩展恢复 Java 生态习惯的 BigInteger / BigDecimal
 * 读取方式。
 */

/** 读取当前节点的 BigInteger 数值 */
fun BaseJsonReader.getBigInteger(): BigInteger = BigInteger(getNumberString())

/** 读取当前节点的 BigDecimal 数值 */
fun BaseJsonReader.getBigDecimal(): BigDecimal = BigDecimal(getNumberString())

/** 读取指定索引的 BigInteger 数值元素 */
fun BaseJsonArrayReader.getIndexBigInteger(key: Int): BigInteger = BigInteger(getIndexNumberString(key))

/** 读取指定索引的 BigDecimal 数值元素 */
fun BaseJsonArrayReader.getIndexBigDecimal(key: Int): BigDecimal = BigDecimal(getIndexNumberString(key))

/** 读取指定字段的 BigInteger 数值 */
fun BaseJsonObjectReader.getFieldBigInteger(key: String): BigInteger = BigInteger(getFieldNumberString(key))

/** 读取指定字段的 BigDecimal 数值 */
fun BaseJsonObjectReader.getFieldBigDecimal(key: String): BigDecimal = BigDecimal(getFieldNumberString(key))
