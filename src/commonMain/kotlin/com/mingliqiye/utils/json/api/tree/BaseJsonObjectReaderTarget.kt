package com.mingliqiye.utils.json.api.tree

expect interface BaseJsonObjectReaderTarget {
    /**
     * 读取指定字段的数字原文
     *
     * 返回 JSON 文本中的原始数字字面量，不丢失精度。
     *
     * @param key 字段名
     * @return 字段的数字原文
     */
    fun getFieldNumberString(key: String): String
}
