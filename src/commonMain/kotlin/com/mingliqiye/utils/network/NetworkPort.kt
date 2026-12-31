package com.mingliqiye.utils.network

/**
 * 表示网络端口号。
 *
 * 端口范围为 0（0x0）到 65535（0xFFFF），构造时校验；
 * 常用服务端口以常量形式提供，全部平台可用。
 *
 * @property value 端口号数值
 */
class NetworkPort(val value: Int) {

    init {
        require(value in MIN_VALUE..MAX_VALUE) { "端口号必须在 $MIN_VALUE 到 $MAX_VALUE 之间，实际为 $value" }
    }

    override fun toString(): String = value.toString()

    override fun equals(other: Any?): Boolean = other is NetworkPort && other.value == value

    override fun hashCode(): Int = value

    companion object {
        const val MIN_VALUE = 0x0

        const val MAX_VALUE = 0xFFFF

        const val SIZE_BYTES: Int = 0x02

        const val SIZE_BITS: Int = 0x10

        fun of(port: Int): NetworkPort = NetworkPort(port)
    }
}
