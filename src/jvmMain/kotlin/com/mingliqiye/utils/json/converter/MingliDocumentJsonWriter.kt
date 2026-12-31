package com.mingliqiye.utils.json.converter

import com.mingliqiye.document.core.BooleanNode
import com.mingliqiye.document.core.Node
import com.mingliqiye.document.core.NullNode
import com.mingliqiye.document.core.NumberNode
import com.mingliqiye.document.core.StringNode
import com.mingliqiye.utils.json.api.tree.BaseJsonArrayWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonObjectWriter
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import java.math.BigDecimal

/**
 * 基于 mingli-document `Node` 的 JSON 写入器。
 *
 * 写入结果保存在 [getNode] 中，适用于把 [com.mingliqiye.utils.json.converters.base.BaseJsonConverter]
 * 的序列化结果转换为文档树。
 *
 * @see com.mingliqiye.utils.json.converters.base.MingliDocumentJsonSerializer
 */
class MingliDocumentJsonWriter : BaseJsonWriter {
    private var node: Node? = null

    /**
     * 获取写入完成的文档节点。
     *
     * 未写入任何值时返回 null 节点。
     *
     * @return 文档节点
     */
    fun getNode(): Node = node ?: NullNode.INSTANCE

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
     * 写入 JSON 对象，通过回调填充对象字段
     *
     * @param objCall 对象写入回调
     */
    override fun setObject(objCall: (BaseJsonObjectWriter) -> BaseJsonObjectWriter) {
        val writer = MingliDocumentJsonObjectWriter()
        objCall(writer)
        node = writer.build()
    }

    /**
     * 写入 JSON 数组，通过回调填充数组元素
     *
     * @param arrayCall 数组写入回调
     */
    override fun setArray(arrayCall: (BaseJsonArrayWriter) -> BaseJsonArrayWriter) {
        val writer = MingliDocumentJsonArrayWriter()
        arrayCall(writer)
        node = writer.build()
    }

    /**
     * 写入字符串值
     *
     * @param string 待写入的字符串
     */
    override fun setString(string: String) {
        node = StringNode.of(string)
    }

    /**
     * 写入数值
     *
     * NaN 与 Infinity 不受支持。
     *
     * @param number 待写入的数值
     * @throws IllegalArgumentException 数值为 NaN、Infinity 或无法解析为十进制数时
     */
    override fun setNumber(number: Number) {
        node = toNumberNode(number)
    }

    /**
     * 写入布尔值
     *
     * @param boolean 待写入的布尔值
     */
    override fun setBoolean(boolean: Boolean) {
        node = BooleanNode.of(boolean)
    }

    /**
     * 写入 null 值
     */
    override fun setNull() {
        node = NullNode.INSTANCE
    }
}
