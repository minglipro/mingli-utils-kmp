package com.mingliqiye.utils.time

import com.mingliqiye.utils.annotation.SwaggerSchema
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalDateTimeOffsetInfo
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.periodUntil
import kotlinx.datetime.plus
import kotlinx.datetime.previousOrSame
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * 带时区的不可变日期时间，是对 [kotlinx.datetime] 中 `Instant` / `LocalDateTime` / `TimeZone`
 * 等能力的高层封装。
 *
 * 内部同时保存「时间点」和「时区」：同一瞬间在不同时区会得到不相等的两个实例，而
 * [withZoneSameInstant] 只改变显示时区、不改变瞬间。等值判断、哈希与 [compareTo]
 * 都遵循同一口径。
 *
 * 所有加减、字段修改、起止边界都按时区规则计算，例如跨越夏令时切换时按日历日而不是
 * 固定 24 小时推进。
 */
@SwaggerSchema(
    name = "DateTime",
    description = "DateTime",
    type = "string",
    format = "date-time",
)
class DateTime private constructor(
    private val instant: Instant,
    /** 当前实例所属的时区。 */
    val zone: TimeZone,
) : Comparable<DateTime> {

    private val localDateTime: LocalDateTime = instant.toLocalDateTime(zone)

    /** 自 Unix epoch（1970-01-01T00:00:00Z）起的秒数。 */
    val epochSeconds: Long get() = instant.epochSeconds

    /** 秒内纳秒偏移，范围 0..999_999_999。 */
    val nanosecondsOfSecond: Int get() = instant.nanosecondsOfSecond

    /** 与 [epochSeconds] 等价的整数秒时间戳。 */
    val epochSecond: Long get() = epochSeconds

    /** 当前时刻在 [zone] 中生效的 UTC 偏移。 */
    val offset: UtcOffset get() = zone.offsetAt(instant)

    /** 当前时区下的公历年份。 */
    val year: Int get() = localDateTime.year

    /** 当前时区下的月份。 */
    val month: Month get() = localDateTime.month

    /** 月份数字，1..12。 */
    val monthValue: Int get() = month.number

    /** 月份数字的别名，1..12。 */
    val monthNumber: Int get() = monthValue

    /** 当前时区下的日，1..31。 */
    val dayOfMonth: Int get() = localDateTime.day

    /** [dayOfMonth] 的别名。 */
    val day: Int get() = dayOfMonth

    /** 当前时区下的 ISO 星期，周一到周日。 */
    val dayOfWeek: DayOfWeek get() = localDateTime.dayOfWeek

    /** 一年中的第几天，1..366。 */
    val dayOfYear: Int get() = localDateTime.dayOfYear

    /** 时，0..23。 */
    val hour: Int get() = localDateTime.hour

    /** 分，0..59。 */
    val minute: Int get() = localDateTime.minute

    /** 秒，0..59。 */
    val second: Int get() = localDateTime.second

    /** 秒内纳秒，0..999_999_999。 */
    val nano: Int get() = localDateTime.nanosecond

    /** [nano] 的别名。 */
    val nanosecond: Int get() = nano

    /** 取出内部时间点。 */
    fun toInstant(): Instant = instant

    /** 取出当前时区下的本地日期时间。 */
    fun toLocalDateTime(): LocalDateTime = localDateTime

    /** 取出当前时区下的本地日期。 */
    fun toLocalDate(): LocalDate = localDateTime.date

    /** 取出当前时区下的本地时间。 */
    fun toLocalTime(): LocalTime = localDateTime.time

    /** 保持瞬间不变，切换到另一个时区显示。 */
    fun withZoneSameInstant(zone: TimeZone): DateTime = DateTime(instant, zone)

    /** [withZoneSameInstant] 的别名。 */
    fun atZone(zone: TimeZone): DateTime = withZoneSameInstant(zone)

    /** 保持本地日期时间不变，换到另一个时区解释，瞬间可能改变。 */
    fun withZoneSameLocal(zone: TimeZone): DateTime {
        val targetLocal = localDateTime
        val info = zone.offsetInfoFor(targetLocal)
        val currentOffset = offset
        val resolved = if (
            info is LocalDateTimeOffsetInfo.Overlap &&
            (currentOffset == info.offsetBefore || currentOffset == info.offsetAfter)
        ) {
            targetLocal.toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE, currentOffset)
        } else {
            targetLocal.toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE)
        }
        return DateTime(resolved, zone)
    }

    /** 替换年份；目标年份中不存在该日期时（如 2 月 29 日），自动收拢到当月最后一天。 */
    fun withYear(year: Int): DateTime {
        val targetDay = minOf(localDateTime.day, daysInMonth(year, localDateTime.month.number))
        return withLocalDateTime(localDateTime.rebuild(year = year, day = targetDay))
    }

    /** 替换月份（1..12）；目标月份中不存在该日期时，自动收拢到当月最后一天。 */
    fun withMonth(month: Int): DateTime {
        require(month in 0x1..0xC) { "month 必须在 1..12 内: $month" }
        val targetDay = minOf(localDateTime.day, daysInMonth(year, month))
        return withLocalDateTime(localDateTime.rebuild(month = month, day = targetDay))
    }

    /** 替换月内日（1..31），其余字段保持不变。 */
    fun withDayOfMonth(day: Int): DateTime = withLocalDateTime(localDateTime.rebuild(day = day))

    /** 替换年内第几天（1..365/366），其余字段保持不变。 */
    fun withDayOfYear(dayOfYear: Int): DateTime {
        val maxDay = if (isLeapYearValue(year)) 0x16E else 0x16D
        require(dayOfYear in 0x1..maxDay) { "dayOfYear 超出范围 1..$maxDay: $dayOfYear" }
        val date = LocalDate(year, 0x1, 0x1).plus(dayOfYear - 0x1, DateTimeUnit.DAY)
        return withLocalDateTime(localDateTime.rebuild(year = date.year, month = date.month.number, day = date.day))
    }

    /** 替换小时（0..23），其余字段保持不变。 */
    fun withHour(hour: Int): DateTime = withLocalDateTime(localDateTime.rebuild(hour = hour))

    /** 替换分钟（0..59），其余字段保持不变。 */
    fun withMinute(minute: Int): DateTime = withLocalDateTime(localDateTime.rebuild(minute = minute))

    /** 替换秒（0..59），其余字段保持不变。 */
    fun withSecond(second: Int): DateTime = withLocalDateTime(localDateTime.rebuild(second = second))

    /** 替换纳秒（0..999_999_999），其余字段保持不变。 */
    fun withNano(nano: Int): DateTime = withLocalDateTime(localDateTime.rebuild(nanosecond = nano))

    /** 当地本地时间处于夏令时回拨重叠区间时，把偏移切换到较早的那一个；否则返回自身。 */
    fun withEarlierOffsetAtOverlap(): DateTime {
        val info = zone.offsetInfoFor(localDateTime)
        return if (info is LocalDateTimeOffsetInfo.Overlap && offset == info.offsetAfter) {
            DateTime(localDateTime.toInstant(info.offsetBefore), zone)
        } else {
            this
        }
    }

    /** 当地本地时间处于夏令时回拨重叠区间时，把偏移切换到较晚的那一个；否则返回自身。 */
    fun withLaterOffsetAtOverlap(): DateTime {
        val info = zone.offsetInfoFor(localDateTime)
        return if (info is LocalDateTimeOffsetInfo.Overlap && offset == info.offsetBefore) {
            DateTime(localDateTime.toInstant(info.offsetAfter), zone)
        } else {
            this
        }
    }

    /** 加上一个 [Duration]。 */
    fun add(duration: Duration): DateTime = DateTime(instant + duration, zone)

    /** 减去一个 [Duration]。 */
    fun sub(duration: Duration): DateTime = DateTime(instant - duration, zone)

    /** 加上一个 [Duration]。 */
    operator fun plus(duration: Duration): DateTime = add(duration)

    /** 减去一个 [Duration]。 */
    operator fun minus(duration: Duration): DateTime = sub(duration)

    /** 计算两个时间点的时长差（this - other）。 */
    operator fun minus(other: DateTime): Duration = instant - other.instant

    /** 加年（按日历和时区规则）。 */
    fun plusYears(years: Long): DateTime = DateTime(instant.plus(years, DateTimeUnit.YEAR, zone), zone)

    /** 加月（按日历和时区规则）。 */
    fun plusMonths(months: Long): DateTime = DateTime(instant.plus(months, DateTimeUnit.MONTH, zone), zone)

    /** 加周（按日历和时区规则）。 */
    fun plusWeeks(weeks: Long): DateTime = DateTime(instant.plus(weeks, DateTimeUnit.WEEK, zone), zone)

    /** 加日（按日历和时区规则）。 */
    fun plusDays(days: Long): DateTime = DateTime(instant.plus(days, DateTimeUnit.DAY, zone), zone)

    /** 加小时（按固定时长）。 */
    fun plusHours(hours: Long): DateTime = DateTime(instant.plus(hours, DateTimeUnit.HOUR), zone)

    /** 加分（按固定时长）。 */
    fun plusMinutes(minutes: Long): DateTime = DateTime(instant.plus(minutes, DateTimeUnit.MINUTE), zone)

    /** 加秒（按固定时长）。 */
    fun plusSeconds(seconds: Long): DateTime = DateTime(instant.plus(seconds, DateTimeUnit.SECOND), zone)

    /** 加纳秒（按固定时长）。 */
    fun plusNanos(nanos: Long): DateTime = DateTime(instant.plus(nanos, DateTimeUnit.NANOSECOND), zone)

    /** 减年（按日历和时区规则）。 */
    fun minusYears(years: Long): DateTime = DateTime(instant.minus(years, DateTimeUnit.YEAR, zone), zone)

    /** 减月（按日历和时区规则）。 */
    fun minusMonths(months: Long): DateTime = DateTime(instant.minus(months, DateTimeUnit.MONTH, zone), zone)

    /** 减周（按日历和时区规则）。 */
    fun minusWeeks(weeks: Long): DateTime = DateTime(instant.minus(weeks, DateTimeUnit.WEEK, zone), zone)

    /** 减日（按日历和时区规则）。 */
    fun minusDays(days: Long): DateTime = DateTime(instant.minus(days, DateTimeUnit.DAY, zone), zone)

    /** 减小时（按固定时长）。 */
    fun minusHours(hours: Long): DateTime = DateTime(instant.minus(hours, DateTimeUnit.HOUR), zone)

    /** 减分（按固定时长）。 */
    fun minusMinutes(minutes: Long): DateTime = DateTime(instant.minus(minutes, DateTimeUnit.MINUTE), zone)

    /** 减秒（按固定时长）。 */
    fun minusSeconds(seconds: Long): DateTime = DateTime(instant.minus(seconds, DateTimeUnit.SECOND), zone)

    /** 减纳秒（按固定时长）。 */
    fun minusNanos(nanos: Long): DateTime = DateTime(instant.minus(nanos, DateTimeUnit.NANOSECOND), zone)

    /** 当天第一刻，走时区规则（夏令时跳过的零点会落在当天第一个有效时刻）。 */
    fun startOfDay(): DateTime = DateTime(toLocalDate().atStartOfDayIn(zone), zone)

    /** 当天最后一刻，即 23:59:59.999999999。 */
    fun endOfDay(): DateTime = DateTime(
        localDateTimeOf(toLocalDate(), MAX_LOCAL_TIME).toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE),
        zone,
    )

    /** 当月第一天零点。 */
    fun startOfMonth(): DateTime = DateTime(LocalDate(year, monthValue, 0x1).atStartOfDayIn(zone), zone)

    /** 当月最后一刻。 */
    fun endOfMonth(): DateTime {
        val nextMonthStart = LocalDate(year, monthValue, 0x1).plus(0x1, DateTimeUnit.MONTH)
        val lastDay = nextMonthStart.minus(0x1, DateTimeUnit.DAY)
        return DateTime(
            localDateTimeOf(lastDay, MAX_LOCAL_TIME).toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE),
            zone,
        )
    }

    /** 当年第一天零点。 */
    fun startOfYear(): DateTime = DateTime(LocalDate(year, 0x1, 0x1).atStartOfDayIn(zone), zone)

    /** 当年最后一刻。 */
    fun endOfYear(): DateTime = DateTime(
        localDateTimeOf(LocalDate(year, 0xC, 0x1F), MAX_LOCAL_TIME)
            .toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE),
        zone,
    )

    /** 本周第一天零点，以周一为一周起点。 */
    fun startOfWeek(): DateTime = DateTime(toLocalDate().previousOrSame(DayOfWeek.MONDAY).atStartOfDayIn(zone), zone)

    /** 本周最后一刻，以周一为一周起点，即周日 23:59:59.999999999。 */
    fun endOfWeek(): DateTime {
        val sunday = toLocalDate().previousOrSame(DayOfWeek.MONDAY).plus(0x6, DateTimeUnit.DAY)
        return DateTime(
            localDateTimeOf(sunday, MAX_LOCAL_TIME).toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE),
            zone,
        )
    }

    /**
     * 格式化为默认格式：`yyyy-MM-dd HH:mm:ss.SSSSSSSSS`，并裁掉小数秒末尾多余的零。
     */
    fun format(): String = format(DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9.value, repcZero = true)

    /** 按枚举格式格式化，保留小数秒末尾的零。 */
    fun format(formatter: DateTimeFormatter): String = format(formatter, repcZero = false)

    /**
     * 按枚举格式格式化。
     *
     * [DateTimeFormatter.STANDARD_ISO] 会先转换到 UTC，保证末尾字面量 `Z` 的语义正确。
     *
     * @param repcZero 为 true 时裁掉小数秒末尾多余的零，全为零时连小数点一起去掉
     */
    fun format(formatter: DateTimeFormatter, repcZero: Boolean): String {
        if (formatter == DateTimeFormatter.STANDARD_ISO) {
            return formatInternal(formatter.value, repcZero, TimeZone.UTC)
        }
        return format(formatter.value, repcZero)
    }

    /** 按自定义模式格式化，保留小数秒末尾的零。 */
    fun format(formatter: String): String = format(formatter, repcZero = false)

    /**
     * 按自定义模式格式化。
     *
     * 模式中的日期/时间字段按当前时区输出；如果模式包含 `XXX` 或 `XX`，则输出当前时刻的
     * UTC 偏移。支持的模式字母见 [DateTimePattern]。
     */
    fun format(formatter: String, repcZero: Boolean): String = formatInternal(formatter, repcZero, zone)

    /** 转换为自 Unix epoch 起的毫秒时间戳。 */
    fun toEpochMilliseconds(): Long = instant.toEpochMilliseconds()

    /** [toEpochMilliseconds] 的别名。 */
    fun toMillisecondTime(): Long = toEpochMilliseconds()

    /**
     * 转换为自 Unix epoch 起的纳秒时间戳。
     *
     * 超出 [Long] 范围时抛出 [ArithmeticException]。
     */
    fun toNanoTime(): Long {
        if (
            epochSeconds > Long.MAX_VALUE / NANOS_PER_SECOND ||
            epochSeconds < Long.MIN_VALUE / NANOS_PER_SECOND
        ) {
            throw ArithmeticException("epoch 秒超出纳秒时间戳的 Long 范围")
        }
        val secondsInNanos = epochSeconds * NANOS_PER_SECOND
        if (secondsInNanos > Long.MAX_VALUE - nanosecondsOfSecond) {
            throw ArithmeticException("epoch 时间超出纳秒时间戳的 Long 范围")
        }
        return secondsInNanos + nanosecondsOfSecond
    }

    /**
     * 转换为以 100 纳秒为单位的时间戳，超出 [Long] 范围时抛出 [ArithmeticException]。
     */
    fun to100NanoTime(): Long {
        if (
            epochSeconds > Long.MAX_VALUE / TICKS_100NS_PER_SECOND ||
            epochSeconds < Long.MIN_VALUE / TICKS_100NS_PER_SECOND
        ) {
            throw ArithmeticException("epoch 秒超出 100 纳秒时间戳的 Long 范围")
        }
        val secondsInTicks = epochSeconds * TICKS_100NS_PER_SECOND
        val ticksOfSecond = nanosecondsOfSecond / NANOS_PER_100NS
        if (secondsInTicks > Long.MAX_VALUE - ticksOfSecond) {
            throw ArithmeticException("epoch 时间超出 100 纳秒时间戳的 Long 范围")
        }
        return secondsInTicks + ticksOfSecond
    }

    /** 是否晚于 [dateTime]，比较的是瞬间；[dateTime] 为 null 返回 false。 */
    fun isAfter(dateTime: DateTime?): Boolean = dateTime != null && instant > dateTime.instant

    /** 是否早于 [dateTime]，比较的是瞬间；[dateTime] 为 null 返回 false。 */
    fun isBefore(dateTime: DateTime?): Boolean = dateTime != null && instant < dateTime.instant

    /** 判断是否与另一个时间在同一时区的同一天。 */
    fun isSameDay(other: DateTime): Boolean = toLocalDate() == other.toLocalDate()

    /** 判断是否与另一个时间在同年同月。 */
    fun isSameMonth(other: DateTime): Boolean = year == other.year && month == other.month

    /** 判断是否与另一个时间在同年。 */
    fun isSameYear(other: DateTime): Boolean = year == other.year

    /** 判断是否与另一个时间使用同一时区。 */
    fun isSameZone(other: DateTime): Boolean = zone == other.zone

    /** 是否是当前时区下的今天。 */
    fun isToday(): Boolean = toLocalDate() == Clock.System.now().toLocalDateTime(zone).date

    /** 是否是周六或周日。 */
    fun isWeekend(): Boolean = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

    /** 所在年份是否闰年。 */
    fun isLeapYear(): Boolean = isLeapYearValue(year)

    /** 计算到另一个时间相隔的自然日数（按各自时区的本地日期比较）。 */
    fun daysUntil(other: DateTime): Long = other.toLocalDate().toEpochDays() - toLocalDate().toEpochDays()

    /** 计算到另一个时间的精确时长差（other - this）。 */
    fun durationUntil(other: DateTime): Duration = other.instant - instant

    /** 计算到另一个时间的日历间隔（按各自时区的本地日期比较）。 */
    fun periodUntil(other: DateTime): DatePeriod = toLocalDate().periodUntil(other.toLocalDate())

    /** 取两个时间中较晚的一个。 */
    fun coerceAtLeast(minimum: DateTime): DateTime = if (compareTo(minimum) < 0x0) minimum else this

    /** 取两个时间中较早的一个。 */
    fun coerceAtMost(maximum: DateTime): DateTime = if (compareTo(maximum) > 0x0) maximum else this

    /** 校验当前时间落在闭区间 [minimum, maximum] 内，返回自身，否则抛出 [IllegalArgumentException]。 */
    fun coerceIn(minimum: DateTime, maximum: DateTime): DateTime {
        require(compareTo(minimum) >= 0x0) { "minimum 大于当前时间" }
        require(compareTo(maximum) <= 0x0) { "maximum 小于当前时间" }
        return this
    }

    override fun compareTo(other: DateTime): Int {
        val instantComparison = instant.compareTo(other.instant)
        if (instantComparison != 0x0) return instantComparison
        return zone.id.compareTo(other.zone.id)
    }

    override fun equals(other: Any?): Boolean =
        other is DateTime && instant == other.instant && zone.id == other.zone.id

    override fun hashCode(): Int = 0x1F * instant.hashCode() + zone.id.hashCode()

    /** 调试用字符串，需要对外输出请使用 [format]。 */
    override fun toString(): String = "DateTime(time=${format()},zoneId=${zone.id},zoneOffset=$offset)"

    private fun withLocalDateTime(value: LocalDateTime): DateTime {
        val info = zone.offsetInfoFor(value)
        val currentOffset = offset
        val resolved = if (
            info is LocalDateTimeOffsetInfo.Overlap &&
            (currentOffset == info.offsetBefore || currentOffset == info.offsetAfter)
        ) {
            value.toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE, currentOffset)
        } else {
            value.toInstant(zone, TransitionHandler.USE_OFFSET_BEFORE)
        }
        return DateTime(resolved, zone)
    }

    private fun formatInternal(pattern: String, repcZero: Boolean, formatZone: TimeZone): String {
        val compiled = DateTimePattern.compile(pattern)
        val local = instant.toLocalDateTime(formatZone)
        val currentOffset = if (compiled.hasOffset) formatZone.offsetAt(instant) else null
        return compiled.format(local, currentOffset, repcZero)
    }

    companion object {
        /** 当前系统的默认时区，每次访问实时读取。 */
        val systemDefaultZone: TimeZone get() = TimeZoneContext.System.currentTimeZone()

        /** [systemDefaultZone] 的别名。 */
        val systemDefaultZoneId: TimeZone get() = systemDefaultZone

        /** 读取当前时间。 */
        fun now(zone: TimeZone = systemDefaultZone): DateTime = DateTime(Clock.System.now(), zone)

        /** 当前时区下的今天零点。 */
        fun today(zone: TimeZone = systemDefaultZone): DateTime =
            DateTime(Clock.System.now().toLocalDateTime(zone).date.atStartOfDayIn(zone), zone)

        /** 从本地日期时间创建，按 [zoneId] 解释为时间点。 */
        fun of(localDateTime: LocalDateTime, zoneId: TimeZone = systemDefaultZone): DateTime =
            DateTime(localDateTime.toInstant(zoneId, TransitionHandler.USE_OFFSET_BEFORE), zoneId)

        /** 从时间点创建，并指定所属时区。 */
        fun of(instant: Instant, zoneId: TimeZone = systemDefaultZone): DateTime = DateTime(instant, zoneId)

        /** [of] 的别名，包装一个标准库时间点。 */
        fun ofInstant(instant: Instant, zone: TimeZone = systemDefaultZone): DateTime = DateTime(instant, zone)

        /** 从本地日期创建，取当天第一刻。 */
        fun of(localDate: LocalDate, zone: TimeZone = systemDefaultZone): DateTime =
            DateTime(localDate.atStartOfDayIn(zone), zone)

        /** 从本地日期与本地时间创建。 */
        fun of(localDate: LocalDate, localTime: LocalTime, zone: TimeZone = systemDefaultZone): DateTime =
            of(LocalDateTime(localDate, localTime), zone)

        /** 按年月日时分秒纳秒创建，字段范围非法时抛出 [IllegalArgumentException]。 */
        fun ofTime(
            year: Int,
            month: Int,
            day: Int,
            hour: Int = 0x0,
            minute: Int = 0x0,
            second: Int = 0x0,
            nano: Int = 0x0,
            zone: TimeZone = systemDefaultZone,
        ): DateTime = of(
            LocalDateTime(
                year = year,
                month = month,
                day = day,
                hour = hour,
                minute = minute,
                second = second,
                nanosecond = nano,
            ),
            zone,
        )

        /** 从 Unix epoch 秒数与纳秒调整量创建。 */
        fun ofEpochSecond(
            epochSeconds: Long,
            nanosecondAdjustment: Int = 0x0,
            zone: TimeZone = systemDefaultZone,
        ): DateTime = DateTime(Instant.fromEpochSeconds(epochSeconds, nanosecondAdjustment), zone)

        /** 从 Unix epoch 秒数创建，并指定时区。 */
        fun ofEpochSecond(epochSecond: Long, zone: TimeZone): DateTime =
            DateTime(Instant.fromEpochSeconds(epochSecond), zone)

        /** 从 Unix epoch 秒数与纳秒偏移创建（纳秒为 [Long] 调整量）。 */
        fun of(seconds: Long, nanos: Long = 0x0L, zoneId: TimeZone = systemDefaultZone): DateTime =
            DateTime(Instant.fromEpochSeconds(seconds, nanos), zoneId)

        /** 从 Unix epoch 毫秒数创建。 */
        fun ofEpochMilliseconds(epochMilliseconds: Long, zone: TimeZone = systemDefaultZone): DateTime =
            DateTime(Instant.fromEpochMilliseconds(epochMilliseconds), zone)

        /** [ofEpochMilliseconds] 的别名。 */
        fun ofEpochMilli(epochMilli: Long, zone: TimeZone = systemDefaultZone): DateTime =
            ofEpochMilliseconds(epochMilli, zone)

        /**
         * 解析 ISO-8601 带偏移的时间字符串，例如 `2022-02-22T19:22:22.123456789+08:00`。
         *
         * 解析结果的时区为输入偏移对应的固定偏移时区；零偏移时统一为 [TimeZone.UTC]。
         */
        fun parse(text: String): DateTime {
            val components = DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET.parse(text)
            val parsedOffset = components.toUtcOffset()
            return DateTime(components.toInstantUsingOffset(), zoneFromOffset(parsedOffset))
        }

        /**
         * 按 [DateTimeFormatter] 枚举解析。
         *
         * [DateTimeFormatter.STANDARD_ISO] 末尾字面量 `Z` 固定按 UTC 处理，此时忽略 [zoneId]。
         *
         * @param fillZero 是否按模式长度补零（枚举重载默认 false，字符串模式重载默认 true）
         */
        fun parse(
            timestr: String,
            formatter: DateTimeFormatter,
            fillZero: Boolean = false,
            zoneId: TimeZone = systemDefaultZone,
        ): DateTime = parseWithPattern(
            text = timestr,
            pattern = formatter.value,
            fillZero = fillZero,
            zoneId = zoneId,
            standardIso = formatter == DateTimeFormatter.STANDARD_ISO,
        )

        /**
         * 按自定义模式解析，字段非法（如 2 月 30 日、24 时）时直接抛出 [IllegalArgumentException]，
         * 不做宽松修正。
         */
        fun parse(
            timestr: String,
            formatter: String,
            fillZero: Boolean = true,
            zoneId: TimeZone = systemDefaultZone,
        ): DateTime = parseWithPattern(
            text = timestr,
            pattern = formatter,
            fillZero = fillZero,
            zoneId = zoneId,
            standardIso = false,
        )

        private fun parseWithPattern(
            text: String,
            pattern: String,
            fillZero: Boolean,
            zoneId: TimeZone,
            standardIso: Boolean,
        ): DateTime {
            val compiled = DateTimePattern.compile(pattern)
            val effectiveZone = if (standardIso) TimeZone.UTC else zoneId
            val strictText = when {
                !fillZero -> text
                standardIso -> fillZeroForStandardIso(text, pattern)
                compiled.hasUnpaddedField -> text
                else -> fillZeroByLength(text, compiled.length, compiled.hasOffset)
            }
            return try {
                resolveComponents(compiled.parseFixed(strictText), compiled, effectiveZone)
            } catch (error: IllegalArgumentException) {
                if (fillZero && compiled.hasFraction && (compiled.hasOffset || compiled.hasUnpaddedField)) {
                    val lenient = compiled.parseLenient(text)
                    if (lenient != null) {
                        resolveComponents(lenient, compiled, effectiveZone)
                    } else {
                        throw error
                    }
                } else {
                    throw error
                }
            }
        }

        private fun resolveComponents(
            components: DateTimeComponents,
            pattern: DateTimePattern,
            zoneId: TimeZone,
        ): DateTime {
            val parsedYear = components.year
            val parsedMonth = components.monthNumber
            val parsedDay = components.day
            if (parsedYear == null || parsedMonth == null || parsedDay == null) {
                throw IllegalArgumentException("格式模板不包含日期字段")
            }
            val date = LocalDate(year = parsedYear, month = parsedMonth, day = parsedDay)
            val time = LocalTime(
                hour = components.hour ?: 0x0,
                minute = components.minute ?: 0x0,
                second = components.second ?: 0x0,
                nanosecond = components.nanosecond ?: 0x0,
            )
            val local = LocalDateTime(date, time)
            return if (pattern.hasOffset) {
                val parsedOffset = components.toUtcOffset()
                DateTime(local.toInstant(parsedOffset), zoneFromOffset(parsedOffset))
            } else {
                DateTime(local.toInstant(zoneId, TransitionHandler.USE_OFFSET_BEFORE), zoneId)
            }
        }
    }
}

private const val NANOS_PER_SECOND = 0x3B9ACA00L
private const val TICKS_100NS_PER_SECOND = 0x989680L
private const val NANOS_PER_100NS = 0x64L
private const val FILL_ZERO_DATE_TIME_LENGTH = 0x13

private val MAX_LOCAL_TIME: LocalTime = LocalTime(0x17, 0x3B, 0x3B, 0x3B9AC9FF)

private fun localDateTimeOf(date: LocalDate, time: LocalTime): LocalDateTime = LocalDateTime(date, time)

private fun zoneFromOffset(offset: UtcOffset): TimeZone =
    if (offset == UtcOffset.ZERO) TimeZone.UTC else offset.asTimeZone()

private fun isLeapYearValue(year: Int): Boolean = year % 0x4 == 0x0 && (year % 0x64 != 0x0 || year % 0x190 == 0x0)

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    0x2 -> if (isLeapYearValue(year)) 0x1D else 0x1C
    0x4, 0x6, 0x9, 0xB -> 0x1E
    in 0x1..0xC -> 0x1F
    else -> throw IllegalArgumentException("month 必须在 1..12 内: $month")
}

private fun LocalDateTime.rebuild(
    year: Int = this.year,
    month: Int = this.month.number,
    day: Int = this.day,
    hour: Int = this.hour,
    minute: Int = this.minute,
    second: Int = this.second,
    nanosecond: Int = this.nanosecond,
): LocalDateTime = LocalDateTime(
    year = year,
    month = month,
    day = day,
    hour = hour,
    minute = minute,
    second = second,
    nanosecond = nanosecond,
)

private fun fillZeroByLength(text: String, patternLength: Int, hasOffset: Boolean): String {
    if (text.length == patternLength) return text
    if (hasOffset) return text
    require(text.length < patternLength) {
        "文本长度 ${text.length} 超过模板长度 $patternLength: '$text'"
    }
    var result = text
    if (result.length == FILL_ZERO_DATE_TIME_LENGTH) result += "."
    require(result.length <= patternLength) {
        "无法按模板长度 $patternLength 补零: '$text'"
    }
    return result.padEnd(patternLength, '0')
}

private fun fillZeroForStandardIso(text: String, pattern: String): String {
    if (!text.endsWith("Z")) {
        return fillZeroByLength(text, pattern.replace("'", "").length, hasOffset = false)
    }
    val bodyPatternLength = pattern.removeSuffix("'Z'").replace("'", "").length
    return fillZeroByLength(text.dropLast(0x1), bodyPatternLength, hasOffset = false) + "Z"
}
