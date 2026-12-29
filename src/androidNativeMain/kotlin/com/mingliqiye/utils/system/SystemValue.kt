@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.mingliqiye.utils.system

import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import platform.posix.fclose
import platform.posix.fgets
import platform.posix.fopen
import platform.posix.getenv
import platform.posix.uname
import platform.posix.utsname

internal actual val platformLocalIps: Array<String> by lazy {
    collectLocalIps().filterNot { it.startsWith("127.") }.toTypedArray()
}

internal actual val platformLoopbackIps: Array<String> by lazy {
    collectLocalIps().filter { it.startsWith("127.") }.toTypedArray()
}

internal actual val platformMacAddressBytes: ByteArray? by lazy {
    readMacAddresses().values.firstOrNull()
}

internal actual val platformAllMacAddresses: Map<String, ByteArray> by lazy {
    readMacAddresses()
}

internal actual val platformComputerName: String? by lazy {
    environment("COMPUTERNAME") ?: environment("HOSTNAME") ?: hostName()
}

internal actual val platformUserName: String? by lazy {
    environment("USERNAME") ?: environment("USER")
}

private fun environment(name: String): String? = getenv(name)?.toKString()?.takeIf { it.isNotBlank() }

private fun hostName(): String? = memScoped {
    val info = alloc<utsname>()
    if (uname(info.ptr) != 0x0) return@memScoped null
    info.nodename.toKString().takeIf { it.isNotBlank() }
}

private val MAC_INTERFACE_NAMES = arrayOf("wlan0", "wlan1", "eth0", "eth1", "rmnet_data0", "ccmni0")

private fun collectLocalIps(): List<String> {
    val text = readTextFile("/proc/net/fib_trie") ?: return emptyList()
    val result = linkedSetOf<String>()
    var candidate: String? = null
    for (line in text.lineSequence()) {
        val trimmed = line.trim()
        if (trimmed.startsWith("|-- ")) {
            val value = trimmed.removePrefix("|-- ").trim()
            if (value.count { it == '.' } == 0x3) {
                candidate = value
            }
        } else if (trimmed.contains("host LOCAL") && candidate != null) {
            result += candidate
        }
    }
    return result.toList()
}

private fun readMacAddresses(): Map<String, ByteArray> {
    val result = linkedMapOf<String, ByteArray>()
    for (name in MAC_INTERFACE_NAMES) {
        val raw = readTextFile("/sys/class/net/$name/address") ?: continue
        val mac = parseMacAddress(raw) ?: continue
        if (isUsableMac(mac)) {
            result[name] = mac
        }
    }
    return result
}

private fun readTextFile(path: String): String? {
    val file = fopen(path, "r") ?: return null
    val buffer = ByteArray(0x1000)
    val content = StringBuilder()
    try {
        buffer.usePinned { pinned ->
            while (fgets(pinned.addressOf(0), buffer.size, file) != null) {
                val terminator = buffer.indexOf(0x0.toByte()).let { if (it < 0x0) buffer.size else it }
                content.append(buffer.copyOf(terminator).decodeToString())
            }
        }
    } finally {
        fclose(file)
    }
    return if (content.isEmpty()) null else content.toString()
}

private fun parseMacAddress(text: String): ByteArray? {
    val value = text.trim()
    if (value.length < 0x11) {
        return null
    }
    val mac = ByteArray(0x6)
    for (index in 0x0 until 0x6) {
        val offset = index * 0x3
        val high = hexValue(value[offset])
        val low = hexValue(value[offset + 0x1])
        if (high < 0x0 || low < 0x0) {
            return null
        }
        mac[index] = ((high shl 0x4) or low).toByte()
        if (index < 0x5 && value[offset + 0x2] != ':') {
            return null
        }
    }
    return mac
}

private fun hexValue(value: Char): Int = when (value) {
    in '0'..'9' -> value.code - '0'.code
    in 'a'..'f' -> value.code - 'a'.code + 0xA
    in 'A'..'F' -> value.code - 'A'.code + 0xA
    else -> -0x1
}

private fun isUsableMac(mac: ByteArray): Boolean {
    if ((mac[0x0].toInt() and 0x1) != 0x0) return false
    if (mac.all { it == 0x0.toByte() }) return false
    if (mac.all { it == 0xFF.toByte() }) return false
    return true
}
