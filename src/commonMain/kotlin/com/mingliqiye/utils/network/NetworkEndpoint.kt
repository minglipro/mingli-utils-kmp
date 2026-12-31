package com.mingliqiye.utils.network

import com.mingliqiye.utils.network.NetworkAddress.AddressVersion.IPV6

/**
 * 表示网络端点：网络地址与端口号的组合。
 *
 * 文本形式为 `address:port`；IPv6 地址按惯例使用方括号包围（如 `[::1]:8080`），
 * 全部平台可用。
 *
 * @property address 网络地址
 * @property port 端口号
 */
class NetworkEndpoint(val address: NetworkAddress, val port: NetworkPort) {
    override fun toString(): String = if (address.version == IPV6) "[$address]:$port" else "$address:$port"

    override fun equals(other: Any?): Boolean =
        other is NetworkEndpoint && other.address == address && other.port == port

    override fun hashCode(): Int = address.hashCode() * 0x1F + port.hashCode()

    companion object {

        /**
         * 由地址与端口号构造网络端点。
         *
         * @param host 地址文本（IPv4 点分十进制或 IPv6 冒号十六进制）
         * @param port 端口号
         * @return 网络端点实例
         */
        fun of(host: String, port: Int): NetworkEndpoint = NetworkEndpoint(NetworkAddress.of(host), NetworkPort(port))

        /**
         * 解析 `address:port` 形式的端点文本。
         *
         * @param text 端点文本，IPv6 地址需用方括号包围（如 `[::1]:8080`）
         * @return 网络端点实例
         * @throws IllegalArgumentException 文本格式非法时抛出
         */
        fun of(text: String): NetworkEndpoint {
            val trimmed = text.trim()
            val addressPart: String
            val portPart: String
            if (trimmed.startsWith('[')) {
                val closing = trimmed.indexOf(']')
                require(closing > 0x0 && closing + 0x1 < trimmed.length && trimmed[closing + 0x1] == ':') {
                    "IPv6 端点必须为 [地址]:端口 形式，实际为 $text"
                }
                addressPart = trimmed.substring(0x1, closing)
                portPart = trimmed.substring(closing + 0x2)
            } else {
                val colon = trimmed.lastIndexOf(':')
                require(colon > 0x0 && colon == trimmed.indexOf(':')) {
                    "端点必须为 地址:端口 形式且地址中不含冒号（IPv6 请用方括号），实际为 $text"
                }
                addressPart = trimmed.substring(0x0, colon)
                portPart = trimmed.substring(colon + 0x1)
            }
            val portValue = portPart.toIntOrNull()
            require(portValue != null) { "端口必须为数字，实际为 $portPart" }
            return NetworkEndpoint(NetworkAddress.of(addressPart), NetworkPort(portValue))
        }
    }
}
