package com.mingliqiye.utils.file

import kotlinx.io.IOException
import kotlinx.io.SystemLineSeparator
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray

/*
 * 跨平台文件工具：基于 `kotlinx-io` 的 `kotlinx.io.files.Path` + [SystemFileSystem] 扩展（commonMain）。
 *
 * 对应 JVM 版 `FileUtils` 的核心文件操作；JVM 的 `String`/`java.io.File`/`java.nio.file.Path` 与 `Charset` 重载
 * 仍保留在 `FileUtils.kt`（内部委托本文件），以保持原有 Java/Kotlin API 与字符集能力。
 *
 * 平台支持说明：
 * - JVM / Native（含 Windows、Linux、macOS、iOS、Android Native）：`SystemFileSystem` 可用；
 * - JS：仅 **Node.js** 运行时可读写文件；浏览器运行时调用 [SystemFileSystem] 会抛 `UnsupportedOperationException`；
 *   因此文件相关测试只放在 JVM/Native/Node，不放入会同时在浏览器执行的 `commonTest`；
 * - 字符串统一为 UTF-8；行分隔符为平台分隔符（`kotlinx.io.SystemLineSeparator`，与 JVM `Files.write` 一致）；
 * - 异常统一为 `kotlinx.io.IOException`（JVM 上即 `java.io.IOException`）；错误返回型函数（[delete]/[exists]/
 *   [getFileSize]/[createDirectory]）沿用吞异常返回 `false`/`-1` 的语义。
 */

/**
 * 将文本按行拆分，识别 `\r\n`、`\n`、`\r`，并与 JVM `Files.readAllLines`/`BufferedReader.readLine` 保持一致：
 * 空文本返回空列表；末尾换行不会产生额外空行，但连续换行会产生空行。
 */
fun splitLines(text: String): List<String> {
    if (text.isEmpty()) {
        return emptyList()
    }
    val lines = mutableListOf<String>()
    val current = StringBuilder()
    var index = 0
    while (index < text.length) {
        val char = text[index]
        if (char == '\r' || char == '\n') {
            lines.add(current.toString())
            current.clear()
            if (char == '\r' && index + 1 < text.length && text[index + 1] == '\n') {
                index++
            }
        } else {
            current.append(char)
        }
        index++
    }
    if (current.isNotEmpty()) {
        lines.add(current.toString())
    }
    return lines
}

/**
 * 将行列表拼接为文本，每行后追加平台行分隔符（与 JVM `Files.write(path, lines, charset)` 一致）。
 *
 * 空列表返回空字符串（写入时创建/截断为空文件）。
 */
fun joinLines(lines: List<String>): String = buildString {
    for (line in lines) {
        append(line)
        append(SystemLineSeparator)
    }
}

/** 读取文件全部字节。 */
fun Path.readByteArray(): ByteArray = SystemFileSystem.source(this).buffered().use { it.readByteArray() }

/** 写入字节数组，自动创建父目录并覆盖已有内容。 */
fun Path.writeByteArray(data: ByteArray) {
    ensureParentDirectory(this)
    SystemFileSystem.sink(this).buffered().use { it.write(data) }
}

/** 将字节数组追加到文件末尾，自动创建父目录；文件不存在时创建。 */
fun Path.appendByteArray(data: ByteArray) {
    ensureParentDirectory(this)
    SystemFileSystem.sink(this, append = true).buffered().use { it.write(data) }
}

/** 读取文件内容并按 UTF-8 解码为字符串。 */
fun Path.readFileToString(): String = readByteArray().decodeToString()

/** 将字符串按 UTF-8 编码写入文件（覆盖已有内容，自动创建父目录）。 */
fun Path.writeStringToFile(content: String) {
    writeByteArray(content.encodeToByteArray())
}

/** 读取文件内容（UTF-8）并按行拆分；行语义见 [splitLines]。 */
fun Path.readLines(): List<String> = splitLines(readFileToString())

/** 将行列表按平台行分隔符写入文件（UTF-8）；行语义见 [joinLines]。 */
fun Path.writeLines(lines: List<String>) {
    writeStringToFile(joinLines(lines))
}

/**
 * 复制当前文件到 [target]。
 *
 * @param target 目标文件路径
 * @param overwrite 目标已存在时是否覆盖，默认 `false`（目标存在时抛 [IOException]）
 * @throws IOException 读取/写入失败或目标已存在且未允许覆盖时抛出
 */
fun Path.copyTo(target: Path, overwrite: Boolean = false) {
    if (this == target) {
        return
    }
    if (!overwrite && SystemFileSystem.exists(target)) {
        throw IOException("目标文件已存在: $target")
    }
    ensureParentDirectory(target)
    SystemFileSystem.source(this).buffered().use { source ->
        SystemFileSystem.sink(target).buffered().use { sink ->
            source.transferTo(sink)
        }
    }
}

/**
 * 删除文件或空目录（非递归）。
 *
 * 与 JVM 旧 `File.deleteIfExists` 语义一致：路径不存在返回 `false`；非空目录/删除失败返回 `false`。
 *
 * @return 实际删除成功返回 `true`；不存在或失败返回 `false`
 */
fun Path.delete(): Boolean = try {
    if (!SystemFileSystem.exists(this)) {
        false
    } else {
        SystemFileSystem.delete(this, mustExist = true)
        true
    }
} catch (_: IOException) {
    false
}

/** 判断文件或目录是否存在；底层检查失败时返回 `false`。 */
fun Path.exists(): Boolean = try {
    SystemFileSystem.exists(this)
} catch (_: IOException) {
    false
}

/**
 * 获取普通文件大小（字节）。
 *
 * @return 普通文件字节数；不存在、目录或无法读取时返回 `-1`
 */
fun Path.getFileSize(): Long = try {
    val metadata = SystemFileSystem.metadataOrNull(this)
    if (metadata != null && metadata.isRegularFile) metadata.size else -1L
} catch (_: IOException) {
    -1L
}

/**
 * 创建当前路径对应的目录树（父目录一并创建）。
 *
 * @return 成功（含目录已存在）返回 `true`；失败返回 `false`
 */
fun Path.createDirectory(): Boolean = try {
    SystemFileSystem.createDirectories(this)
    true
} catch (_: IOException) {
    false
}

/**
 * 分块读取文件为字节数组列表。
 *
 * @param chunkSize 每块最大字节数，必须大于 0
 * @throws IllegalArgumentException [chunkSize] 小于等于 0 时抛出
 * @throws IOException 读取失败时抛出
 */
fun Path.readByteArrayChunks(chunkSize: Int): List<ByteArray> {
    require(chunkSize > 0) { "chunkSize 必须大于 0: $chunkSize" }
    val chunks = mutableListOf<ByteArray>()
    SystemFileSystem.source(this).buffered().use { source ->
        val buffer = ByteArray(chunkSize)
        while (true) {
            val read = source.readAtMostTo(buffer)
            if (read <= 0) {
                break
            }
            chunks.add(buffer.copyOf(read))
        }
    }
    return chunks
}

/**
 * 将多个字节数组块依次写入文件（覆盖已有内容，自动创建父目录）。
 *
 * @throws IOException 写入失败时抛出
 */
fun Path.writeByteArrayChunks(chunks: List<ByteArray>) {
    ensureParentDirectory(this)
    SystemFileSystem.sink(this).buffered().use { sink ->
        for (chunk in chunks) {
            if (chunk.isNotEmpty()) {
                sink.write(chunk)
            }
        }
    }
}

private fun ensureParentDirectory(path: Path) {
    path.parent?.let { SystemFileSystem.createDirectories(it) }
}
