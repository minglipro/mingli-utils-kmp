@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mingliqiye.utils.system

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.darwin.freeifaddrs
import platform.darwin.getifaddrs
import platform.darwin.ifaddrs
import platform.darwin.inet_ntop
import platform.posix.AF_INET
import platform.posix.AF_INET6
import platform.posix.AF_LINK
import platform.posix.IFF_LOOPBACK
import platform.posix.IFF_UP
import platform.posix.getenv
import platform.posix.sockaddr
import platform.posix.uname
import platform.posix.utsname

internal actual val platformLocalIps: Array<String> by lazy {
    collectIps(loopback = false, includeIpv6 = false, upOnly = true)
}

internal actual val platformLoopbackIps: Array<String> by lazy {
    collectIps(loopback = true, includeIpv6 = true, upOnly = true)
}

internal actual val platformMacAddressBytes: ByteArray? by lazy {
    collectMacAddresses(loopback = false, upOnly = true).values.firstOrNull()
}

internal actual val platformAllMacAddresses: Map<String, ByteArray> by lazy {
    collectMacAddresses(loopback = false, upOnly = false)
}

internal actual val platformComputerName: String? by lazy {
    environment("COMPUTERNAME") ?: environment("HOSTNAME") ?: hostName()
}

internal actual val platformUserName: String? by lazy {
    environment("USERNAME") ?: environment("USER")
}

private fun collectIps(loopback: Boolean, includeIpv6: Boolean, upOnly: Boolean): Array<String> {
    val result = mutableListOf<String>()
    forEachInterface { ifa ->
        val flags = ifa.ifa_flags.toInt()
        if (upOnly && (flags and IFF_UP) == 0) return@forEachInterface
        if (((flags and IFF_LOOPBACK) != 0) != loopback) return@forEachInterface
        val address = ifa.ifa_addr ?: return@forEachInterface
        val family = familyOf(address)
        if (family == AF_INET || (includeIpv6 && family == AF_INET6)) {
            formatAddress(family, address)?.let { result += it }
        }
    }
    return result.toTypedArray()
}

private fun collectMacAddresses(loopback: Boolean, upOnly: Boolean): Map<String, ByteArray> {
    val result = linkedMapOf<String, ByteArray>()
    forEachInterface { ifa ->
        val flags = ifa.ifa_flags.toInt()
        if (upOnly && (flags and IFF_UP) == 0) return@forEachInterface
        if (((flags and IFF_LOOPBACK) != 0) != loopback) return@forEachInterface
        val address = ifa.ifa_addr ?: return@forEachInterface
        if (familyOf(address) != AF_LINK) return@forEachInterface
        val mac = parseLinkLayerMac(address) ?: return@forEachInterface
        val name = ifa.ifa_name?.toKString() ?: return@forEachInterface
        result[name] = mac
    }
    return result
}

private inline fun forEachInterface(block: (ifaddrs) -> Unit) {
    val head = memScoped {
        val ifap = alloc<CPointerVar<ifaddrs>>()
        if (getifaddrs(ifap.ptr) != 0x0) null else ifap.value
    } ?: return
    try {
        var current: CPointer<ifaddrs>? = head
        while (current != null) {
            block(current.pointed)
            current = current.pointed.ifa_next
        }
    } finally {
        freeifaddrs(head)
    }
}

private fun familyOf(address: CPointer<sockaddr>): Int {
    val raw = address.readBytes(0x2)
    return raw[0x1].toInt() and 0xFF
}

private fun formatAddress(family: Int, address: CPointer<sockaddr>): String? {
    val (offset, length) = when (family) {
        AF_INET -> 0x4 to 0x4
        AF_INET6 -> 0x8 to 0x10
        else -> return null
    }
    val raw = address.readBytes(offset + length)
    val bytes = raw.copyOfRange(offset, offset + length)
    val output = ByteArray(0x40)
    bytes.usePinned { source ->
        output.usePinned { destination ->
            inet_ntop(family, source.addressOf(0), destination.addressOf(0), output.size.convert())
        }
    } ?: return null
    val terminator = output.indexOf(0x0.toByte()).let { if (it < 0x0) output.size else it }
    return output.copyOf(terminator).decodeToString()
}

private fun parseLinkLayerMac(address: CPointer<sockaddr>): ByteArray? {
    val header = address.readBytes(0x8)
    val totalLength = header[0x0].toInt() and 0xFF
    val nameLength = header[0x5].toInt() and 0xFF
    val addressLength = header[0x6].toInt() and 0xFF
    if (addressLength != 0x6) return null
    val macOffset = 0x8 + nameLength
    if (totalLength < macOffset + 0x6) return null
    val raw = address.readBytes(macOffset + 0x6)
    val mac = raw.copyOfRange(macOffset, macOffset + 0x6)
    return mac.takeIf { isUsableMac(it) }
}

private fun isUsableMac(mac: ByteArray): Boolean {
    if ((mac[0x0].toInt() and 0x1) != 0) return false
    if (mac.all { it == 0x0.toByte() }) return false
    if (mac.all { it == 0xFF.toByte() }) return false
    return true
}

private fun environment(name: String): String? = getenv(name)?.toKString()?.takeIf { it.isNotBlank() }

private fun hostName(): String? = memScoped {
    val info = alloc<utsname>()
    if (uname(info.ptr) != 0x0) return@memScoped null
    info.nodename.toKString().takeIf { it.isNotBlank() }
}
