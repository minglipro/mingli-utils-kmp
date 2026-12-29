@file:OptIn(
    kotlin.experimental.ExperimentalNativeApi::class,
    kotlinx.cinterop.ExperimentalForeignApi::class,
)

package com.mingliqiye.utils.system

import platform.posix.getpid
import kotlin.native.OsFamily
import kotlin.native.Platform

internal actual val platformOsName: String? by lazy {
    when (Platform.osFamily) {
        OsFamily.WINDOWS -> "Windows"
        OsFamily.LINUX -> "Linux"
        OsFamily.MACOSX -> "Mac OS X"
        OsFamily.IOS -> "iOS"
        OsFamily.ANDROID -> "Android"
        OsFamily.TVOS -> "tvOS"
        OsFamily.WATCHOS -> "watchOS"
        OsFamily.WASM -> "Wasm"
        OsFamily.UNKNOWN -> null
    }
}

internal actual val platformFamilyName: String? by lazy {
    when (Platform.osFamily) {
        OsFamily.WINDOWS -> "windows"
        OsFamily.LINUX -> "linux"
        OsFamily.MACOSX -> "macos"
        OsFamily.ANDROID -> "android"
        OsFamily.IOS -> "ios"
        OsFamily.TVOS -> "tvos"
        OsFamily.WATCHOS -> "watchos"
        OsFamily.WASM -> "wasm"
        OsFamily.UNKNOWN -> null
    }
}

internal actual val platformLineSeparator: String
    get() = if (Platform.osFamily == OsFamily.WINDOWS) "\r\n" else "\n"

internal actual val platformFileSeparator: String
    get() = if (Platform.osFamily == OsFamily.WINDOWS) "\\" else "/"

internal actual val platformPid: Long by lazy { getpid().toLong() }

internal actual val platformAvailableProcessors: Int by lazy { Platform.getAvailableProcessors() }
