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
        require(value in MIN_PORT..MAX_PORT) { "端口号必须在 $MIN_PORT 到 $MAX_PORT 之间，实际为 $value" }
    }

    override fun toString(): String = value.toString()

    override fun equals(other: Any?): Boolean = other is NetworkPort && other.value == value

    override fun hashCode(): Int = value

    companion object {
        /** 端口号最小值。 */
        const val MIN_PORT = 0x0

        /** 端口号最大值。 */
        const val MAX_PORT = 0xFFFF

        /** HTTP 默认端口（80）。 */
        val HTTP = NetworkPort(0x50)

        /** HTTPS 默认端口（443）。 */
        val HTTPS = NetworkPort(0x1BB)

        /** DNS 默认端口（53）。 */
        val DNS = NetworkPort(0x35)

        /** SSH 默认端口（22）。 */
        val SSH = NetworkPort(0x16)

        /** SMTP 默认端口（25）。 */
        val SMTP = NetworkPort(0x19)
    }
}
