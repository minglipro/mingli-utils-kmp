package com.mingliqiye.utils.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DateTimeFormatTest {

    private val utc: TimeZone = TimeZone.UTC
    private val shanghai: TimeZone = TimeZoneContext.System.get("Asia/Shanghai")

    private val base: DateTime = DateTime.of(
        local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0),
        shanghai,
    )

    private val singleDigits: DateTime = DateTime.of(
        local(0x7EA, 0x1, 0x2, 0x3, 0x4, 0x5),
        shanghai,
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

    private fun fixedZone(hours: Int, minutes: Int = 0x0): TimeZone =
        UtcOffset(hours = hours, minutes = minutes).asTimeZone()

    private fun fractionPattern(digits: Int): String = "yyyy-MM-dd HH:mm:ss." + "S".repeat(digits)

    @Test
    fun formatterValuesAndLengths() {
        val expected = mapOf(
            DateTimeFormatter.STANDARD_DATETIME to ("yyyy-MM-dd HH:mm:ss" to 0x13),
            DateTimeFormatter.NONE to ("" to 0x0),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND7 to ("yyyy-MM-dd HH:mm:ss.SSSSSSS" to 0x1B),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND8 to ("yyyy-MM-dd HH:mm:ss.SSSSSSSS" to 0x1C),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9 to ("yyyy-MM-dd HH:mm:ss.SSSSSSSSS" to 0x1D),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND6 to ("yyyy-MM-dd HH:mm:ss.SSSSSS" to 0x1A),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND5 to ("yyyy-MM-dd HH:mm:ss.SSSSS" to 0x19),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND4 to ("yyyy-MM-dd HH:mm:ss.SSSS" to 0x18),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND3 to ("yyyy-MM-dd HH:mm:ss.SSS" to 0x17),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND2 to ("yyyy-MM-dd HH:mm:ss.SS" to 0x16),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND1 to ("yyyy-MM-dd HH:mm:ss.S" to 0x15),
            DateTimeFormatter.STANDARD_ISO to ("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" to 0x18),
            DateTimeFormatter.STANDARD_DATETIME_SECOND to ("yyyy-MM-dd HH:mm:ss" to 0x13),
            DateTimeFormatter.STANDARD_DATE to ("yyyy-MM-dd" to 0xA),
            DateTimeFormatter.ISO8601 to ("yyyy-MM-dd'T'HH:mm:ss.SSSSSS" to 0x1A),
            DateTimeFormatter.COMPACT_DATETIME to ("yyyyMMddHHmmss" to 0xE),
        )
        assertEquals(expected.keys, DateTimeFormatter.entries.toSet())
        for ((formatter, expectedValue) in expected) {
            assertEquals(expectedValue.first, formatter.value, formatter.name)
            assertEquals(expectedValue.second, formatter.getLen(), formatter.name)
        }
    }

    @Test
    fun formatterEnumsFormatBase() {
        val expected = mapOf(
            DateTimeFormatter.STANDARD_DATETIME to "2026-12-04 10:30:45",
            DateTimeFormatter.NONE to "",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND7 to "2026-12-04 10:30:45.1230000",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND8 to "2026-12-04 10:30:45.12300000",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9 to "2026-12-04 10:30:45.123000000",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND6 to "2026-12-04 10:30:45.123000",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND5 to "2026-12-04 10:30:45.12300",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND4 to "2026-12-04 10:30:45.1230",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND3 to "2026-12-04 10:30:45.123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND2 to "2026-12-04 10:30:45.12",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND1 to "2026-12-04 10:30:45.1",
            DateTimeFormatter.STANDARD_ISO to "2026-12-04T02:30:45.123Z",
            DateTimeFormatter.STANDARD_DATETIME_SECOND to "2026-12-04 10:30:45",
            DateTimeFormatter.STANDARD_DATE to "2026-12-04",
            DateTimeFormatter.ISO8601 to "2026-12-04T10:30:45.123000",
            DateTimeFormatter.COMPACT_DATETIME to "20261204103045",
        )
        assertEquals(expected.keys, DateTimeFormatter.entries.toSet())
        for ((formatter, text) in expected) {
            assertEquals(text, base.format(formatter), formatter.name)
        }
        assertEquals("", base.format(DateTimeFormatter.NONE, true))
    }

    @Test
    fun fractionalFormatterEnumsHonorRepcZero() {
        val expected = mapOf(
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND1 to "1",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND2 to "12",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND3 to "123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND4 to "123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND5 to "123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND6 to "123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND7 to "123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND8 to "123",
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9 to "123",
            DateTimeFormatter.ISO8601 to "123",
        )
        val zeroNano = base.withNano(0x0)
        for ((formatter, fraction) in expected) {
            val prefix = if (formatter == DateTimeFormatter.ISO8601) {
                "2026-12-04T10:30:45"
            } else {
                "2026-12-04 10:30:45"
            }
            assertEquals("$prefix.$fraction", base.format(formatter, true), formatter.name)
            assertEquals(prefix, zeroNano.format(formatter, true), formatter.name)
        }
    }

    @Test
    fun formatterEnumsParseBaseOutput() {
        val dateOnly = DateTime.of(local(0x7EA, 0xC, 0x4), shanghai)
        val expected = mapOf(
            DateTimeFormatter.STANDARD_DATETIME to base.withNano(0x0),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND7 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND8 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND6 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND5 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND4 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND3 to base,
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND2 to base.withNano(0x7270E00),
            DateTimeFormatter.STANDARD_DATETIME_MILLISECOND1 to base.withNano(0x5F5E100),
            DateTimeFormatter.STANDARD_ISO to base.withZoneSameInstant(utc),
            DateTimeFormatter.STANDARD_DATETIME_SECOND to base.withNano(0x0),
            DateTimeFormatter.STANDARD_DATE to dateOnly,
            DateTimeFormatter.ISO8601 to base,
            DateTimeFormatter.COMPACT_DATETIME to base.withNano(0x0),
        )
        assertEquals(DateTimeFormatter.entries.toSet() - DateTimeFormatter.NONE, expected.keys)
        for ((formatter, expectedValue) in expected) {
            val parsed = DateTime.parse(base.format(formatter), formatter, zoneId = shanghai)
            assertEquals(expectedValue, parsed, formatter.name)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("", DateTimeFormatter.NONE)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("", DateTimeFormatter.NONE, fillZero = true)
        }
    }

    @Test
    fun standardIsoFormatsInUtcAndTrims() {
        assertEquals("2026-12-04T02:30:45.123Z", base.format(DateTimeFormatter.STANDARD_ISO))
        assertEquals("2026-12-04T02:30:45.123Z", base.format(DateTimeFormatter.STANDARD_ISO, true))
        val zeroNano = base.withNano(0x0)
        assertEquals("2026-12-04T02:30:45.000Z", zeroNano.format(DateTimeFormatter.STANDARD_ISO))
        assertEquals("2026-12-04T02:30:45Z", zeroNano.format(DateTimeFormatter.STANDARD_ISO, true))
        val subMillisecond = base.withNano(0x1)
        assertEquals("2026-12-04T02:30:45.000Z", subMillisecond.format(DateTimeFormatter.STANDARD_ISO))
        assertEquals("2026-12-04T02:30:45Z", subMillisecond.format(DateTimeFormatter.STANDARD_ISO, true))
        val halfSecond = base.withNano(0x1DCD6500)
        assertEquals("2026-12-04T02:30:45.500Z", halfSecond.format(DateTimeFormatter.STANDARD_ISO))
        assertEquals("2026-12-04T02:30:45.5Z", halfSecond.format(DateTimeFormatter.STANDARD_ISO, true))
        val centisecond = base.withNano(0x989680)
        assertEquals("2026-12-04T02:30:45.010Z", centisecond.format(DateTimeFormatter.STANDARD_ISO))
        assertEquals("2026-12-04T02:30:45.01Z", centisecond.format(DateTimeFormatter.STANDARD_ISO, true))
    }

    @Test
    fun standardIsoParsesAsUtcIgnoringZoneId() {
        for (zoneId in listOf(shanghai, fixedZone(-0x5))) {
            val parsed = DateTime.parse(
                "2026-12-04T02:30:45.123Z",
                DateTimeFormatter.STANDARD_ISO,
                zoneId = zoneId,
            )
            assertEquals(utc, parsed.zone)
            assertEquals(UtcOffset.ZERO, parsed.offset)
            assertEquals(base.withZoneSameInstant(utc), parsed)
        }
        assertEquals(
            base.withNano(0x0).withZoneSameInstant(utc),
            DateTime.parse(
                "2026-12-04T02:30:45Z",
                DateTimeFormatter.STANDARD_ISO,
                fillZero = true,
                zoneId = shanghai,
            ),
        )
        assertEquals(
            base.withNano(0x1DCD6500).withZoneSameInstant(utc),
            DateTime.parse(
                "2026-12-04T02:30:45.5Z",
                DateTimeFormatter.STANDARD_ISO,
                fillZero = true,
                zoneId = shanghai,
            ),
        )
        assertEquals(
            base.withNano(0x7270E00).withZoneSameInstant(utc),
            DateTime.parse(
                "2026-12-04T02:30:45.12Z",
                DateTimeFormatter.STANDARD_ISO,
                fillZero = true,
                zoneId = shanghai,
            ),
        )
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04T02:30:45Z", DateTimeFormatter.STANDARD_ISO, zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04T02:30:45.5Z",
                DateTimeFormatter.STANDARD_ISO,
                zoneId = shanghai,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04T02:30:45.1234Z",
                DateTimeFormatter.STANDARD_ISO,
                fillZero = true,
                zoneId = shanghai,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04T02:30:45.123",
                DateTimeFormatter.STANDARD_ISO,
                fillZero = true,
                zoneId = shanghai,
            )
        }
    }

    @Test
    fun customLiteralZDoesNotSwitchToUtc() {
        val pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'"
        assertEquals("2026-12-04T10:30:45Z", base.format(pattern))
        val parsed = DateTime.parse("2026-12-04T10:30:45Z", pattern, zoneId = shanghai)
        assertEquals(base.withNano(0x0), parsed)
        assertEquals(shanghai, parsed.zone)
    }

    @Test
    fun fractionDigitsHonorWidthAndTrimming() {
        val prefix = "2026-12-04 10:30:45"
        val nanos = listOf(
            0x0,
            0x1,
            0xF4240,
            0x989680,
            0x754D4C0,
            0x5F5E100,
            0x1DCD6500,
            0x3B9AC9FF,
        )
        for (digits in 0x1..0x9) {
            val pattern = fractionPattern(digits)
            for (nano in nanos) {
                val value = base.withNano(nano)
                val fixedFraction = nano.toString().padStart(0x9, '0').take(digits)
                assertEquals(
                    "$prefix.$fixedFraction",
                    value.format(pattern, false),
                    "fixed digits=$digits nano=$nano",
                )
                val trimmed = fixedFraction.trimEnd('0')
                val expectedTrimmed = if (trimmed.isEmpty()) prefix else "$prefix.$trimmed"
                assertEquals(
                    expectedTrimmed,
                    value.format(pattern, true),
                    "trimmed digits=$digits nano=$nano",
                )
            }
        }
    }

    @Test
    fun dotlessFractionsKeepRequestedWidth() {
        val prefixes = listOf(
            "yyyyMMddHHmmss" to "20261204103045",
            "HHmmss" to "103045",
        )
        val nanos = listOf(0x0, 0x1, 0x754D4C0)
        for ((patternPrefix, expectedPrefix) in prefixes) {
            for (digits in 0x1..0x9) {
                val pattern = patternPrefix + "S".repeat(digits)
                for (nano in nanos) {
                    val value = base.withNano(nano)
                    val fraction = nano.toString().padStart(0x9, '0').take(digits)
                    assertEquals(
                        expectedPrefix + fraction,
                        value.format(pattern, true),
                        "trimmed $pattern nano=$nano",
                    )
                    assertEquals(
                        expectedPrefix + fraction,
                        value.format(pattern, false),
                        "fixed $pattern nano=$nano",
                    )
                }
            }
        }
    }

    @Test
    fun fractionTruncationUsesRequestedDigits() {
        val prefix = "2026-12-04 10:30:45"
        var threshold = 0x3B9ACA00
        for (digits in 0x1..0x9) {
            threshold /= 0xA
            val pattern = fractionPattern(digits)
            val below = base.withNano(threshold - 0x1)
            assertEquals(prefix, below.format(pattern, true), "below threshold digits=$digits")
            val at = base.withNano(threshold)
            val expectedFraction = "0".repeat(digits - 0x1) + "1"
            assertEquals(
                "$prefix.$expectedFraction",
                at.format(pattern, true),
                "at threshold digits=$digits",
            )
        }
    }

    @Test
    fun enumParsingHonorsFillZero() {
        val millis9 = DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45.123", millis9, zoneId = shanghai)
        }
        assertEquals(
            base,
            DateTime.parse("2026-12-04 10:30:45.123", millis9, fillZero = true, zoneId = shanghai),
        )
        assertEquals(
            base.withNano(0x5F5E100),
            DateTime.parse(
                "2026-12-04 10:30:45.1",
                DateTimeFormatter.STANDARD_DATETIME_MILLISECOND7,
                fillZero = true,
                zoneId = shanghai,
            ),
        )
        assertEquals(
            base.withNano(0x0),
            DateTime.parse(
                "2026-12-04 10:30:45",
                DateTimeFormatter.STANDARD_DATETIME_MILLISECOND1,
                fillZero = true,
                zoneId = shanghai,
            ),
        )
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04 10:30:45.123",
                DateTimeFormatter.STANDARD_DATETIME_MILLISECOND1,
                fillZero = true,
                zoneId = shanghai,
            )
        }
    }

    @Test
    fun stringPatternParsingDefaultsToFillZero() {
        val pattern = "yyyy-MM-dd HH:mm:ss.SSS"
        assertEquals(
            base.withNano(0x0),
            DateTime.parse("2026-12-04 10:30:45", pattern, zoneId = shanghai),
        )
        assertEquals(
            base.withNano(0x1DCD6500),
            DateTime.parse("2026-12-04 10:30:45.5", pattern, zoneId = shanghai),
        )
        assertEquals(
            base.withNano(0x989680),
            DateTime.parse("2026-12-04 10:30:45.01", pattern, zoneId = shanghai),
        )
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45", pattern, fillZero = false, zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45.5", pattern, fillZero = false, zoneId = shanghai)
        }
        assertEquals(
            base.withNano(0x1DCD6500),
            DateTime.parse(
                "2026-12-04 10:30:45.500",
                pattern,
                fillZero = false,
                zoneId = shanghai,
            ),
        )
    }

    @Test
    fun unpaddedFieldsAndYearOnlyPatterns() {
        assertEquals("2026-1-2 3:4:5", singleDigits.format("yyyy-M-d H:m:s"))
        assertEquals("2026-01-02 03:04:05", singleDigits.format("yyyy-MM-dd HH:mm:ss"))
        assertEquals(
            singleDigits,
            DateTime.parse("2026-1-2 3:4:5", "yyyy-M-d H:m:s", zoneId = shanghai),
        )
        assertEquals(
            singleDigits,
            DateTime.parse("2026-01-02 03:04:05", "yyyy-MM-dd HH:mm:ss", zoneId = shanghai),
        )
        assertEquals(
            singleDigits.withNano(0x1DCD6500),
            DateTime.parse("2026-1-2 3:4:5.5", "yyyy-M-d H:m:s.SSS", zoneId = shanghai),
        )
        assertEquals("2026", singleDigits.format("yyyy"))
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026", "yyyy", zoneId = shanghai)
        }
    }

    @Test
    fun literalTextQuotesAndApostrophes() {
        val chinesePattern = "yyyy年M月d日 H时m分s秒"
        val chineseText = "2026年1月2日 3时4分5秒"
        assertEquals(chineseText, singleDigits.format(chinesePattern))
        assertEquals(
            singleDigits,
            DateTime.parse(chineseText, chinesePattern, zoneId = shanghai),
        )
        val quotedPattern = "yyyy'年'M'月'd'日' H'时'm'分's'秒'"
        assertEquals(chineseText, singleDigits.format(quotedPattern))
        assertEquals("zZ2026", singleDigits.format("'zZ'yyyy"))
        val escapedQuotePattern = "yyyy''MM''dd"
        assertEquals("2026'12'04", base.format(escapedQuotePattern))
        assertEquals(
            base.withHour(0x0).withMinute(0x0).withSecond(0x0).withNano(0x0),
            DateTime.parse("2026'12'04", escapedQuotePattern, zoneId = shanghai),
        )
    }

    @Test
    fun offsetPatternsFormatAllOffsetKinds() {
        assertEquals("2026-12-04 10:30:45+08:00", base.format("yyyy-MM-dd HH:mm:ssXXX"))
        assertEquals("2026-12-04 10:30:45+0800", base.format("yyyy-MM-dd HH:mm:ssXX"))
        val utcTime = base.withZoneSameInstant(utc)
        assertEquals("2026-12-04 02:30:45Z", utcTime.format("yyyy-MM-dd HH:mm:ssXXX"))
        assertEquals("2026-12-04 02:30:45Z", utcTime.format("yyyy-MM-dd HH:mm:ssXX"))
        val negative = DateTime.of(
            local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D),
            fixedZone(-0x5),
        )
        assertEquals("2026-12-04 10:30:45-05:00", negative.format("yyyy-MM-dd HH:mm:ssXXX"))
        assertEquals("2026-12-04 10:30:45-0500", negative.format("yyyy-MM-dd HH:mm:ssXX"))
        val halfHour = DateTime.of(
            local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D),
            fixedZone(0x5, 0x1E),
        )
        assertEquals("2026-12-04 10:30:45+05:30", halfHour.format("yyyy-MM-dd HH:mm:ssXXX"))
        assertEquals("2026-12-04 10:30:45+0530", halfHour.format("yyyy-MM-dd HH:mm:ssXX"))
    }

    @Test
    fun offsetPatternsPreserveFixedOffsetZones() {
        val localDateTime = local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, 0x754D4C0)
        val isoCases = listOf(
            Triple("2026-12-04 10:30:45.123+08:00", "+08:00", UtcOffset(hours = 0x8)),
            Triple("2026-12-04 10:30:45.123-05:00", "-05:00", UtcOffset(hours = -0x5)),
            Triple(
                "2026-12-04 10:30:45.123+05:30",
                "+05:30",
                UtcOffset(hours = 0x5, minutes = 0x1E),
            ),
            Triple("2026-12-04 10:30:45.123+00:00", "UTC", UtcOffset.ZERO),
        )
        for ((text, expectedZoneId, expectedOffset) in isoCases) {
            val parsed = DateTime.parse(
                text,
                "yyyy-MM-dd HH:mm:ss.SSSXXX",
                zoneId = utc,
            )
            val expectedZone = if (expectedOffset == UtcOffset.ZERO) utc else expectedOffset.asTimeZone()
            assertEquals(expectedZone, parsed.zone, text)
            assertEquals(expectedZoneId, parsed.zone.id, text)
            assertEquals(expectedOffset, parsed.offset, text)
            assertEquals(DateTime.of(localDateTime, expectedZone), parsed, text)
        }
        val basicCases = listOf(
            Triple("2026-12-04 10:30:45.123+0800", "+08:00", UtcOffset(hours = 0x8)),
            Triple("2026-12-04 10:30:45.123-0500", "-05:00", UtcOffset(hours = -0x5)),
            Triple(
                "2026-12-04 10:30:45.123+0530",
                "+05:30",
                UtcOffset(hours = 0x5, minutes = 0x1E),
            ),
            Triple("2026-12-04 10:30:45.123+0000", "UTC", UtcOffset.ZERO),
            Triple("2026-12-04 10:30:45.123Z", "UTC", UtcOffset.ZERO),
        )
        for ((text, expectedZoneId, expectedOffset) in basicCases) {
            val parsed = DateTime.parse(
                text,
                "yyyy-MM-dd HH:mm:ss.SSSXX",
                zoneId = shanghai,
            )
            val expectedZone = if (expectedOffset == UtcOffset.ZERO) utc else expectedOffset.asTimeZone()
            assertEquals(expectedZone, parsed.zone, text)
            assertEquals(expectedZoneId, parsed.zone.id, text)
            assertEquals(expectedOffset, parsed.offset, text)
            assertEquals(DateTime.of(localDateTime, expectedZone), parsed, text)
        }
    }

    @Test
    fun offsetPatternsRejectLowercaseZAndOffsetSeconds() {
        val isoPattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04T10:30:45.123z", isoPattern, zoneId = utc)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04T10:30:45.123+08:00:30", isoPattern, zoneId = utc)
        }
        val basicPattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXX"
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04T10:30:45.123z", basicPattern, zoneId = utc)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04T10:30:45.123+080030", basicPattern, zoneId = utc)
        }
        val wholeSecondPattern = "yyyy-MM-dd HH:mm:ssXXX"
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45z", wholeSecondPattern, zoneId = utc)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12-04 10:30:45+08:00:30", wholeSecondPattern, zoneId = utc)
        }
    }

    @Test
    fun trimmedFractionsParseWithOffsetFallback() {
        val pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
        val cases = listOf(
            "2026-12-04T10:30:45+08:00" to 0x0,
            "2026-12-04T10:30:45.5+08:00" to 0x1DCD6500,
            "2026-12-04T10:30:45.01+08:00" to 0x989680,
            "2026-12-04T10:30:45.001+08:00" to 0xF4240,
        )
        for ((text, nano) in cases) {
            val parsed = DateTime.parse(text, pattern, zoneId = utc)
            assertEquals(UtcOffset(hours = 0x8), parsed.offset, text)
            assertEquals("+08:00", parsed.zone.id, text)
            assertEquals(nano, parsed.nano, text)
            assertEquals(
                DateTime.of(local(0x7EA, 0xC, 0x4, 0xA, 0x1E, 0x2D, nano), fixedZone(0x8)),
                parsed,
                text,
            )
        }
    }

    @Test
    fun dateOnlyPatternsDefaultToMidnight() {
        val expected = DateTime.of(local(0x7EA, 0xC, 0x4), shanghai)
        val parsed = DateTime.parse("2026-12-04", "yyyy-MM-dd", zoneId = shanghai)
        assertEquals(expected, parsed)
        assertEquals(0x0, parsed.hour)
        assertEquals(0x0, parsed.minute)
        assertEquals(0x0, parsed.second)
        assertEquals(0x0, parsed.nano)
        assertEquals(
            expected,
            DateTime.parse("2026-12-4", "yyyy-M-d", zoneId = shanghai),
        )
    }

    @Test
    fun patternsWithoutFullDateAreRejected() {
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("10:30:45", "HH:mm:ss", zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("10:30:45.123", "HH:mm:ss.SSS", zoneId = shanghai)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse("2026-12", "yyyy-MM", zoneId = shanghai)
        }
    }

    @Test
    fun invalidDateAndTimeValuesAreRejected() {
        val pattern = "yyyy-MM-dd HH:mm:ss"
        val invalid = listOf(
            "2026-02-30 10:30:45",
            "2026-02-29 10:30:45",
            "2026-13-04 10:30:45",
            "2026-00-04 10:30:45",
            "2026-12-04 24:00:00",
            "2026-12-04 10:30:60",
        )
        for (text in invalid) {
            assertFailsWith<IllegalArgumentException> {
                DateTime.parse(text, pattern, zoneId = utc)
            }
        }
        val leapDay = DateTime.parse("2024-02-29 10:30:45", pattern, zoneId = utc)
        assertEquals(
            DateTime.of(local(0x7E8, 0x2, 0x1D, 0xA, 0x1E, 0x2D), utc),
            leapDay,
        )
    }

    @Test
    fun defaultIsoParsingMapsOffsetsAndZones() {
        val cases = listOf(
            Triple("2026-12-04T10:30:45.123+08:00", fixedZone(0x8), UtcOffset(hours = 0x8)),
            Triple("2026-12-04T02:30:45.123Z", utc, UtcOffset.ZERO),
            Triple("2026-12-04T02:30:45.123+00:00", utc, UtcOffset.ZERO),
            Triple(
                "2026-12-03T21:30:45.123-05:00",
                fixedZone(-0x5),
                UtcOffset(hours = -0x5),
            ),
            Triple(
                "2026-12-04T08:00:45.123+05:30",
                fixedZone(0x5, 0x1E),
                UtcOffset(hours = 0x5, minutes = 0x1E),
            ),
        )
        for ((text, expectedZone, expectedOffset) in cases) {
            val parsed = DateTime.parse(text)
            assertEquals(base.toInstant(), parsed.toInstant(), text)
            assertEquals(expectedZone, parsed.zone, text)
            assertEquals(expectedZone.id, parsed.zone.id, text)
            assertEquals(expectedOffset, parsed.offset, text)
        }
    }

    @Test
    fun defaultIsoParsingAcceptsOptionalFractions() {
        for (digits in 0x1..0x9) {
            val fraction = "123456789".take(digits)
            val expectedNano = fraction.padEnd(0x9, '0').toInt()
            val parsed = DateTime.parse("2026-12-04T02:30:45.$fraction" + "Z")
            assertEquals(expectedNano, parsed.nano, "digits=$digits")
            assertEquals(utc, parsed.zone, "digits=$digits")
            assertEquals(
                DateTime.of(local(0x7EA, 0xC, 0x4, 0x2, 0x1E, 0x2D, expectedNano), utc),
                parsed,
                "digits=$digits",
            )
        }
        val wholeSecond = DateTime.parse("2026-12-04T02:30:45Z")
        assertEquals(
            DateTime.of(local(0x7EA, 0xC, 0x4, 0x2, 0x1E, 0x2D), utc),
            wholeSecond,
        )
    }

    @Test
    fun defaultIsoParsingRejectsMalformedText() {
        val invalid = listOf(
            "2026-12-04T10:30:45.123",
            "2026-12-04 10:30:45.123Z",
            "2026-12-04T10:30:45.123+08:00x",
            "2026-12-04T10:30:45.Z",
            "2026-12-04T10:30:45.1234567890Z",
            "2026-02-30T10:30:45Z",
            "2026-12-04T24:00:00Z",
            "2026-12-04T10:30:60Z",
            "not-a-date",
        )
        for (text in invalid) {
            assertFailsWith<IllegalArgumentException> {
                DateTime.parse(text)
            }
        }
    }

    @Test
    fun textLongerThanPatternIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04 10:30:45.1234",
                "yyyy-MM-dd HH:mm:ss.SSS",
                zoneId = shanghai,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04 10:30:45.123",
                DateTimeFormatter.STANDARD_DATETIME,
                fillZero = true,
                zoneId = shanghai,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            DateTime.parse(
                "2026-12-04 10:30:45+08:00extra",
                "yyyy-MM-dd HH:mm:ssXXX",
                zoneId = shanghai,
            )
        }
    }

    @Test
    fun invalidPatternsAreRejected() {
        val patterns = listOf(
            "yyyy-MM-dd 'unclosed",
            "yyyy-MM-dd HH:mm:ss z",
            "yyyy-MM-dd HH:mm:ss Z",
            "yyyy-MM-dd HH:mm:ss X",
            "yyyy-MM-dd HH:mm:ss XXXX",
            "yyyy-MM-dd HH:mm:ss u",
            "yy-MM-dd",
            "yyyyy-MM-dd",
            "yyyy-MM-dd HH:mm:ss.SSSSSSSSSS",
        )
        for (pattern in patterns) {
            assertFailsWith<IllegalArgumentException> { base.format(pattern) }
            assertFailsWith<IllegalArgumentException> {
                DateTime.parse("2026-12-04", pattern, zoneId = utc)
            }
        }
    }
}
