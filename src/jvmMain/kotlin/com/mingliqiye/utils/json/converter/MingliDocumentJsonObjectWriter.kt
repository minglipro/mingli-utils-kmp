package com.mingliqiye.utils.json.converter

import com.mingliqiye.document.core.BooleanNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.ObjectNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import java.math.BigDecimal
import java.util.LinkedHashMap

/**
 * 基于 mingli-document 对象节点模型的 JSON 对象写入器。
 *
 * @see MingliDocumentJsonWriter
 */
class MingliDocumentJsonObjectWriter : BaseJsonObjectWriter {
    private val fields = LinkedHashMap<String, Node>()

    /**
     * 构建不可变对象节点。
     *
     * @return 对象节点
     */
    fun build(): ObjectNode = ObjectNode.from(fields)

    /**
     * 将数值转换为文档数值节点，拒绝 NaN 与 Infinity。
     *
     * @param number 待转换的数值
     * @return 数值节点
     * @throws IllegalArgumentException 数值为 NaN、Infinity 或无法解析为十进制数时
     */
    private fun toNumberNode(number: Number): NumberNode = when {
        number is Double && !number.isFinite() ->
            throw IllegalArgumentException("JSON 数值不支持 NaN 或 Infinity: $number")

        number is Float && !number.isFinite() ->
            throw IllegalArgumentException("JSON 数值不支持 NaN 或 Infinity: $number")

        else -> try {
            NumberNode.of(BigDecimal(number.toString()))
        } catch (e: NumberFormatException) {
            throw IllegalArgumentException("无法将数值转换为 JSON 数值: $number", e)
        }
    }

    /**
     * 追加值为 null 的字段
     *
     * @param name 字段名
     * @return 当前对象写入器，便于链式调用
     */
    override fun addNull(name: String): BaseJsonObjectWriter {
        fields[name] = NullNode.INSTANCE
        return this
    }

    /**
     * 追加字符串字段
     *
     * @param name 字段名
     * @param value 字符串值
     * @return 当前对象写入器，便于链式调用
     */
    override fun addString(name: String, value: String): BaseJsonObjectWriter {
        fields[name] = StringNode.of(value)
        return this
    }

    /**
     * 追加数值字段
     *
     * NaN 与 Infinity 不受支持。
     *
     * @param name 字段名
     * @param value 数值
     * @return 当前对象写入器，便于链式调用
     * @throws IllegalArgumentException 数值为 NaN、Infinity 或无法解析为十进制数时
     */
    override fun addNumber(name: String, value: Number): BaseJsonObjectWriter {
        fields[name] = toNumberNode(value)
        return this
    }

    /**
     * 追加布尔字段
     *
     * @param name 字段名
     * @param value 布尔值
     * @return 当前对象写入器，便于链式调用
     */
    override fun addBoolean(name: String, value: Boolean): BaseJsonObjectWriter {
        fields[name] = BooleanNode.of(value)
        return this
    }

    /**
     * 追加对象字段，通过回调填充子对象
     *
     * @param name 字段名
     * @param valueCaller 子对象写入回调
     * @return 当前对象写入器，便于链式调用
     */
    override fun addObject(name: String, valueCaller: (BaseJsonObjectWriter) -> Unit): BaseJsonObjectWriter {
        val writer = MingliDocumentJsonObjectWriter()
        valueCaller(writer)
        fields[name] = writer.build()
        return this
    }

    /**
     * 追加数组字段，通过回调填充数组元素
     *
     * @param name 字段名
     * @param valueCaller 数组写入回调
     * @return 当前对象写入器，便于链式调用
     */
    override fun addArray(name: String, valueCaller: (BaseJsonArrayWriter) -> Unit): BaseJsonObjectWriter {
        val writer = MingliDocumentJsonArrayWriter()
        valueCaller(writer)
        fields[name] = writer.build()
        return this
    }
}
