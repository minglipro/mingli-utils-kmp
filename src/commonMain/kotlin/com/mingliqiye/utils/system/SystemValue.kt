package com.mingliqiye.utils.system

import com.mingliqiye.utils.random.SystemSecureRandom

private val HEX_UPPER: Array<String> = Array(0x100) { it.toString(0x10).padStart(0x2, '0') }
private val UNIX_PREFIXES = arrayOf("Linux", "AIX", "SunOS", "Mac OS X", "FreeBSD")

internal expect val platformOsName: String?
internal expect val platformFamilyName: String?
internal expect val platformTargetName: String
internal expect val platformLineSeparator: String
internal expect val platformFileSeparator: String
internal expect val platformLocalIps: Array<String>
internal expect val platformLoopbackIps: Array<String>
internal expect val platformPid: Long
internal expect val platformComputerName: String?
internal expect val platformUserName: String?
internal expect val platformMacAddressBytes: ByteArray?
internal expect val platformAllMacAddresses: Map<String, ByteArray>
internal expect val platformAvailableProcessors: Int

/**
 * 操作系统名称属性，延迟初始化
 */
val osName: String? by lazy {
    platformOsName?.takeIf { it.isNotBlank() }
}

/**
 * 归一化的平台名称。
 *
 * 取值为 `windows`、`macos`、`linux`、`freebsd`、`android`、`ios`、`tvos`、`watchos`、`web`、`wasi`，
 * 无法识别时为 `unknown`。
 */
val platformName: String by lazy {
    platformFamilyName?.takeIf { it.isNotBlank() } ?: "unknown"
}

/**
 * 当前 Kotlin Multiplatform 编译目标名称，例如 `jvm`、`js`、`wasmJs`、`mingwX64`。
 */
val currentTarget: String
    get() = platformTargetName

/**
 * [currentTarget] 的别名。
 */
val targetName: String
    get() = currentTarget

/**
 * 判断当前操作系统是否为 Windows
 */
val isWindows: Boolean by lazy {
    osName?.startsWith("Windows") == true
}

/**
 * 判断当前操作系统是否为 Mac
 */
val isMac: Boolean by lazy {
    osName?.startsWith("Mac") == true
}

/**
 * 判断当前操作系统是否为 Unix/Linux（含 macOS）
 */
val isUnix: Boolean by lazy {
    val name = osName ?: return@lazy false
    UNIX_PREFIXES.any { name.startsWith(it) }
}

/**
 * 本地 IPv4 地址数组。
 *
 * JVM、Native 下返回已启用、非回环的 IPv4 地址；Web/WasmWasi 暂不提供，返回空数组。
 */
val localIps: Array<String> by lazy { platformLocalIps }

/**
 * 本地 IPv4 地址列表
 */
val localIpsByList: List<String> by lazy { localIps.toList() }

/**
 * 本地回环地址数组；枚举失败时至少包含 `127.0.0.1`
 */
val loopbackIps: Array<String> by lazy {
    val ips = platformLoopbackIps
    if (ips.isEmpty()) arrayOf("127.0.0.1") else ips
}

/**
 * 本地回环地址列表
 */
val loopbackIpsByList: List<String> by lazy { loopbackIps.toList() }

/**
 * 当前进程 PID；获取失败返回 -1
 */
val getPid: Long by lazy { platformPid }

/**
 * 当前进程 PID 字符串；获取失败返回 "-1"
 */
val pidAsString: String by lazy {
    val pid = getPid
    if (pid == -0x1L) "-1" else pid.toString()
}

/**
 * 计算机名；获取失败返回 "unknown"
 */
val computerName: String by lazy {
    platformComputerName?.takeIf { it.isNotBlank() } ?: "unknown"
}

/**
 * 当前用户名；获取失败返回 "unknown"
 */
val userName: String by lazy {
    platformUserName?.takeIf { it.isNotBlank() } ?: "unknown"
}

private fun randomByte(size: Int): ByteArray = SystemSecureRandom.nextBytes(ByteArray(size))

/**
 * 本机 MAC 地址字节数组
 *
 * 未找到可用网卡时回退为 6 字节随机数，避免下游拿到空数组导致错误。
 */
val macAddressBytes: ByteArray by lazy {
    platformMacAddressBytes?.takeIf { it.size == 0x6 }?.copyOf()
        ?: randomByte(0x6).also { it[0] = (it[0].toInt() or 0x01).toByte() }
}

val macAddressBytesNull: ByteArray? by lazy {
    platformMacAddressBytes
}

/**
 * 本机 MAC 地址的十六进制字符串列表（大写）
 */
val macAddressStringList: List<String> by lazy {
    macAddressBytes.map { HEX_UPPER[it.toInt() and 0xFF] }
}

/**
 * 本机 MAC 地址的格式化字符串，如 `00:11:22:33:44:55`
 */
val macAddressFormattedString: String by lazy {
    macAddressBytes.joinToString(":") { HEX_UPPER[it.toInt() and 0xFF] }
}

/**
 * 所有非回环、非虚拟网卡的 MAC 地址映射，key 为网卡名
 */
val allMacAddresses: Map<String, ByteArray> by lazy {
    platformAllMacAddresses
}

/**
 * 所有网卡 MAC 地址的十六进制字符串列表映射
 */
val allMacAddressesStringList: Map<String, List<String>> by lazy {
    allMacAddresses.mapValues { (_, bytes) -> bytes.map { HEX_UPPER[it.toInt() and 0xFF] } }
}

/**
 * 可用处理器数量
 */
val availableProcessors: Int by lazy {
    platformAvailableProcessors.coerceAtLeast(0x1)
}

/**
 * LF 行分隔符常量（`\n`）
 */
@Suppress("ktlint:standard:property-naming")
const val lineSeparatorLF = "\n"

/**
 * CR 行分隔符常量（`\r`）
 */
@Suppress("ktlint:standard:property-naming")
const val lineSeparatorCR = "\r"

/**
 * CRLF 行分隔符常量（`\r\n`）
 */
@Suppress("ktlint:standard:property-naming")
const val lineSeparatorCRLF = lineSeparatorCR + lineSeparatorLF

@Suppress("ktlint:standard:property-naming")
const val fileSeparatorUnix = '/'

@Suppress("ktlint:standard:property-naming")
const val fileSeparatorWindows = '\\'

/**
 * 当前平台的行分隔符。
 */
val lineSeparator: String
    get() = platformLineSeparator

/**
 * 当前平台的文件分隔符。
 */
val fileSeparator: String
    get() = platformFileSeparator
