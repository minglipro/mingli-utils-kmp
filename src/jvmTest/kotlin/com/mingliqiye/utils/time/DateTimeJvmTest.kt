package com.mingliqiye.utils.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import java.time.Instant as JInstant
import java.time.LocalDateTime as JLocalDateTime
import java.time.OffsetDateTime as JOffsetDateTime
import java.util.Date as JDate

class DateTimeJvmTest {

    private val utc: TimeZone = TimeZone.UTC
    private val shanghai: TimeZone = TimeZoneContext.System.get("Asia/Shanghai")
    private val newYork: TimeZone = TimeZoneContext.System.get("America/New_York")
    private val fixedPlusEight: TimeZone = UtcOffset(hours = 0x8).asTimeZone()
    private val fixedMinusFive: TimeZone = UtcOffset(hours = -0x5).asTimeZone()

    private val baseLocal: JLocalDateTime = JLocalDateTime.of(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0)
    private val baseInstant: JInstant = JInstant.parse("2026-12-04T02:30:45.123Z")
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
    fun toJavaLocalDateTimePreservesFields() {
        val result = base.toJavaLocalDateTime()
        assertEquals(baseLocal, result)
        assertEquals(0x7EA, result.year)
        assertEquals(0xC, result.monthValue)
        assertEquals(0x4, result.dayOfMonth)
        assertEquals(0xA, result.hour)
        assertEquals(0x1E, result.minute)
        assertEquals(0x2D, result.second)
        assertEquals(0x754D4C0, result.nano)
    }

    @Test
    fun toJavaOffsetDateTimePreservesOffsetAndInstant() {
        val result = base.toJavaOffsetDateTime()
        val expected = JOffsetDateTime.of(
            0x7EA,
            0xC,
            0x4,
            0xA,
            0x1E,
            0x2D,
            0x754D4C0,
            ZoneOffset.ofHours(0x8),
        )
        assertEquals(expected, result)
        assertEquals(ZoneOffset.ofHours(0x8), result.offset)
        assertEquals(0x7080, result.offset.totalSeconds)
        assertEquals(baseLocal, result.toLocalDateTime())
        assertEquals(baseInstant, result.toInstant())
    }

    @Test
    fun toJavaInstantMatchesEpoch() {
        val result = base.toJavaInstant()
        assertEquals(baseInstant, result)
        assertEquals(base.epochSeconds, result.epochSecond)
        assertEquals(0x754D4C0, result.nano)
        assertEquals(base.toEpochMilliseconds(), result.toEpochMilli())
    }

    @Test
    fun toJavaDateUsesEpochMilliseconds() {
        val result = base.toJavaDate()
        assertEquals(baseInstant.toEpochMilli(), result.time)
        assertEquals(base.toEpochMilliseconds(), result.time)
        assertEquals(JDate(baseInstant.toEpochMilli()), result)
        assertEquals(baseInstant, result.toInstant())
    }

    @Test
    fun localDateTimeToDateTimeWithExplicitZone() {
        val result = baseLocal.toDateTime(shanghai)
        assertEquals(base, result)
        assertEquals(shanghai, result.zone)
        assertEquals(baseLocal, result.toJavaLocalDateTime())
        assertEquals(baseInstant, result.toJavaInstant())
        assertEquals(base.toEpochMilliseconds(), result.toJavaDate().time)
    }

    @Test
    fun localDateTimeToDateTimeUsesSystemDefaultZone() {
        val result = baseLocal.toDateTime()
        val expected = DateTime.ofTime(
            0x7EA,
            0xC,
            0x4,
            0xA,
            0x1E,
            0x2D,
            0x754D4C0,
            DateTime.systemDefaultZone,
        )
        assertEquals(expected, result)
        assertEquals(DateTime.systemDefaultZone, result.zone)
        assertEquals(baseLocal, result.toJavaLocalDateTime())
    }

    @Test
    fun offsetDateTimeToDateTimeWithPositiveOffset() {
        val source = JOffsetDateTime.of(
            0x7EA,
            0xC,
            0x4,
            0xA,
            0x1E,
            0x2D,
            0x754D4C0,
            ZoneOffset.ofHours(0x8),
        )
        val result = source.toDateTime()
        assertEquals(base.toInstant(), result.toInstant())
        assertEquals(baseLocal, result.toJavaLocalDateTime())
        assertEquals(UtcOffset(hours = 0x8), result.offset)
        assertEquals("+08:00", result.zone.id)
        assertEquals(base.withZoneSameInstant(fixedPlusEight), result)
        assertEquals(source, result.toJavaOffsetDateTime())
    }

    @Test
    fun offsetDateTimeToDateTimeAtUtcUsesFixedZeroOffset() {
        val source = JOffsetDateTime.parse("2026-12-04T02:30:45.123Z")
        val result = source.toDateTime()
        assertEquals(base.toInstant(), result.toInstant())
        assertEquals(local(0x7EA, 0xC, 0x4, 0x2, 0x1E, 0x2D, 0x754D4C0), result.toLocalDateTime())
        assertEquals(UtcOffset.ZERO, result.offset)
        assertEquals("Z", result.zone.id)
        assertEquals(DateTime.of(base.toInstant(), UtcOffset.ZERO.asTimeZone()), result)
        assertEquals(source, result.toJavaOffsetDateTime())
    }

    @Test
    fun offsetDateTimeToDateTimeWithNegativeOffset() {
        val source = JOffsetDateTime.parse("2026-12-03T21:30:45.123-05:00")
        val result = source.toDateTime()
        assertEquals(base.toInstant(), result.toInstant())
        assertEquals(local(0x7EA, 0xC, 0x3, 0x15, 0x1E, 0x2D, 0x754D4C0), result.toLocalDateTime())
        assertEquals(UtcOffset(hours = -0x5), result.offset)
        assertEquals("-05:00", result.zone.id)
        assertEquals(base.withZoneSameInstant(fixedMinusFive), result)
        assertEquals(source, result.toJavaOffsetDateTime())
    }

    @Test
    fun instantToDateTimeWithExplicitZones() {
        assertEquals(base, baseInstant.toDateTime(shanghai))
        val utcResult = baseInstant.toDateTime(utc)
        assertEquals(base.withZoneSameInstant(utc), utcResult)
        assertEquals(UtcOffset.ZERO, utcResult.offset)
        val newYorkResult = baseInstant.toDateTime(newYork)
        assertEquals(base.withZoneSameInstant(newYork), newYorkResult)
        assertEquals(UtcOffset(hours = -0x5), newYorkResult.offset)
    }

    @Test
    fun instantToDateTimeUsesSystemDefaultZone() {
        val result = baseInstant.toDateTime()
        val expected = DateTime.of(base.toInstant(), DateTime.systemDefaultZone)
        assertEquals(expected, result)
        assertEquals(DateTime.systemDefaultZone, result.zone)
        assertEquals(baseInstant.toEpochMilli(), result.toEpochMilliseconds())
    }

    @Test
    fun dateToDateTimeWithExplicitZone() {
        val date = JDate(baseInstant.toEpochMilli())
        val result = date.toDateTime(shanghai)
        assertEquals(base, result)
        assertEquals(baseLocal, result.toJavaLocalDateTime())
        assertEquals(baseInstant.toEpochMilli(), result.toEpochMilliseconds())
        assertEquals(date, result.toJavaDate())
    }

    @Test
    fun dateToDateTimeUsesSystemDefaultZone() {
        val date = JDate(baseInstant.toEpochMilli())
        val result = date.toDateTime()
        val expected = DateTime.of(base.toInstant(), DateTime.systemDefaultZone)
        assertEquals(expected, result)
        assertEquals(DateTime.systemDefaultZone, result.zone)
        assertEquals(date.time, result.toEpochMilliseconds())
    }

    @Test
    fun dateToDateTimeHandlesPreEpochTimestamps() {
        val preEpochDate = JDate(JInstant.parse("1969-12-31T23:59:59.123Z").toEpochMilli())
        assertEquals(-0x36DL, preEpochDate.time)
        val result = preEpochDate.toDateTime(utc)
        assertEquals(local(0x7B1, 0xC, 0x1F, 0x17, 0x3B, 0x3B, 0x754D4C0), result.toLocalDateTime())
        assertEquals(-0x1L, result.epochSeconds)
        assertEquals(0x754D4C0, result.nanosecondsOfSecond)
        assertEquals(DateTime.ofEpochSecond(-0x1L, 0x754D4C0, utc), result)
        assertEquals(preEpochDate, result.toJavaDate())

        val wholeSecondDate = JDate(-0x3E8L)
        val shanghaiResult = wholeSecondDate.toDateTime(shanghai)
        assertEquals(-0x1L, shanghaiResult.epochSeconds)
        assertEquals(0x0, shanghaiResult.nanosecondsOfSecond)
        assertEquals(local(0x7B2, 0x1, 0x1, 0x7, 0x3B, 0x3B), shanghaiResult.toLocalDateTime())
    }

    @Test
    fun utcDateTimeConvertsToJavaTypes() {
        val utcBase = base.withZoneSameInstant(utc)
        val utcLocal = JLocalDateTime.of(0x7EA, 0xC, 0x4, 0x2, 0x1E, 0x2D, 0x754D4C0)
        assertEquals(local(0x7EA, 0xC, 0x4, 0x2, 0x1E, 0x2D, 0x754D4C0), utcBase.toLocalDateTime())
        assertEquals(utcLocal, utcBase.toJavaLocalDateTime())
        assertEquals(utcBase, utcLocal.toDateTime(utc))
        val offsetDateTime = utcBase.toJavaOffsetDateTime()
        assertEquals(JOffsetDateTime.parse("2026-12-04T02:30:45.123Z"), offsetDateTime)
        assertEquals(ZoneOffset.UTC, offsetDateTime.offset)
        assertEquals(baseInstant, offsetDateTime.toInstant())
        assertEquals(baseInstant, utcBase.toJavaInstant())
        assertEquals(baseInstant.toEpochMilli(), utcBase.toJavaDate().time)
        assertEquals(utcBase, JDate(baseInstant.toEpochMilli()).toDateTime(utc))
    }

    @Test
    fun fixedOffsetZonesPreserveOffsetAndInstant() {
        val plusEight = base.withZoneSameInstant(fixedPlusEight)
        assertEquals("+08:00", plusEight.zone.id)
        assertEquals(baseLocal, plusEight.toJavaLocalDateTime())
        val plusEightOffset = plusEight.toJavaOffsetDateTime()
        assertEquals(ZoneOffset.ofHours(0x8), plusEightOffset.offset)
        assertEquals(baseInstant, plusEightOffset.toInstant())
        assertEquals(plusEight, plusEightOffset.toDateTime())

        val minusFive = base.withZoneSameInstant(fixedMinusFive)
        assertEquals("-05:00", minusFive.zone.id)
        assertEquals(local(0x7EA, 0xC, 0x3, 0x15, 0x1E, 0x2D, 0x754D4C0), minusFive.toLocalDateTime())
        val minusFiveOffset = minusFive.toJavaOffsetDateTime()
        assertEquals(ZoneOffset.ofHours(-0x5), minusFiveOffset.offset)
        assertEquals(baseInstant, minusFiveOffset.toInstant())
        assertEquals(minusFive, minusFiveOffset.toDateTime())
        assertEquals(baseInstant.toEpochMilli(), minusFive.toJavaDate().time)
    }

    @Test
    fun negativeOffsetRegionConversions() {
        val newYorkBase = base.withZoneSameInstant(newYork)
        assertEquals(UtcOffset(hours = -0x5), newYorkBase.offset)
        assertEquals(local(0x7EA, 0xC, 0x3, 0x15, 0x1E, 0x2D, 0x754D4C0), newYorkBase.toLocalDateTime())
        assertEquals(
            JLocalDateTime.of(0x7EA, 0xC, 0x3, 0x15, 0x1E, 0x2D, 0x754D4C0),
            newYorkBase.toJavaLocalDateTime(),
        )
        val offsetDateTime = newYorkBase.toJavaOffsetDateTime()
        assertEquals(ZoneOffset.ofHours(-0x5), offsetDateTime.offset)
        assertEquals(baseInstant, offsetDateTime.toInstant())
        assertEquals(JOffsetDateTime.parse("2026-12-03T21:30:45.123-05:00"), offsetDateTime)
        assertEquals(newYorkBase, newYorkBase.toJavaLocalDateTime().toDateTime(newYork))
        assertEquals(newYorkBase, baseInstant.toDateTime(newYork))
        assertEquals(baseInstant.toEpochMilli(), newYorkBase.toJavaDate().time)
    }

    @Test
    fun nanosecondsAreRetainedExceptByDate() {
        val nanoBase = base.withNano(0x75BCD15)
        val expectedLocal = JLocalDateTime.of(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x75BCD15)
        assertEquals(expectedLocal, nanoBase.toJavaLocalDateTime())
        assertEquals(0x75BCD15, nanoBase.toJavaLocalDateTime().nano)
        assertEquals(0x75BCD15, nanoBase.toJavaOffsetDateTime().nano)
        assertEquals(ZoneOffset.ofHours(0x8), nanoBase.toJavaOffsetDateTime().offset)
        val javaInstant = nanoBase.toJavaInstant()
        assertEquals(JInstant.parse("2026-12-04T02:30:45.123456789Z"), javaInstant)
        assertEquals(0x75BCD15, javaInstant.nano)
        assertEquals(nanoBase, javaInstant.toDateTime(shanghai))
        assertEquals(nanoBase.withZoneSameInstant(fixedPlusEight), nanoBase.toJavaOffsetDateTime().toDateTime())
        assertEquals(nanoBase, expectedLocal.toDateTime(shanghai))

        val nanoOffset = JOffsetDateTime.parse("2026-12-04T10:30:45.123456789+08:00")
        val offsetResult = nanoOffset.toDateTime()
        assertEquals(0x75BCD15, offsetResult.nano)
        assertEquals(nanoBase.toInstant(), offsetResult.toInstant())
        assertEquals("+08:00", offsetResult.zone.id)
        assertEquals(nanoOffset, offsetResult.toJavaOffsetDateTime())
        assertEquals(nanoBase, JInstant.parse("2026-12-04T02:30:45.123456789Z").toDateTime(shanghai))

        val truncatedInstant = JInstant.parse("2026-12-04T02:30:45.123Z")
        val date = nanoBase.toJavaDate()
        assertEquals(truncatedInstant.toEpochMilli(), date.time)
        assertEquals(truncatedInstant, date.toInstant())
        assertEquals(nanoBase.withNano(0x754D4C0), date.toDateTime(shanghai))
    }

    @Test
    fun javaTimeRoundTrips() {
        assertEquals(base, base.toJavaLocalDateTime().toDateTime(shanghai))
        assertEquals(base, base.toJavaInstant().toDateTime(shanghai))
        assertEquals(base, base.toJavaDate().toDateTime(shanghai))
        assertEquals(baseLocal, baseLocal.toDateTime(shanghai).toJavaLocalDateTime())
        assertEquals(baseInstant, baseInstant.toDateTime(shanghai).toJavaInstant())
        val date = JDate(baseInstant.toEpochMilli())
        assertEquals(date, date.toDateTime(shanghai).toJavaDate())

        val fixed = base.withZoneSameInstant(fixedPlusEight)
        assertEquals(fixed, fixed.toJavaOffsetDateTime().toDateTime())
        assertEquals(
            fixed.toJavaOffsetDateTime(),
            fixed.toJavaOffsetDateTime().toDateTime().toJavaOffsetDateTime(),
        )
        assertEquals(base.withZoneSameInstant(fixedPlusEight), base.toJavaOffsetDateTime().toDateTime())
    }
}
