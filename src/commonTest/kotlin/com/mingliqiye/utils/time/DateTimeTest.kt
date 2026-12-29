package com.mingliqiye.utils.time

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

class DateTimeTest {

    private val utc: TimeZone = TimeZone.UTC
    private val shanghai: TimeZone = TimeZoneContext.System.get("Asia/Shanghai")
    private val newYork: TimeZone = TimeZoneContext.System.get("America/New_York")

    private val base: DateTime = DateTime.of(local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0), shanghai)

    private fun local(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 0x0,
        minute: Int = 0x0,
        second: Int = 0x0,
        nanosecond: Int = 0x0,
    ): LocalDateTime = LocalDateTime(
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        second = second,
        nanosecond = nanosecond,
    )

    @Test
    fun nowFactory() {
        val before = Clock.System.now()
        val now = DateTime.now(shanghai)
        val after = Clock.System.now()
        assertTrue(now.toInstant() >= before)
        assertTrue(now.toInstant() <= after)
        assertEquals(shanghai, now.zone)
    }

    @Test
    fun epochFactories() {
        val epoch = DateTime.ofEpochMilli(0x0L, utc)
        assertEquals(local(0x7B2, 0x1, 0x1), epoch.toLocalDateTime())
        assertEquals(epoch, DateTime.ofEpochSecond(0x0L, 0x0, utc))
        assertEquals(epoch, DateTime.ofEpochSecond(0x0L, utc))
        assertEquals(epoch, DateTime.of(0x0L, 0x0L, utc))
        assertEquals(epoch, DateTime.ofInstant(kotlin.time.Instant.fromEpochSeconds(0x0L), utc))
        assertEquals(utc, epoch.zone)
        assertEquals(0x0, epoch.offset.totalSeconds)
    }

    @Test
    fun factories() {
        assertEquals(base, DateTime.ofTime(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0, shanghai))
        val date = LocalDate(0x7EA, 0xC, 0x4)
        assertEquals(DateTime.of(local(0x7EA, 0xC, 0x4), shanghai), DateTime.of(date, shanghai))
        assertEquals(base, DateTime.of(date, LocalTime(0xA, 0x1E, 0x2D, 0x754D4C0), shanghai))
        assertEquals(DateTime.of(local(0x7B2, 0x1, 0x1), utc), DateTime.of(LocalDate(0x7B2, 0x1, 0x1), utc))
        val today = DateTime.today(shanghai)
        assertEquals(Clock.System.now().toLocalDateTime(shanghai).date, today.toLocalDate())
        assertEquals(0x0, today.hour)
        assertEquals(0x0, today.minute)
        assertEquals(0x0, today.second)
        assertEquals(0x0, today.nano)
    }

    @Test
    fun conversionsAndFields() {
        assertEquals(kotlin.time.Instant.parse("2026-12-04T02:30:45.123Z"), base.toInstant())
        assertEquals(LocalDate(0x7EA, 0xC, 0x4), base.toLocalDate())
        assertEquals(LocalTime(0xA, 0x1E, 0x2D, 0x754D4C0), base.toLocalTime())
        assertEquals(local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0), base.toLocalDateTime())
        assertEquals(UtcOffset(hours = 0x8), base.offset)
        assertEquals(0x7EA, base.year)
        assertEquals(Month.DECEMBER, base.month)
        assertEquals(0xC, base.monthValue)
        assertEquals(0xC, base.monthNumber)
        assertEquals(0x4, base.dayOfMonth)
        assertEquals(0x4, base.day)
        assertEquals(0x152, base.dayOfYear)
        assertEquals(DayOfWeek.FRIDAY, base.dayOfWeek)
        assertEquals(0xA, base.hour)
        assertEquals(0x1E, base.minute)
        assertEquals(0x2D, base.second)
        assertEquals(0x754D4C0, base.nano)
        assertEquals(0x754D4C0, base.nanosecond)
        assertEquals(kotlin.time.Instant.parse("2026-12-04T02:30:45.123Z").epochSeconds, base.epochSeconds)
        assertEquals(0x754D4C0, base.nanosecondsOfSecond)
        assertEquals(base.epochSeconds, base.epochSecond)
    }

    @Test
    fun withFields() {
        assertEquals(0x7E9, base.withYear(0x7E9).year)
        assertEquals(Month.JANUARY, base.withMonth(0x1).month)
        assertEquals(0xF, base.withDayOfMonth(0xF).dayOfMonth)
        assertEquals(0x1, base.withDayOfYear(0x1).dayOfYear)
        assertEquals(0x1F, base.withYear(0x7E8).withDayOfYear(0x16E).dayOfMonth)
        assertEquals(0x0, base.withHour(0x0).hour)
        assertEquals(0x0, base.withMinute(0x0).minute)
        assertEquals(0x0, base.withSecond(0x0).second)
        assertEquals(0x0, base.withNano(0x0).nano)

        val leapDay = DateTime.ofTime(0x7E8, 0x2, 0x1D, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7E9, 0x2, 0x1C, 0xA, 0x0), leapDay.withYear(0x7E9).toLocalDateTime())
        val jan31 = DateTime.ofTime(0x7EA, 0x1, 0x1F, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7EA, 0x2, 0x1C, 0xA, 0x0), jan31.withMonth(0x2).toLocalDateTime())
        assertFailsWith<IllegalArgumentException> { jan31.withMonth(0xD) }
    }

    @Test
    fun arithmetic() {
        assertEquals(0x5, base.plusDays(0x1).dayOfMonth)
        assertEquals(0x3, base.minusDays(0x1).dayOfMonth)
        assertEquals(0xB, base.plusWeeks(0x1).dayOfMonth)
        assertEquals(local(0x7EB, 0x1, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0), base.plusMonths(0x1).toLocalDateTime())
        assertEquals(0x7EB, base.plusYears(0x1).year)
        assertEquals(0xC, base.plusHours(0x2).hour)
        assertEquals(
            local(0x7EA, 0xC, 0x5, 0x0, 0x1E, 0x2D, 0x754D4C0),
            base.plusHours(0xE).toLocalDateTime(),
        )
        assertEquals(0xB, base.plusMinutes(0x1E).hour)
        assertEquals(0x2E, base.plusSeconds(0x1).second)
        assertEquals(0x754D4C1, base.plusNanos(0x1).nano)
        assertEquals(0xB, base.minusMonths(0x1).monthValue)
        assertEquals(0x7E9, base.minusYears(0x1).year)
        assertEquals(0x9, base.minusHours(0x1).hour)
        assertEquals(0xA, base.minusMinutes(0x1E).hour)
        assertEquals(0x2C, base.minusSeconds(0x1).second)
        assertEquals(0x754D4BF, base.minusNanos(0x1).nano)
        assertEquals(base.plusHours(0x1), base + (0x1).hours)
        assertEquals(base.minusHours(0x1), base - (0x1).hours)
        assertEquals((0x1).hours, base.plusHours(0x1) - base)
    }

    @Test
    fun zoneConversions() {
        val sameInstant = base.withZoneSameInstant(newYork)
        assertEquals(base.toInstant(), sameInstant.toInstant())
        assertEquals(local(0x7EA, 0xC, 0x3, 0x15, 0x1E, 0x2D, 0x754D4C0), sameInstant.toLocalDateTime())
        assertEquals(sameInstant, base.atZone(newYork))

        val sameLocal = base.withZoneSameLocal(newYork)
        assertEquals(base.toLocalDateTime(), sameLocal.toLocalDateTime())
        assertEquals((0xD).hours, sameLocal.toInstant() - base.toInstant())
    }

    @Test
    fun dstOverlapKeepsPreferredOffset() {
        val earlier = DateTime.of(local(0x7EA, 0xB, 0x1, 0x1, 0x1E), newYork)
        assertEquals(UtcOffset(hours = -0x4), earlier.offset)
        val later = earlier.withLaterOffsetAtOverlap()
        assertEquals(UtcOffset(hours = -0x5), later.offset)
        assertEquals(earlier.toLocalDateTime(), later.toLocalDateTime())
        assertEquals(later, later.withZoneSameLocal(newYork))
        assertEquals(later, later.withMinute(0x1E))
        assertEquals(earlier, later.withEarlierOffsetAtOverlap())

        val moved = DateTime.ofTime(0x7EA, 0xB, 0x1, 0x2, 0x1E, 0x0, 0x0, newYork).withHour(0x1)
        assertEquals(later, moved)
        assertEquals(0x1, moved.hour)
        assertEquals(0x1E, moved.minute)
    }

    @Test
    fun formatting() {
        assertEquals("2026-12-04 10:30:45.123", base.format())
        assertEquals("2026-12-04 10:30:45.123000000", base.format(DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9))
        assertEquals("2026-12-04 10:30:45", base.format(DateTimeFormatter.STANDARD_DATETIME))
        assertEquals("2026-12-04", base.format("yyyy-MM-dd"))
        assertEquals("2026/12/04 10:30", base.format("yyyy/MM/dd HH:mm"))
        assertEquals("2026-12-04 10:30:45.123", base.format("yyyy-MM-dd HH:mm:ss.SSSSSSSSS", true))
        assertEquals("2026-12-04 10:30:45.123000000", base.format("yyyy-MM-dd HH:mm:ss.SSSSSSSSS", false))
        assertEquals("2026-12-04 10:30:45.123", base.format(DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9, true))
        assertEquals("2026-12-04 10:30:45+08:00", base.format("yyyy-MM-dd HH:mm:ssXXX"))
        assertEquals("2026-12-04 10:30:45.123+08:00", base.format("yyyy-MM-dd HH:mm:ss.SSSXXX", true))
        assertEquals("2026-12-04", base.format(DateTimeFormatter.STANDARD_DATE))
        assertEquals("20261204103045", base.format(DateTimeFormatter.COMPACT_DATETIME))
        assertEquals("2026-12-04T10:30:45.123000", base.format(DateTimeFormatter.ISO8601))
        assertEquals("2026-12-04 10:30:45.123", base.format(DateTimeFormatter.STANDARD_DATETIME_MILLISECOND3))
        assertEquals("", base.format(DateTimeFormatter.NONE))
        assertEquals("20261204103045123", base.format("yyyyMMddHHmmssSSS"))
        assertEquals("20261204103045123", base.format("yyyyMMddHHmmssSSS", true))
        assertEquals("103045123", base.format("HHmmssSSS", true))
        assertEquals("20261204103045123+0800", base.format("yyyyMMddHHmmssSSSXX"))
        assertEquals("2026年12月04日 10:30:45", base.format("yyyy年MM月dd日 HH:mm:ss"))
        assertEquals("2026-12-04 O'K 10:30:45", base.format("yyyy-MM-dd 'O''K' HH:mm:ss"))
        assertEquals(0x18, DateTimeFormatter.STANDARD_ISO.getLen())
        assertEquals(0x13, DateTimeFormatter.STANDARD_DATETIME.getLen())
    }

    @Test
    fun formattingTrimsAndZones() {
        val zeroNano = base.withNano(0x0)
        assertEquals("2026-12-04T10:30:45+08:00", zeroNano.format("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", true))
        assertEquals(
            "2026-12-04T02:30:45Z",
            zeroNano.withZoneSameInstant(utc).format("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", true),
        )
        assertEquals(
            "2026-12-04T02:30:45.123Z",
            base.withZoneSameInstant(utc).format("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"),
        )
        assertEquals("2026-12-04 10:30:45.5", base.withNano(0x1DCD6500).format("yyyy-MM-dd HH:mm:ss.SSS", true))
        assertEquals("2026-12-04 10:30:45.001", base.withNano(0xF4240).format("yyyy-MM-dd HH:mm:ss.SSS", true))
        assertEquals("2026-12-04 10:30:45", base.withNano(0x0).format())
        assertEquals("2026-12-04 10:30:45+0800", base.format("yyyy-MM-dd HH:mm:ssXX"))
        assertEquals("2026-12-04 10:30:45", base.withNano(0x1).format("yyyy-MM-dd HH:mm:ss.SSS", true))
        assertEquals("2026-12-04 10:30:45.000", base.withNano(0x1).format("yyyy-MM-dd HH:mm:ss.SSS", false))
        val baseUtcWholeSecond = base.withNano(0x0).withZoneSameInstant(utc)
        assertEquals("2026-12-04 02:30:45Z", baseUtcWholeSecond.format("yyyy-MM-dd HH:mm:ssXX"))
        assertEquals("2026-12-04 02:30:45Z", baseUtcWholeSecond.format("yyyy-MM-dd HH:mm:ssXXX"))
    }

    @Test
    fun standardIsoUsesUtc() {
        assertEquals("2026-12-04T02:30:45.123Z", base.format(DateTimeFormatter.STANDARD_ISO))
        val parsed = DateTime.parse("2026-12-04T02:30:45.123Z", DateTimeFormatter.STANDARD_ISO, zoneId = shanghai)
        assertEquals(base.toInstant(), parsed.toInstant())
        assertEquals(utc, parsed.zone)
        assertEquals(0x0, parsed.offset.totalSeconds)
        val parsedWithoutFraction = DateTime.parse(
            "2026-12-04T02:30:45Z",
            DateTimeFormatter.STANDARD_ISO,
            fillZero = true,
        )
        assertEquals(base.withNano(0x0).toInstant(), parsedWithoutFraction.toInstant())
        assertEquals("2026-12-04T02:30:45Z", base.withNano(0x0).format(DateTimeFormatter.STANDARD_ISO, true))
    }

    @Test
    fun parsing() {
        assertEquals(
            base,
            DateTime.parse("2026-12-04 10:30:45.123", "yyyy-MM-dd HH:mm:ss.SSS", zoneId = shanghai),
        )
        assertEquals(
            base.withNano(0x0),
            DateTime.parse("2026-12-04 10:30:45", "yyyy-MM-dd HH:mm:ss.SSSSSSSSS", zoneId = shanghai),
        )
        assertEquals(
            base.withNano(0x0),
            DateTime.parse("2026-12-04 10:30:45", DateTimeFormatter.STANDARD_DATETIME, zoneId = shanghai),
        )
        assertEquals(
            base.withNano(0x0),
            DateTime.parse(
                "2026-12-04 10:30:45",
                DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9,
                fillZero = true,
                zoneId = shanghai,
            ),
        )
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x4), shanghai),
            DateTime.parse("2026-12-04", DateTimeFormatter.STANDARD_DATE, zoneId = shanghai),
        )

        val parsedDefaultIso = DateTime.parse("2026-12-04T10:30:45.123+08:00")
        assertEquals(base.toInstant(), parsedDefaultIso.toInstant())
        assertEquals(UtcOffset(hours = 0x8), parsedDefaultIso.offset)
        assertEquals(base.toInstant(), DateTime.parse("2026-12-04T02:30:45.123Z").toInstant())
        assertEquals(utc, DateTime.parse("2026-12-04T02:30:45.123Z").zone)

        assertEquals(base, DateTime.parse("20261204103045123", "yyyyMMddHHmmssSSS", zoneId = shanghai))
        val compactOffset = DateTime.parse("20261204103045123+0800", "yyyyMMddHHmmssSSSXX", zoneId = utc)
        assertEquals(base.toInstant(), compactOffset.toInstant())
        assertEquals("+08:00", compactOffset.zone.id)

        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D), utc),
            DateTime.parse("2026-12-4 10:30:45", "yyyy-M-d H:m:s", zoneId = utc),
        )

        val parsedXXZero = DateTime.parse("2026-12-04 02:30:45Z", "yyyy-MM-dd HH:mm:ssXX", zoneId = shanghai)
        assertEquals(base.withNano(0x0).toInstant(), parsedXXZero.toInstant())
        assertEquals(utc, parsedXXZero.zone)
    }

    @Test
    fun parsingHonorsOffsets() {
        val parsed = DateTime.parse(
            "2026-12-04 10:30:45.123+08:00",
            "yyyy-MM-dd HH:mm:ss.SSSXXX",
            zoneId = utc,
        )
        assertEquals(base.toInstant(), parsed.toInstant())
        assertEquals(UtcOffset(hours = 0x8), parsed.offset)
        assertEquals("+08:00", parsed.zone.id)

        val parsedUtc = DateTime.parse(
            "2026-12-04 02:30:45.123Z",
            "yyyy-MM-dd HH:mm:ss.SSSXXX",
            zoneId = shanghai,
        )
        assertEquals(base.toInstant(), parsedUtc.toInstant())
        assertEquals(utc, parsedUtc.zone)

        val parsedBasicOffset = DateTime.parse(
            "2026-12-04 10:30:45+0800",
            "yyyy-MM-dd HH:mm:ssXX",
            zoneId = utc,
        )
        assertEquals(base.withNano(0x0).toInstant(), parsedBasicOffset.toInstant())
        assertEquals("+08:00", parsedBasicOffset.zone.id)

        val trimmedFraction = DateTime.parse(
            "2026-12-04T10:30:45.5+08:00",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            zoneId = shanghai,
        )
        assertEquals(base.withNano(0x1DCD6500).toInstant(), trimmedFraction.toInstant())

        val withoutFraction = DateTime.parse(
            "2026-12-04T10:30:45+08:00",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            zoneId = shanghai,
        )
        assertEquals(base.withNano(0x0).toInstant(), withoutFraction.toInstant())
    }

    @Test
    fun parseRejectsInvalidInput() {
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("abc", "yyyy-MM-dd", zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45.123456", "yyyy-MM-dd HH:mm:ss", zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45", DateTimeFormatter.STANDARD_DATETIME_MILLISECOND3, zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("10:30:45", "HH:mm:ss", zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45", "yyyy-MM-dd HH:mm:ss z", zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> { DateTime.parse("not-a-date") }
    }

    @Test
    fun toStringTest() {
        assertEquals(
            "DateTime(time=2026-12-04 10:30:45.123,zoneId=Asia/Shanghai,zoneOffset=+08:00)",
            base.toString(),
        )
    }

    @Test
    fun equalityAndComparison() {
        val same = DateTime.of(local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0), shanghai)
        assertEquals(base, same)
        assertEquals(base.hashCode(), same.hashCode())
        assertNotEquals(base, base.withZoneSameInstant(newYork))
        assertNotEquals(base, base.plusNanos(0x1))
        assertEquals(0x0, base.compareTo(same))
        assertTrue(base < base.plusNanos(0x1))
        assertTrue(base.plusDays(0x1) > base)
        assertTrue(base.plusDays(0x1).compareTo(base) > 0x0)
    }

    @Test
    fun beforeAndAfter() {
        assertTrue(base.plusDays(0x1).isAfter(base))
        assertTrue(base.isBefore(base.plusDays(0x1)))
        assertFalse(base.isAfter(base))
        assertFalse(base.isBefore(base))
        assertFalse(base.isAfter(null))
        assertFalse(base.isBefore(null))
    }

    @Test
    fun coerce() {
        val early = base.minusDays(0xA)
        val late = base.plusDays(0xA)
        assertEquals(base, early.coerceAtLeast(base))
        assertEquals(late, late.coerceAtLeast(base))
        assertEquals(base, late.coerceAtMost(base))
        assertEquals(base, base.coerceIn(early, late))
        assertFailsWith<IllegalArgumentException> { base.coerceIn(late, late.plusDays(0x1)) }
        assertFailsWith<IllegalArgumentException> { base.coerceIn(early.minusDays(0x1), early) }
    }

    @Test
    fun sameness() {
        assertTrue(base.isSameDay(base.withHour(0x0)))
        assertFalse(base.isSameDay(base.plusDays(0x1)))
        assertTrue(base.isSameMonth(base.withDayOfMonth(0x1)))
        assertFalse(base.isSameMonth(base.plusMonths(0x1)))
        assertTrue(base.isSameYear(base.minusMonths(0x1)))
        assertFalse(base.isSameYear(base.plusYears(0x1)))
        assertTrue(base.isSameZone(base.withZoneSameLocal(newYork).withZoneSameLocal(shanghai)))
        assertFalse(base.isSameZone(base.withZoneSameInstant(newYork)))
    }

    @Test
    fun calendarFlags() {
        assertFalse(base.isWeekend())
        assertTrue(base.plusDays(0x1).isWeekend())
        assertFalse(base.isLeapYear())
        assertTrue(base.withYear(0x7E8).isLeapYear())
        assertTrue(DateTime.now(shanghai).isToday())
        assertFalse(DateTime.now(shanghai).plusDays(0x1).isToday())
    }

    @Test
    fun intervals() {
        assertEquals(0x3L, base.daysUntil(base.plusDays(0x3)))
        assertEquals(0x1L, base.withHour(0x17).daysUntil(base.withHour(0x17).plusDays(0x1)))
        assertEquals((0x2).hours, base.durationUntil(base.plusHours(0x2)))
        assertEquals((0x2).hours, base.plusHours(0x2) - base)
    }

    @Test
    fun timestampAccessors() {
        val instant = base.toInstant()
        assertEquals(instant.toEpochMilliseconds(), base.toEpochMilliseconds())
        assertEquals(instant.toEpochMilliseconds(), base.toMillisecondTime())
        assertEquals(instant.epochSeconds * 0x3B9ACA00L + instant.nanosecondsOfSecond, base.toNanoTime())
        assertEquals(
            instant.epochSeconds * 0x989680L + instant.nanosecondsOfSecond / 0x64L,
            base.to100NanoTime(),
        )
        assertEquals(instant.epochSeconds, base.epochSecond)
    }

    @Test
    fun timestampOverflow() {
        assertFailsWith<ArithmeticException> {
            DateTime.ofEpochSecond(0x2540BE400L).toNanoTime()
        }
        assertFailsWith<ArithmeticException> {
            DateTime.ofEpochSecond(0xE8D4A51000L).to100NanoTime()
        }
    }

    @Test
    fun boundaries() {
        assertEquals(DateTime.of(local(0x7EA, 0xC, 0x4, 0x0, 0x0), shanghai), base.startOfDay())
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x4, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), shanghai),
            base.endOfDay(),
        )
        assertEquals(DateTime.of(local(0x7EA, 0xC, 0x1, 0x0, 0x0), shanghai), base.startOfMonth())
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x1F, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), shanghai),
            base.endOfMonth(),
        )
        assertEquals(DateTime.of(local(0x7EA, 0x1, 0x1, 0x0, 0x0), shanghai), base.startOfYear())
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x1F, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), shanghai),
            base.endOfYear(),
        )
        assertEquals(DateTime.of(local(0x7EA, 0xB, 0x1E, 0x0, 0x0), shanghai), base.startOfWeek())
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x6, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), shanghai),
            base.endOfWeek(),
        )
    }
}
