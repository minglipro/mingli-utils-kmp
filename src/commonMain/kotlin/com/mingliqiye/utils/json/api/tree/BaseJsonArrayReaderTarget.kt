package com.mingliqiye.utils.json.api.tree

expect interface BaseJsonArrayReaderTarget {
    /**
     * 读取指定索引的数字原文元素
     *
     * 返回 JSON 文本中的原始数字字面量，不丢失精度。
     *
     * @param key 数组索引
     * @return 元素的数字原文
     */
    fun getIndexNumberString(key: Int): String
}
