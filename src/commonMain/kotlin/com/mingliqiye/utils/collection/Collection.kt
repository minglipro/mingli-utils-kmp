/*
 * Copyright 2026 mingliqiye
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ProjectName mingli-utils
 * ModuleName mingli-utils.main
 * CurrentFile Collection.kt
 * LastUpdate 2026-12-18 15:34:01
 * UpdateUser MingLiPro
 */

@file:JvmName("Collections")

package com.mingliqiye.utils.collection

import kotlin.jvm.JvmName

/**
 * 将当前集合转换为数组。
 *
 * @param T 集合元素类型
 * @return 转换后的数组
 */
inline fun <reified T> Collection<T>.toArray(): Array<T> = arrayOf(*this.toTypedArray())

/**
 * 将数组转换为 Set。
 *
 * @param T 数组元素类型
 * @param array 输入数组
 * @return 转换后的 Set
 */
fun <T> toSet(array: Array<T>): Set<T> = array.toSet()

/**
 * 获取集合中的第一个元素，如果集合为空则返回 null。
 *
 * @param T 集合元素类型
 * @return 第一个元素或 null
 */
inline fun <reified T> Collection<T>.getFirst(): T? {
    if (this.isEmpty()) {
        return null
    }
    if (this is MutableList<T>) {
        return this.first()
    }
    return this.iterator().next()
}

/**
 * 获取数组中的第一个元素，如果数组为空则返回 null。
 *
 * @param T 数组元素类型
 * @return 第一个元素或 null
 */
inline fun <reified T> Array<T>.getFirst(): T? {
    if (this.isEmpty()) {
        return null
    }
    return this.first()
}

/**
 * 获取集合中的最后一个元素，如果集合为空则返回 null。
 *
 * @param T 集合元素类型
 * @return 最后一个元素或 null
 */
inline fun <reified T> Collection<T>.getLast(): T? {
    if (this.isEmpty()) {
        return null
    }
    if (this is MutableList<T>) {
        return this.last()
    }
    var lastElement: T? = null
    for (element in this) {
        lastElement = element
    }
    return lastElement
}

/**
 * 获取数组中的最后一个元素，如果数组为空则返回 null。
 *
 * @param T 数组元素类型
 * @return 最后一个元素或 null
 */
inline fun <reified T> Array<T>.getLast(): T? {
    if (this.isEmpty()) {
        return null
    }
    return this.last()
}

/**
 * 根据索引获取集合中的元素，若索引越界（包括负数索引）则返回默认值。
 *
 * @param T 集合元素类型
 * @param index 索引位置
 * @param defaultValue 默认返回值
 * @return 指定索引处的元素或默认值
 */
inline fun <reified T> Collection<T>.getOrDefault(index: Int, defaultValue: T): T {
    if (index < 0 || index >= this.size) {
        return defaultValue
    }
    if (this is List<T>) {
        return this[index]
    }
    var i = 0
    for (element in this) {
        if (i == index) {
            return element
        }
        i++
    }
    return defaultValue
}

/**
 * 创建一个新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @return 新创建的 ArrayList
 */
fun <T> newArrayList(): ArrayList<T> = ArrayList()

/**
 * 创建一个指定初始容量的新 ArrayList 实例。
 *
 * @param T 元素类型
 * @param size 初始容量大小
 * @return 新创建的 ArrayList
 * @throws IllegalArgumentException 当 [size] 小于 0 时抛出
 */
fun <T> newArrayList(size: Int): ArrayList<T> {
    require(size >= 0) { "初始容量不能小于 0: $size" }
    return ArrayList(size)
}

/**
 * 使用可变参数创建一个新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @param elements 可变参数列表
 * @return 新创建的 ArrayList
 */
fun <T> newArrayList(vararg elements: T): ArrayList<T> = newArrayList(elements.asList())

/**
 * 将当前集合转换为新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @return 新创建的 ArrayList
 */
fun <T> Collection<T>.newArrayLists(): ArrayList<T> = newArrayList(this)

/**
 * 将数组转换为新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @param elements 输入数组
 * @return 新创建的 ArrayList
 */
fun <T> newArrayLists(elements: Array<T>): ArrayList<T> = newArrayList(elements.asList())

/**
 * 将集合转换为新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @param elements 输入集合
 * @return 新创建的 ArrayList
 */
fun <T> newArrayList(elements: Collection<T>): ArrayList<T> = ArrayList(elements.toList())

/**
 * 将 Iterable 转换为新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @param elements 输入 Iterable
 * @return 新创建的 ArrayList
 */
fun <T> newArrayList(elements: Iterable<T>): ArrayList<T> = newArrayList(elements.toList())

/**
 * 将 Sequence 转换为新的 ArrayList 实例。
 *
 * @param T 元素类型
 * @param elements 输入 Sequence
 * @return 新创建的 ArrayList
 */
fun <T> newArrayList(elements: Sequence<T>): ArrayList<T> = newArrayList(elements.toList())

/**
 * 创建一个新的 HashSet 实例。
 *
 * @param T 元素类型
 * @return 新创建的 HashSet
 */
fun <T> newHashSet(): HashSet<T> = HashSet()

/**
 * 创建一个指定初始容量的新 HashSet 实例。
 *
 * @param T 元素类型
 * @param size 初始容量大小
 * @return 新创建的 HashSet
 */
fun <T> newHashSet(size: Int): HashSet<T> = HashSet(size)

/**
 * 使用可变参数创建一个新的 HashSet 实例。
 *
 * @param T 元素类型
 * @param elements 可变参数列表
 * @return 新创建的 HashSet
 */
fun <T> newHashSet(vararg elements: T): HashSet<T> {
    val set = newHashSet<T>()
    set.addAll(elements.asList())
    return set
}

/**
 * 将集合转换为新的 HashSet 实例。
 *
 * @param T 元素类型
 * @param elements 输入集合
 * @return 新创建的 HashSet
 */
fun <T> newHashSet(elements: Collection<T>): HashSet<T> {
    val set = newHashSet<T>()
    set.addAll(elements)
    return set
}

/**
 * 将 Iterable 转换为新的 HashSet 实例。
 *
 * @param T 元素类型
 * @param elements 输入 Iterable
 * @return 新创建的 HashSet
 */
fun <T> newHashSet(elements: Iterable<T>): HashSet<T> {
    val set = newHashSet<T>()
    for (element in elements) {
        set.add(element)
    }
    return set
}

/**
 * 将 Sequence 转换为新的 HashSet 实例。
 *
 * @param T 元素类型
 * @param elements 输入 Sequence
 * @return 新创建的 HashSet
 */
fun <T> newHashSet(elements: Sequence<T>): HashSet<T> = newHashSet(elements.toSet())

/**
 * 创建一个新的 LinkedHashSet 实例。
 *
 * @param T 元素类型
 * @return 新创建的 LinkedHashSet
 */
fun <T> newLinkedHashSet(): LinkedHashSet<T> = LinkedHashSet()

/**
 * 创建一个指定初始容量的新 LinkedHashSet 实例。
 *
 * @param T 元素类型
 * @param size 初始容量大小
 * @return 新创建的 LinkedHashSet
 */
fun <T> newLinkedHashSet(size: Int): LinkedHashSet<T> = LinkedHashSet(size)

/**
 * 使用可变参数创建一个新的 LinkedHashSet 实例。
 *
 * @param T 元素类型
 * @param elements 可变参数列表
 * @return 新创建的 LinkedHashSet
 */
fun <T> newLinkedHashSet(vararg elements: T): LinkedHashSet<T> {
    val set = newLinkedHashSet<T>()
    set.addAll(elements.asList())
    return set
}

/**
 * 将集合转换为新的 LinkedHashSet 实例。
 *
 * @param T 元素类型
 * @param elements 输入集合
 * @return 新创建的 LinkedHashSet
 */
fun <T> newLinkedHashSet(elements: Collection<T>): LinkedHashSet<T> {
    val set = newLinkedHashSet<T>()
    set.addAll(elements)
    return set
}

/**
 * 将 Iterable 转换为新的 LinkedHashSet 实例。
 *
 * @param T 元素类型
 * @param elements 输入 Iterable
 * @return 新创建的 LinkedHashSet
 */
fun <T> newLinkedHashSet(elements: Iterable<T>): LinkedHashSet<T> {
    val set = newLinkedHashSet<T>()
    for (element in elements) {
        set.add(element)
    }
    return set
}

/**
 * 将 Sequence 转换为新的 LinkedHashSet 实例。
 *
 * @param T 元素类型
 * @param elements 输入 Sequence
 * @return 新创建的 LinkedHashSet
 */
fun <T> newLinkedHashSet(elements: Sequence<T>): LinkedHashSet<T> = newLinkedHashSet(elements.toSet())

/**
 * 将字节数组转换为 ArrayList。
 *
 * @param elements 输入字节数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: ByteArray): ArrayList<Byte> = ArrayList(elements.toList())

/**
 * 将短整型数组转换为 ArrayList。
 *
 * @param elements 输入短整型数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: ShortArray): ArrayList<Short> = ArrayList(elements.toList())

/**
 * 将整型数组转换为 ArrayList。
 *
 * @param elements 输入整型数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: IntArray): ArrayList<Int> = ArrayList(elements.toList())

/**
 * 将长整型数组转换为 ArrayList。
 *
 * @param elements 输入长整型数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: LongArray): ArrayList<Long> = ArrayList(elements.toList())

/**
 * 将浮点数组转换为 ArrayList。
 *
 * @param elements 输入浮点数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: FloatArray): ArrayList<Float> = ArrayList(elements.toList())

/**
 * 将双精度浮点数组转换为 ArrayList。
 *
 * @param elements 输入双精度浮点数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: DoubleArray): ArrayList<Double> = ArrayList(elements.toList())

/**
 * 将布尔数组转换为 ArrayList。
 *
 * @param elements 输入布尔数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: BooleanArray): ArrayList<Boolean> = ArrayList(elements.toList())

/**
 * 将字符数组转换为 ArrayList。
 *
 * @param elements 输入字符数组
 * @return 转换后的 ArrayList
 */
fun newArrayLists(elements: CharArray): ArrayList<Char> = ArrayList(elements.toList())

/**
 * 创建一个新的 ArrayDeque 实例。
 *
 * @param T 元素类型
 * @return 新创建的 ArrayDeque
 */
fun <T> newArrayDeque(): ArrayDeque<T> = ArrayDeque()

/**
 * 使用可变参数创建一个新的 ArrayDeque 实例。
 *
 * @param T 元素类型
 * @param elements 可变参数列表
 * @return 新创建的 ArrayDeque
 */
fun <T> newArrayDeque(vararg elements: T): ArrayDeque<T> = newArrayDeque(elements.toList())

/**
 * 将集合转换为新的 ArrayDeque 实例。
 *
 * @param T 元素类型
 * @param elements 输入集合
 * @return 新创建的 ArrayDeque
 */
fun <T> newArrayDeque(elements: Collection<T>): ArrayDeque<T> = ArrayDeque(elements)

/**
 * 将 Byte 类型的 List 转换为字节数组。
 *
 * @param list 输入的 Byte 列表
 * @return 转换后的字节数组
 */
fun toArray(list: List<Byte>): ByteArray {
    val arr = ByteArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Short 类型的 List 转换为短整型数组。
 *
 * @param list 输入的 Short 列表
 * @return 转换后的短整型数组
 */
fun toArray(list: List<Short>): ShortArray {
    val arr = ShortArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Int 类型的 List 转换为整型数组。
 *
 * @param list 输入的 Int 列表
 * @return 转换后的整型数组
 */
fun toArray(list: List<Int>): IntArray {
    val arr = IntArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Long 类型的 List 转换为长整型数组。
 *
 * @param list 输入的 Long 列表
 * @return 转换后的长整型数组
 */
fun toArray(list: List<Long>): LongArray {
    val arr = LongArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Float 类型的 List 转换为浮点数组。
 *
 * @param list 输入的 Float 列表
 * @return 转换后的浮点数组
 */
fun toArray(list: List<Float>): FloatArray {
    val arr = FloatArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Double 类型的 List 转换为双精度浮点数组。
 *
 * @param list 输入的 Double 列表
 * @return 转换后的双精度浮点数组
 */
fun toArray(list: List<Double>): DoubleArray {
    val arr = DoubleArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Boolean 类型的 List 转换为布尔数组。
 *
 * @param list 输入的 Boolean 列表
 * @return 转换后的布尔数组
 */
fun toArray(list: List<Boolean>): BooleanArray {
    val arr = BooleanArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}

/**
 * 将 Char 类型的 List 转换为字符数组。
 *
 * @param list 输入的 Char 列表
 * @return 转换后的字符数组
 */
fun toArray(list: List<Char>): CharArray {
    val arr = CharArray(list.size)
    for (i in list.indices) {
        arr[i] = list[i]
    }
    return arr
}
