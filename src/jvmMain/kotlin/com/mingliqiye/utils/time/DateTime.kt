@file:JvmName("DateTimeJvmKt")

package com.mingliqiye.utils.time

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toJavaZoneOffset
import kotlinx.datetime.toKotlinLocalDateTime
import kotlinx.datetime.toKotlinTimeZone
import java.sql.Timestamp
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import java.time.Instant as JInstant
import java.time.LocalDateTime as JLocalDateTime
import java.time.OffsetDateTime as JOffsetDateTime
import java.util.Date as JDate

fun DateTime.toJavaLocalDateTime(): JLocalDateTime = toLocalDateTime().toJavaLocalDateTime()

fun DateTime.toJavaOffsetDateTime(): JOffsetDateTime = toJavaLocalDateTime().atOffset(offset.toJavaZoneOffset())

fun DateTime.toJavaInstant(): JInstant = toInstant().toJavaInstant()

fun DateTime.toJavaDate(): JDate = JDate.from(toJavaInstant())

fun JLocalDateTime.toDateTime(zone: TimeZone = DateTime.systemDefaultZone): DateTime =
    DateTime.of(toKotlinLocalDateTime(), zone)

fun JOffsetDateTime.toDateTime(): DateTime =
    DateTime.of(toLocalDateTime().toKotlinLocalDateTime(), offset.toKotlinTimeZone())

fun JInstant.toDateTime(zone: TimeZone = DateTime.systemDefaultZone): DateTime = DateTime.of(toKotlinInstant(), zone)

fun JDate.toDateTime(zone: TimeZone = DateTime.systemDefaultZone): DateTime = toInstant().toDateTime(zone)

/**
 * 转换为 JDBC 的 [Timestamp]，可直接写入数据库的 `TIMESTAMP` 字段。
 *
 * @return 对应的 [Timestamp]
 */
fun DateTime.toSqlTimestamp(): Timestamp = Timestamp.from(toJavaInstant())
