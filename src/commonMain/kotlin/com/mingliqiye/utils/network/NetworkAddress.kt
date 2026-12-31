package com.mingliqiye.utils.network

/**
 * 表示网络地址（IPv4 或 IPv6）。
 *
 * 仅表示与校验，不做域名解析；IPv6 地址在 equals / hashCode 中按小写规范化，
 * 全部平台可用。
 *
 * @property address 规范化后的地址文本
 * @property version 地址版本
 */
class NetworkAddress private constructor(val address: String, val version: AddressVersion) {

    /** 地址版本。 */
    enum class AddressVersion {
        /** IPv4（点分十进制）。 */
        IPV4,

        /** IPv6（冒号十六进制）。 */
        IPV6,
    }

    override fun toString(): String = address

    override fun equals(other: Any?): Boolean =
        other is NetworkAddress && other.version == version && other.address == address

    override fun hashCode(): Int = address.hashCode() * 0x1F + version.ordinal

    companion object {

        /**
         * 解析并校验网络地址。
         *
         * @param address 地址文本（IPv4 点分十进制或 IPv6 冒号十六进制）
         * @return 网络地址实例
         * @throws IllegalArgumentException 地址格式非法时抛出
         */
        fun of(address: String): NetworkAddress {
            val trimmed = address.trim()
            require(trimmed.isNotEmpty()) { "地址不能为空" }
            return if (trimmed.contains(':')) {
                NetworkAddress(parseIpv6(trimmed), AddressVersion.IPV6)
            } else {
                NetworkAddress(parseIpv4(trimmed), AddressVersion.IPV4)
            }
        }

        /** 解析 IPv4 点分十进制，四段各 0-255。 */
        private fun parseIpv4(text: String): String {
            val parts = text.split('.')
            require(parts.size == 0x4) { "IPv4 地址必须为四段点分十进制，实际为 $text" }
            parts.forEach { part ->
                val value = part.toIntOrNull()
                require(value != null && value in 0x0..0xFF) { "IPv4 段必须在 0 到 255 之间，实际为 $part" }
                require(part == value.toString()) { "IPv4 段不允许前导零，实际为 $part" }
            }
            return text
        }

        /** 解析 IPv6 冒号十六进制（支持 :: 压缩一次），输出小写规范形式。 */
        private fun parseIpv6(text: String): String {
            require(!text.contains(":::")) { "IPv6 地址中 :: 压缩至多出现一次，实际为 $text" }
            val sides = text.split("::", limit = 0x2)
            require(sides.size <= 0x2) { "IPv6 地址中 :: 压缩至多出现一次，实际为 $text" }
            val segments = mutableListOf<String>()
            for (side in sides) {
                if (side.isEmpty()) continue
                segments.addAll(side.split(':'))
            }
            require(segments.size <= 0x8) { "IPv6 地址段数超过 8，实际为 $text" }
            segments.forEach { segment ->
                val value = segment.toIntOrNull(0x10)
                require(value != null && value in 0x0..0xFFFF) { "IPv6 段必须为 0 到 ffff 的十六进制，实际为 $segment" }
            }
            return text.lowercase()
        }
    }
}
