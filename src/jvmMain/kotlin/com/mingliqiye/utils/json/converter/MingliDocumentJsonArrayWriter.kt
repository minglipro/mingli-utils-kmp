package com.mingliqiye.utils.json.converter

import com.mingliqiye.document.core.ArrayNode
import com.mingliqiye.document.core.BooleanNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import java.math.BigDecimal

/**
 * 基于 mingli-document 数组节点模型的 JSON 数组写入器。
 *
 * @see MingliDocumentJsonWriter
 */
class MingliDocumentJsonArrayWriter : BaseJsonArrayWriter {
    private val elements = ArrayList<Node>()

    /**
     * 构建不可变数组节点。
     *
     * @return 数组节点
     */
    fun build(): ArrayNode = ArrayNode.from(elements)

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
     * 追加 null 元素
     *
     * @return 当前数组写入器，便于链式调用
     */
    override fun addNull(): BaseJsonArrayWriter {
        elements.add(NullNode.INSTANCE)
        return this
    }

    /**
     * 追加字符串元素
     *
     * @param value 字符串值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addString(value: String): BaseJsonArrayWriter {
        elements.add(StringNode.of(value))
        return this
    }

    /**
     * 追加数值元素
     *
     * NaN 与 Infinity 不受支持。
     *
     * @param value 数值
     * @return 当前数组写入器，便于链式调用
     * @throws IllegalArgumentException 数值为 NaN、Infinity 或无法解析为十进制数时
     */
    override fun addNumber(value: Number): BaseJsonArrayWriter {
        elements.add(toNumberNode(value))
        return this
    }

    /**
     * 追加布尔元素
     *
     * @param value 布尔值
     * @return 当前数组写入器，便于链式调用
     */
    override fun addBoolean(value: Boolean): BaseJsonArrayWriter {
        elements.add(BooleanNode.of(value))
        return this
    }

    /**
     * 追加对象元素，通过回调填充子对象
     *
     * @param value 子对象写入回调
     * @return 当前数组写入器，便于链式调用
     */
    override fun addObject(value: (BaseJsonObjectWriter) -> Unit): BaseJsonArrayWriter {
        val writer = MingliDocumentJsonObjectWriter()
        value(writer)
        elements.add(writer.build())
        return this
    }

    /**
     * 追加数组元素，通过回调填充子数组
     *
     * @param value 子数组写入回调
     * @return 当前数组写入器，便于链式调用
     */
    override fun addArray(value: (BaseJsonArrayWriter) -> Unit): BaseJsonArrayWriter {
        val writer = MingliDocumentJsonArrayWriter()
        value(writer)
        elements.add(writer.build())
        return this
    }
}
