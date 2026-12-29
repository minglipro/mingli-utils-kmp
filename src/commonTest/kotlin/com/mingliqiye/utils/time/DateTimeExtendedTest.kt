package com.mingliqiye.utils.time

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

class DateTimeExtendedTest {

    private val utc: TimeZone = TimeZone.UTC
    private val shanghai: TimeZone = TimeZoneContext.System.get("Asia/Shanghai")
    private val newYork: TimeZone = TimeZoneContext.System.get("America/New_York")
    private val plus0545: TimeZone = UtcOffset(hours = 0x5, minutes = 0x2D).asTimeZone()

    private val base: DateTime = DateTime.of(
        local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0),
        utc,
    )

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
    fun systemDefaultZoneAndNow() {
        val default = DateTime.systemDefaultZone
        assertEquals(default, DateTime.systemDefaultZoneId)
        assertEquals(default, DateTime.now().zone)
        assertEquals(default, DateTime.now(default).zone)
        assertEquals(default, DateTime.today(default).zone)
    }

    @Test
    fun offsetFactories() {
        val epoch = DateTime.ofEpochMilliseconds(0x0L, utc)
        assertEquals(0x0L, epoch.epochSeconds)
        assertEquals(0x0, epoch.nano)

        val beforeEpoch = DateTime.ofEpochMilliseconds(-0x1L, utc)
        assertEquals(-0x1L, beforeEpoch.epochSeconds)
        assertEquals(0x3B8B87C0, beforeEpoch.nano)
        assertEquals(local(0x7B1, 0xC, 0x1F, 0x17, 0x3B, 0x3B, 0x3B8B87C0), beforeEpoch.toLocalDateTime())
        assertEquals(-0x1L, beforeEpoch.toEpochMilliseconds())

        val normalized = DateTime.ofEpochSecond(-0x1L, -0x1, utc)
        assertEquals(-0x2L, normalized.epochSeconds)
        assertEquals(0x3B9AC9FF, normalized.nano)
        assertEquals(DateTime.ofEpochSecond(0x1L, 0x0, utc), DateTime.ofEpochSecond(0x0L, 0x3B9ACA00, utc))

        val viaOf = DateTime.of(-0x1L, 0x1DCD6500L, utc)
        assertEquals(-0x1L, viaOf.epochSeconds)
        assertEquals(0x1DCD6500, viaOf.nano)

        val millisBase = DateTime.ofEpochMilliseconds(0x17F22E27A2BL, shanghai)
        assertEquals(millisBase, DateTime.ofEpochSecond(0x621537EEL, 0x754D4C0, shanghai))
        assertEquals(millisBase, DateTime.ofEpochMilli(0x17F22E27A2BL, shanghai))
        assertEquals(0x17F22E27A2BL, millisBase.toEpochMilliseconds())

        val fullNanosBase = DateTime.ofEpochSecond(0x621537EEL, 0x75BCD15, shanghai)
        assertEquals(0x17F22E27A2BL, fullNanosBase.toEpochMilliseconds())
        assertEquals(0x75BCD15, fullNanosBase.nano)
    }

    @Test
    fun ofTimeFieldsAndValidation() {
        val minTime = DateTime.ofTime(0x7EA, 0xC, 0x4, 0x0, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7EA, 0xC, 0x4), minTime.toLocalDateTime())
        assertEquals(UtcOffset.ZERO, minTime.offset)

        val maxTime = DateTime.ofTime(0x7EA, 0xC, 0x4, 0x17, 0x3B, 0x3B, 0x3B9AC9FF, utc)
        assertEquals(LocalTime(0x17, 0x3B, 0x3B, 0x3B9AC9FF), maxTime.toLocalTime())

        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x0, 0x1, 0x0, 0x0, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0xD, 0x1, 0x0, 0x0, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x0, 0x0, 0x0, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x20, 0x0, 0x0, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x2, 0x1E, 0x0, 0x0, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x1, 0x18, 0x0, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x1, 0x0, 0x3C, 0x0, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x1, 0x0, 0x0, 0x3C, 0x0, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x1, 0x0, 0x0, 0x0, -0x1, utc) }
        assertFailsWith<IllegalArgumentException> { DateTime.ofTime(0x7EA, 0x1, 0x1, 0x0, 0x0, 0x0, 0x3B9ACA00, utc) }
    }

    @Test
    fun withFieldValidationAndDayOfYear() {
        assertFailsWith<IllegalArgumentException> { base.withDayOfMonth(0x0) }
        assertFailsWith<IllegalArgumentException> { base.withDayOfMonth(0x20) }
        assertFailsWith<IllegalArgumentException> { base.withHour(0x18) }
        assertFailsWith<IllegalArgumentException> { base.withMinute(0x3C) }
        assertFailsWith<IllegalArgumentException> { base.withSecond(0x3C) }
        assertFailsWith<IllegalArgumentException> { base.withNano(-0x1) }
        assertFailsWith<IllegalArgumentException> { base.withNano(0x3B9ACA00) }
        assertFailsWith<IllegalArgumentException> { base.withDayOfYear(0x0) }
        assertFailsWith<IllegalArgumentException> { base.withDayOfYear(0x16F) }
        assertFailsWith<IllegalArgumentException> { base.withMonth(0x2).withDayOfMonth(0x1D) }

        val leapYear = DateTime.ofTime(0x7E8, 0x1, 0x1, 0x0, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7E8, 0xC, 0x1F), leapYear.withDayOfYear(0x16E).toLocalDateTime())
        val commonYear = DateTime.ofTime(0x7E9, 0x1, 0x1, 0x0, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7E9, 0xC, 0x1F), commonYear.withDayOfYear(0x16D).toLocalDateTime())
    }

    @Test
    fun calendarMonthArithmeticClamps() {
        val jan31 = DateTime.ofTime(0x7EA, 0x1, 0x1F, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7EA, 0x2, 0x1C, 0xA, 0x0), jan31.plusMonths(0x1).toLocalDateTime())
        assertEquals(local(0x7EA, 0x3, 0x1F, 0xA, 0x0), jan31.plusMonths(0x2).toLocalDateTime())

        val leapDay = DateTime.ofTime(0x7E8, 0x2, 0x1D, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7E9, 0x2, 0x1C, 0xA, 0x0), leapDay.plusYears(0x1).toLocalDateTime())

        val mar31 = DateTime.ofTime(0x7EA, 0x3, 0x1F, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7EA, 0x2, 0x1C, 0xA, 0x0), mar31.minusMonths(0x1).toLocalDateTime())

        val mar31Leap = DateTime.ofTime(0x7E8, 0x3, 0x1F, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(local(0x7E8, 0x2, 0x1D, 0xA, 0x0), mar31Leap.minusMonths(0x1).toLocalDateTime())
    }

    @Test
    fun durationAndOperators() {
        val plusHour = base.add((0x1).hours)
        assertEquals(base.plusHours(0x1), plusHour)
        assertEquals(base, plusHour.sub((0x1).hours))
        assertEquals(base, base + (0x0).hours)
        assertEquals(base, base - (0x0).hours)
        assertEquals(base.plusHours(0x1), base + (0x1).hours)
        assertEquals(base.minusHours(0x1), base - (0x1).hours)
        assertEquals(base.minusHours(0x1), base + (-(0x1).hours))
        assertEquals(base, base.add((0x2).hours).sub((0x2).hours))
        assertEquals((0x2).hours, base.plusHours(0x2) - base)
        assertEquals(-(0x2).hours, base - base.plusHours(0x2))
        assertEquals((0x0).hours, base - base)

        assertEquals(-(0x2).hours, base.durationUntil(base.minusHours(0x2)))
        assertEquals(-0x3L, base.plusDays(0x3).daysUntil(base))

        val monthPeriod = base.periodUntil(base.plusMonths(0x1))
        assertEquals(0x0, monthPeriod.years)
        assertEquals(0x1, monthPeriod.months)
        assertEquals(0x0, monthPeriod.days)

        val daysPeriod = base.periodUntil(base.minusDays(0x5))
        assertEquals(0x0, daysPeriod.years)
        assertEquals(0x0, daysPeriod.months)
        assertEquals(-0x5, daysPeriod.days)
    }

    @Test
    fun dstArithmeticUsesCalendarDays() {
        val mar7 = DateTime.of(local(0x7EA, 0x3, 0x7, 0xC, 0x0), newYork)
        assertEquals(UtcOffset(hours = -0x5), mar7.offset)
        val mar8ByDay = mar7.plusDays(0x1)
        assertEquals(local(0x7EA, 0x3, 0x8, 0xC, 0x0), mar8ByDay.toLocalDateTime())
        assertEquals(UtcOffset(hours = -0x4), mar8ByDay.offset)
        assertEquals((0x17).hours, mar8ByDay.toInstant() - mar7.toInstant())

        val mar8ByHours = mar7.plusHours(0x18)
        assertEquals(local(0x7EA, 0x3, 0x8, 0xD, 0x0), mar8ByHours.toLocalDateTime())
        assertEquals((0x18).hours, mar8ByHours.toInstant() - mar7.toInstant())

        val oct31 = DateTime.of(local(0x7EA, 0xA, 0x1F, 0xC, 0x0), newYork)
        assertEquals(UtcOffset(hours = -0x4), oct31.offset)
        val nov1ByDay = oct31.plusDays(0x1)
        assertEquals(local(0x7EA, 0xB, 0x1, 0xC, 0x0), nov1ByDay.toLocalDateTime())
        assertEquals(UtcOffset(hours = -0x5), nov1ByDay.offset)
        assertEquals((0x19).hours, nov1ByDay.toInstant() - oct31.toInstant())

        val nov1ByHours = oct31.plusHours(0x18)
        assertEquals(local(0x7EA, 0xB, 0x1, 0xB, 0x0), nov1ByHours.toLocalDateTime())
        assertEquals((0x18).hours, nov1ByHours.toInstant() - oct31.toInstant())
    }

    @Test
    fun gapAndOverlapResolution() {
        val gap = DateTime.of(local(0x7EA, 0x3, 0x8, 0x2, 0x1E), newYork)
        assertEquals(local(0x7EA, 0x3, 0x8, 0x3, 0x1E), gap.toLocalDateTime())
        assertEquals(UtcOffset(hours = -0x4), gap.offset)

        val earlier = DateTime.of(local(0x7EA, 0xB, 0x1, 0x1, 0x1E), newYork)
        val later = earlier.withLaterOffsetAtOverlap()
        assertEquals(earlier, earlier.plusDays(0x0))
        assertEquals(later, later.plusDays(0x0))

        val winter = DateTime.of(local(0x7EA, 0xC, 0x4, 0xA, 0x1E), newYork)
        assertEquals(winter, winter.withEarlierOffsetAtOverlap())
        assertEquals(winter, winter.withLaterOffsetAtOverlap())
    }

    @Test
    fun monthAndWeekBoundaries() {
        val febLeap = DateTime.ofTime(0x7E8, 0x2, 0xF, 0xA, 0x1E, 0x2D, 0x754D4C0, utc)
        assertEquals(DateTime.of(local(0x7E8, 0x2, 0x1), utc), febLeap.startOfMonth())
        assertEquals(
            DateTime.of(local(0x7E8, 0x2, 0x1D, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), utc),
            febLeap.endOfMonth(),
        )

        val febCommon = DateTime.ofTime(0x7EA, 0x2, 0xF, 0xA, 0x1E, 0x2D, 0x754D4C0, utc)
        assertEquals(
            DateTime.of(local(0x7EA, 0x2, 0x1C, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), utc),
            febCommon.endOfMonth(),
        )

        val apr = DateTime.ofTime(0x7EA, 0x4, 0xF, 0xA, 0x1E, 0x2D, 0x754D4C0, utc)
        assertEquals(
            DateTime.of(local(0x7EA, 0x4, 0x1E, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), utc),
            apr.endOfMonth(),
        )

        val sunday = DateTime.ofTime(0x7EA, 0xC, 0x6, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(DateTime.of(local(0x7EA, 0xB, 0x1E), utc), sunday.startOfWeek())
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x6, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), utc),
            sunday.endOfWeek(),
        )

        val monday = DateTime.ofTime(0x7EA, 0xB, 0x1E, 0xA, 0x0, 0x0, 0x0, utc)
        assertEquals(DateTime.of(local(0x7EA, 0xB, 0x1E), utc), monday.startOfWeek())
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x6, 0x17, 0x3B, 0x3B, 0x3B9AC9FF), utc),
            monday.endOfWeek(),
        )

        val dstDay = DateTime.of(local(0x7EA, 0x3, 0x8, 0xC, 0x0), newYork)
        assertEquals(UtcOffset(hours = -0x5), dstDay.startOfDay().offset)
        assertEquals(local(0x7EA, 0x3, 0x8, 0x0, 0x0), dstDay.startOfDay().toLocalDateTime())
        assertEquals(UtcOffset(hours = -0x4), dstDay.endOfDay().offset)
        assertEquals(
            local(0x7EA, 0x3, 0x8, 0x17, 0x3B, 0x3B, 0x3B9AC9FF),
            dstDay.endOfDay().toLocalDateTime(),
        )
    }

    @Test
    fun timestampBoundaries() {
        assertEquals(
            Long.MAX_VALUE,
            DateTime.ofEpochSecond(0x225C17D04L, 0x32F2D7FF, utc).toNanoTime(),
        )
        assertFailsWith<ArithmeticException> {
            DateTime.ofEpochSecond(0x225C17D04L, 0x32F2D800, utc).toNanoTime()
        }
        assertFailsWith<ArithmeticException> {
            DateTime.ofEpochSecond(-0x225C17D05L, 0x0, utc).toNanoTime()
        }
        assertEquals(-0x3B9ACA00L, DateTime.ofEpochSecond(-0x1L, 0x0, utc).toNanoTime())

        assertEquals(
            Long.MAX_VALUE,
            DateTime.ofEpochSecond(0xD6BF94D5E5L, 0x1C774DFF, utc).to100NanoTime(),
        )
        assertFailsWith<ArithmeticException> {
            DateTime.ofEpochSecond(0xD6BF94D5E5L, 0x1C774E00, utc).to100NanoTime()
        }
        assertFailsWith<ArithmeticException> {
            DateTime.ofEpochSecond(-0xD6BF94D5E6L, 0x0, utc).to100NanoTime()
        }
        assertEquals(-0x989680L, DateTime.ofEpochSecond(-0x1L, 0x0, utc).to100NanoTime())
    }

    @Test
    fun equalityAndToStringAcrossZones() {
        val utcBase = DateTime.of(local(0x7EA, 0xC, 0x4, 0x2, 0x1E, 0x2D, 0x754D4C0), utc)
        val newYorkBase = DateTime.of(local(0x7EA, 0xC, 0x3, 0x15, 0x1E, 0x2D, 0x754D4C0), newYork)
        assertEquals(utcBase.toInstant(), newYorkBase.toInstant())
        assertNotEquals(utcBase, newYorkBase)
        assertNotEquals(0x0, utcBase.compareTo(newYorkBase))
        assertEquals(newYorkBase, utcBase.withZoneSameInstant(newYork))
        assertEquals(newYorkBase.hashCode(), utcBase.withZoneSameInstant(newYork).hashCode())

        assertEquals(
            "DateTime(time=2026-12-04 02:30:45.123,zoneId=UTC,zoneOffset=Z)",
            utcBase.toString(),
        )

        val fixed = DateTime.of(local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0), plus0545)
        assertEquals(UtcOffset(hours = 0x5, minutes = 0x2D), fixed.offset)
        assertEquals(
            "DateTime(time=2026-12-04 10:30:45.123,zoneId=+05:45,zoneOffset=+05:45)",
            fixed.toString(),
        )
    }

    @Test
    fun leapYearRules() {
        assertTrue(base.withYear(0x7D0).isLeapYear())
        assertFalse(base.withYear(0x76C).isLeapYear())
        assertTrue(base.withYear(0x7E8).isLeapYear())
        assertFalse(base.withYear(0x7EA).isLeapYear())
    }

    @Test
    fun expandedAndNegativeYears() {
        val expanded = DateTime.ofTime(0x2710, 0x1, 0x1, 0x0, 0x0, 0x0, 0x0, utc)
        assertEquals("+10000-01-01", expanded.format("yyyy-MM-dd"))
        assertEquals(expanded, DateTime.parse("+10000-01-01", "yyyy-MM-dd", fillZero = false, zoneId = utc))

        val negative = DateTime.ofTime(-0x1, 0x1, 0x1, 0x0, 0x0, 0x0, 0x0, utc)
        assertEquals("-0001-01-01", negative.format("yyyy-MM-dd"))
        assertEquals(negative, DateTime.parse("-0001-01-01", "yyyy-MM-dd", fillZero = false, zoneId = utc))
    }

    @Test
    fun remainingArithmeticAndSameness() {
        assertEquals(base, base.plusYears(0x1).minusYears(0x1))
        assertEquals(base, base.plusMonths(0x1).minusMonths(0x1))
        assertEquals(base, base.plusWeeks(0x1).minusWeeks(0x1))
        assertEquals(base, base.plusDays(0x1).minusDays(0x1))
        assertEquals(base, base.plusHours(0x1).minusHours(0x1))
        assertEquals(base, base.plusMinutes(0x1).minusMinutes(0x1))
        assertEquals(base, base.plusSeconds(0x1).minusSeconds(0x1))
        assertEquals(base, base.plusNanos(0x1).minusNanos(0x1))

        val yearShifted = base.plusYears(0x1)
        assertFalse(base.isSameMonth(yearShifted))
        assertFalse(base.isSameYear(yearShifted))

        val earlyBase = base.withHour(0x2)
        val instantInAnotherZone = earlyBase.withZoneSameInstant(newYork)
        assertFalse(earlyBase.isSameDay(instantInAnotherZone))
        assertFalse(earlyBase.isSameZone(instantInAnotherZone))
    }

    @Test
    fun localDateFactoryUsesStartOfDay() {
        val date = LocalDate(0x7EA, 0xC, 0x4)
        assertEquals(DateTime.of(local(0x7EA, 0xC, 0x4), shanghai), DateTime.of(date, shanghai))
        assertEquals(DateTime.of(local(0x7EA, 0xC, 0x4), utc), DateTime.of(date, utc))
    }
}
