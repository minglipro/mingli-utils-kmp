package com.mingliqiye.utils.json.api.tree

expect interface BaseJsonReaderTarget {
    /**
     * 读取当前节点的数字原文
     *
     * 返回 JSON 文本中的原始数字字面量（如 "3.141592653589793"），不丢失精度；
     * JVM 平台可通过 jvmMain 的扩展函数转换为 BigInteger / BigDecimal。
     *
     * @return 数字原文
     */
    fun getNumberString(): String
}
