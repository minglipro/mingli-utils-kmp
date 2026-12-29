@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mingliqiye.utils.system

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ShortVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKString
import kotlinx.cinterop.toKStringFromUtf16
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.iphlpapi.GetAdaptersAddresses
import platform.iphlpapi.IP_ADAPTER_ADDRESSES
import platform.posix.AF_INET
import platform.posix.AF_INET6
import platform.posix.sockaddr
import platform.windows.GetComputerNameA
import platform.windows.GetUserNameA
import platform.windows.inet_ntop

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
    readWindowsName { buffer, size -> GetComputerNameA(buffer, size) }
}

internal actual val platformUserName: String? by lazy {
    readWindowsName { buffer, size -> GetUserNameA(buffer, size) }
}

private inline fun readWindowsName(call: (CPointer<ByteVar>, CPointer<UIntVar>) -> Int): String? {
    val buffer = ByteArray(0x100)
    return buffer.usePinned { pinned ->
        memScoped {
            val size = alloc<UIntVar>()
            size.value = buffer.size.toUInt()
            if (call(pinned.addressOf(0), size.ptr) == 0x0) return@memScoped null
            val length = buffer.indexOf(0x0.toByte()).let { if (it < 0x0) buffer.size else it }
            buffer.copyOf(length).decodeToString().takeIf { it.isNotBlank() }
        }
    }
}

private fun collectIps(loopback: Boolean, includeIpv6: Boolean, upOnly: Boolean): Array<String> {
    val result = mutableListOf<String>()
    forEachAdapter { adapter ->
        val flags = adapter.pointed
        if (upOnly && flags.OperStatus != 0x1u) return@forEachAdapter
        if ((flags.IfType == LOOPBACK_IFTYPE) != loopback) return@forEachAdapter
        var unicast = flags.FirstUnicastAddress
        while (unicast != null) {
            val address = unicast.pointed.Address.lpSockaddr
            if (address != null) {
                val family = familyOf(address)
                if (family == AF_INET || (includeIpv6 && family == AF_INET6)) {
                    formatAddress(family, address)?.let { result += it }
                }
            }
            unicast = unicast.pointed.Next
        }
    }
    return result.toTypedArray()
}

private fun collectMacAddresses(loopback: Boolean, upOnly: Boolean): Map<String, ByteArray> {
    val result = linkedMapOf<String, ByteArray>()
    forEachAdapter { adapter ->
        val item = adapter.pointed
        if (upOnly && item.OperStatus != 0x1u) return@forEachAdapter
        if ((item.IfType == LOOPBACK_IFTYPE) != loopback) return@forEachAdapter
        if (item.PhysicalAddressLength != 0x6u) return@forEachAdapter
        val mac = item.PhysicalAddress.readBytes(0x6)
        if (!isUsableMac(mac)) return@forEachAdapter
        val name = item.FriendlyName?.reinterpret<ShortVar>()?.toKStringFromUtf16()
            ?.takeIf { it.isNotBlank() }
            ?: item.AdapterName?.toKString()
            ?: return@forEachAdapter
        result[name] = mac
    }
    return result
}

private inline fun forEachAdapter(block: (CPointer<IP_ADAPTER_ADDRESSES>) -> Unit) {
    val buffer = ByteArray(0x40000)
    buffer.usePinned { pinned ->
        memScoped {
            val size = alloc<UIntVar>()
            size.value = buffer.size.toUInt()
            val result = GetAdaptersAddresses(
                0x0u,
                0x000Eu,
                null,
                pinned.addressOf(0).reinterpret<IP_ADAPTER_ADDRESSES>(),
                size.ptr,
            )
            if (result != 0x0u) {
                return@memScoped
            }
            var current: CPointer<IP_ADAPTER_ADDRESSES>? =
                pinned.addressOf(0).reinterpret<IP_ADAPTER_ADDRESSES>()
            while (current != null) {
                block(current)
                current = current.pointed.Next
            }
        }
    }
}

private fun familyOf(address: CPointer<sockaddr>): Int {
    val raw = address.readBytes(0x2)
    return (raw[0x0].toInt() and 0xFF) or ((raw[0x1].toInt() and 0xFF) shl 0x8)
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

private fun isUsableMac(mac: ByteArray): Boolean {
    if ((mac[0x0].toInt() and 0x1) != 0) return false
    if (mac.all { it == 0x0.toByte() }) return false
    if (mac.all { it == 0xFF.toByte() }) return false
    return true
}

private const val LOOPBACK_IFTYPE: UInt = 0x18u
