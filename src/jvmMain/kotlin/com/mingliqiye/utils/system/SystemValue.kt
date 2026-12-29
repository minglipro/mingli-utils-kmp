@file:JvmName("SystemValueJvm")

package com.mingliqiye.utils.system

import java.io.File
import java.net.InetAddress
import java.net.NetworkInterface

internal actual val platformOsName: String? by lazy {
    runCatching { System.getProperty("os.name") }.getOrNull()
}

internal actual val platformFamilyName: String? by lazy {
    when {
        platformOsName?.startsWith("Windows") == true -> "windows"
        platformOsName?.startsWith("Mac") == true -> "macos"
        platformOsName?.startsWith("Linux") == true -> "linux"
        platformOsName?.startsWith("FreeBSD") == true -> "freebsd"
        platformOsName?.startsWith("Android") == true -> "android"
        else -> null
    }
}

internal actual val platformTargetName: String = "jvm"

internal actual val platformLineSeparator: String
    get() = System.lineSeparator()

internal actual val platformFileSeparator: String
    get() = File.separator

internal actual val platformLocalIps: Array<String> by lazy {
    runCatching {
        activeNetworkInterfaces()
            .flatMap { it.inetAddresses.toList().asSequence() }
            .filter { it.address.size == 0x4 }
            .mapNotNull { it.hostAddress }
            .toList()
            .toTypedArray()
    }.getOrElse { emptyArray() }
}

internal actual val platformLoopbackIps: Array<String> by lazy {
    runCatching {
        NetworkInterface
            .getNetworkInterfaces()
            .toList()
            .asSequence()
            .filter { it.isLoopback && it.isUp }
            .flatMap { it.inetAddresses.toList().asSequence() }
            .mapNotNull { it.hostAddress }
            .toList()
            .toTypedArray()
    }.getOrElse { emptyArray() }
}

internal actual val platformPid: Long by lazy {
    runCatching { ProcessHandle.current().pid() }.getOrElse { -0x1L }
}

internal actual val platformComputerName: String? by lazy {
    getEnvVar("COMPUTERNAME") ?: getEnvVar("HOSTNAME")
        ?: runCatching { InetAddress.getLocalHost().hostName }.getOrNull()
}

internal actual val platformUserName: String? by lazy {
    getEnvVar("USERNAME") ?: getEnvVar("USER") ?: runCatching { System.getProperty("user.name") }.getOrNull()
}

internal actual val platformMacAddressBytes: ByteArray? by lazy {
    runCatching {
        activeNetworkInterfaces()
            .mapNotNull { runCatching { it.hardwareAddress }.getOrNull() }
            .firstOrNull { it.size == 0x6 }
    }.getOrNull()
}

internal actual val platformAllMacAddresses: Map<String, ByteArray> by lazy {
    runCatching {
        NetworkInterface
            .getNetworkInterfaces()
            .toList()
            .asSequence()
            .filter { !it.isLoopback && !it.isVirtual }
            .mapNotNull { ni ->
                val mac = runCatching { ni.hardwareAddress }.getOrNull()
                if (mac != null && mac.isNotEmpty()) ni.name to mac else null
            }.toMap()
    }.getOrElse { emptyMap() }
}

internal actual val platformAvailableProcessors: Int by lazy {
    Runtime.getRuntime().availableProcessors()
}

private fun getEnvVar(name: String): String? = runCatching {
    System.getenv(name)?.takeIf { it.isNotBlank() }
}.getOrNull()

private fun activeNetworkInterfaces(): Sequence<NetworkInterface> = NetworkInterface
    .getNetworkInterfaces()
    .toList()
    .asSequence()
    .filter { !it.isLoopback && !it.isVirtual && it.isUp }
