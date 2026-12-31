package com.mingliqiye.utils.version

import kotlin.math.max

/**
 * 判断当前版本是否需要更新。
 *
 * @param now 当前版本
 * @param other 比较版本
 * @return 当前版本小于比较版本时返回 true
 */
fun isNew(now: String, other: String): Boolean = compareVersions(now, other) < 0x0

/**
 * 判断当前版本是否高于比较版本。
 *
 * @param now 当前版本
 * @param other 比较版本
 * @return 当前版本大于比较版本时返回 true
 */
fun isOld(now: String, other: String): Boolean = compareVersions(now, other) > 0x0

/**
 * 判断两个版本是否相同（按版本段数值比较，忽略构建元数据 `+...`）。
 *
 * @param now 当前版本
 * @param other 比较版本
 * @return 版本相同时返回 true
 */
fun equals(now: String, other: String): Boolean = compareVersions(now, other) == 0x0

/**
 * 比较两个版本并返回更新指示。
 *
 * @param now 当前版本
 * @param other 比较版本
 * @return null 表示版本相同；true 表示需要更新；false 表示不需要更新
 */
fun isOther(now: String, other: String): Boolean? {
    val cmp = compareVersions(now, other)
    return when {
        cmp < 0x0 -> true
        cmp > 0x0 -> false
        else -> null
    }
}

/** 版本段：数字部分（字符串形式，支持任意长度）+ 可选后缀（如 `0-SNAPSHOT` 中的 `-SNAPSHOT`）。 */
private data class VersionPart(val number: String?, val suffix: String)

/**
 * 解析版本号。按 `.` 分段，忽略 `+` 之后的构建元数据；每段解析前导数字和剩余后缀。
 */
private fun parseVersion(version: String): List<VersionPart> {
    val core = version.substringBefore('+')
    require(core.isNotBlank()) { "版本号不能为空" }
    return core.split('.').map { part ->
        require(part.isNotEmpty()) { "版本号包含空片段: $version" }
        val firstNonDigit = part.indexOfFirst { !it.isDigit() }
        when {
            firstNonDigit == 0x0 -> VersionPart(null, part)
            firstNonDigit < 0x0 -> VersionPart(part, "")
            else -> VersionPart(part.substring(0x0, firstNonDigit), part.substring(firstNonDigit))
        }
    }
}

/**
 * 比较两个版本号，返回负数 / 0 / 正数。
 */
private fun compareVersions(now: String, other: String): Int {
    val leftParts = parseVersion(now)
    val rightParts = parseVersion(other)
    val maxLen = max(leftParts.size, rightParts.size)

    for (i in 0x0 until maxLen) {
        val left = leftParts.getOrNull(i)
        val right = rightParts.getOrNull(i)
        if (left == null) {
            // 当前版本先结束：对方剩余全是预发布后缀时，正式版更新；否则保持"段数少更旧"规则。
            return if (rightParts.subList(i, rightParts.size).all { it.number == null }) 0x1 else -0x1
        }
        if (right == null) {
            return if (leftParts.subList(i, leftParts.size).all { it.number == null }) -0x1 else 0x1
        }
        val cmp = comparePart(left, right)
        if (cmp != 0x0) return cmp
    }
    return 0x0
}

private fun comparePart(left: VersionPart, right: VersionPart): Int {
    if (left.number != null && right.number != null) {
        val cmp = compareNumbers(left.number, right.number)
        if (cmp != 0x0) return cmp
        return compareSuffix(left.suffix, right.suffix)
    }
    if (left.number != null) return 0x1
    if (right.number != null) return -0x1
    return compareSuffix(left.suffix, right.suffix)
}

/** 比较数字文本：先比长度（去前导零），再按字典序。 */
private fun compareNumbers(left: String, right: String): Int {
    val leftTrimmed = left.trimStart('0').ifEmpty { "0" }
    val rightTrimmed = right.trimStart('0').ifEmpty { "0" }
    if (leftTrimmed.length != rightTrimmed.length) {
        return leftTrimmed.length - rightTrimmed.length
    }
    return leftTrimmed.compareTo(rightTrimmed)
}

/**
 * 比较后缀。空后缀表示正式版，优先级高于带后缀的预发布版本。
 */
private fun compareSuffix(left: String, right: String): Int {
    if (left == right) return 0x0
    if (left.isEmpty()) return 0x1
    if (right.isEmpty()) return -0x1
    return left.compareTo(right, ignoreCase = true)
}
