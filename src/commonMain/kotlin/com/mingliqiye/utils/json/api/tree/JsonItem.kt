package com.mingliqiye.utils.json.api.tree

/**
 * JSON 元素接口，定义所有 JSON 数据类型的通用操作
 */
interface JsonItem {
    /**
     * 作为 JSON 对象返回
     * @throws IllegalStateException 如果不是对象类型
     */
    fun asObject(): JsonObject = throw IllegalStateException("Current JSON element is ${name()} not a Object")

    /**
     * 作为 JSON 数组返回
     * @throws IllegalStateException 如果不是数组类型
     */
    fun asArray(): JsonArray = throw IllegalStateException("Current JSON element is ${name()} not a Array")

    /**
     * 作为字符串返回
     * @throws IllegalStateException 如果不是字符串类型
     */
    fun asString(): String = throw IllegalStateException("Current JSON element is ${name()} not a String")

    /**
     * 作为布尔值返回
     * @throws IllegalStateException 如果不是布尔类型
     */
    fun asBoolean(): Boolean = throw IllegalStateException("Current JSON element is ${name()} not a Boolean")

    /**
     * 作为数字返回
     * @throws IllegalStateException 如果不是数字类型
     */
    fun asNumber(): JsonNumber = throw IllegalStateException("Current JSON element is ${name()} not a Number")

    /**
     * 转换为 List 集合
     * @throws IllegalStateException 如果不是数组类型
     */
    fun toList(): List<JsonItem> {
        val it = asArray().iteratorArray()
        val list = mutableListOf<JsonItem>()
        it.forEach { item -> list.add(item.value) }
        return list
    }

    /**
     * 转换为 Map 集合
     * @throws IllegalStateException 如果不是对象类型
     */
    fun toMap(): Map<String, JsonItem> {
        val it = asObject().iteratorObject()
        val map = LinkedHashMap<String, JsonItem>()
        it.forEach { item -> map[item.key] = item.value }
        return map
    }

    /** 是否为 null */
    fun isNull(): Boolean = false

    /** 是否为布尔值 */
    fun isBoolean(): Boolean = false

    /** 是否为数字 */
    fun isNumber(): Boolean = false

    /** 是否为字符串 */
    fun isString(): Boolean = false

    /** 是否为对象 */
    fun isObject(): Boolean = false

    /** 是否为数组 */
    fun isArray(): Boolean = false

    /** 返回当前元素的类型名称 */
    fun name(): String = "Any"

    /** 根据索引获取元素（数组专用） */
    fun get(index: Int): JsonItem = getIndex(index)

    /** 根据字段名获取元素（对象专用） */
    fun get(fieldName: String): JsonItem = getField(fieldName)

    /**
     * 根据索引获取元素
     * @throws IllegalStateException 如果不是数组类型
     */
    fun getIndex(index: Int): JsonItem = throw IllegalStateException("Current JSON element is ${name()} not a Array")

    /**
     * 根据字段名获取元素
     * @throws IllegalStateException 如果不是对象类型
     */
    fun getField(name: String): JsonItem = throw IllegalStateException("Current JSON element is ${name()} not a Object")

    /**
     * 遍历数组元素
     * @param consumer 接收索引和元素的消费者函数
     */
    fun forEachArray(consumer: (Int, JsonItem) -> Unit) {
        iteratorArray().forEach {
            consumer(it.index, it.value)
        }
    }

    /**
     * 遍历对象字段
     * @param consumer 接收字段名和值的消费者函数
     */
    fun forEachObject(consumer: (String, JsonItem) -> Unit) {
        iteratorObject().forEach {
            consumer(it.key, it.value)
        }
    }

    /**
     * 获取数组迭代器
     * @throws IllegalStateException 如果不是数组类型
     */
    fun iteratorArray(): Iterator<IndexedValue<JsonItem>> =
        throw IllegalStateException("Current JSON element is ${name()} not a Array")

    /**
     * 获取对象迭代器
     * @throws IllegalStateException 如果不是对象类型
     */
    fun iteratorObject(): Iterator<Map.Entry<String, JsonItem>> =
        throw IllegalStateException("Current JSON element is ${name()} not a Object")
}
