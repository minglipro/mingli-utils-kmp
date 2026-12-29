package com.mingliqiye.utils.system

internal actual val platformOsName: String? = null

internal actual val platformFamilyName: String? = "wasi"

internal actual val platformTargetName: String = "wasmWasi"

internal actual val platformLineSeparator: String = "\n"

internal actual val platformFileSeparator: String = "/"

internal actual val platformLocalIps: Array<String> = emptyArray()

internal actual val platformLoopbackIps: Array<String> = emptyArray()

internal actual val platformPid: Long = -0x1L

internal actual val platformComputerName: String? = null

internal actual val platformUserName: String? = null

internal actual val platformMacAddressBytes: ByteArray? = null

internal actual val platformAllMacAddresses: Map<String, ByteArray> = emptyMap()

internal actual val platformAvailableProcessors: Int = 0x1
