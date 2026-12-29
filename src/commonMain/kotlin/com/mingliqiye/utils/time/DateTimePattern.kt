package com.mingliqiye.utils.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.format.format
import kotlinx.datetime.format.optional

/**
 * 把 Java 风格的时间模式串翻译成 kotlinx-datetime 的格式对象。
 *
 * 当前支持的模式字母：
 * - `yyyy`：四位年份
 * - `M` / `MM`：月份（不补零 / 补零到两位）
 * - `d` / `dd`：日（不补零 / 补零到两位）
 * - `H` / `HH`：24 小时制小时（不补零 / 补零到两位）
 * - `m` / `mm`：分钟（不补零 / 补零到两位）
 * - `s` / `ss`：秒（不补零 / 补零到两位）
 * - `S` 到 `SSSSSSSSS`：秒的小数部分，位数固定
 * - `XXX`：带冒号的 UTC 偏移（零偏移输出 `Z`，不支持偏移秒）
 * - `XX`：不带冒号的四位 UTC 偏移（如 `+0800`，零偏移输出 `Z`）
 * - 单引号 `'...'`：原样输出/匹配其中的字符，`''` 表示一个单引号
 *
 * 其余字母（如 `z`、`Z`、`X`）会抛出 [IllegalArgumentException]。
 */
internal class DateTimePattern private constructor(
    val hasOffset: Boolean,
    val hasFraction: Boolean,
    val hasUnpaddedField: Boolean,
    val fractionDigits: Int,
    val length: Int,
    private val fixedFormat: DateTimeFormat<DateTimeComponents>,
    private val trimmedFormat: DateTimeFormat<DateTimeComponents>?,
    private val zeroFractionFormat: DateTimeFormat<DateTimeComponents>?,
    private val lenientFormat: DateTimeFormat<DateTimeComponents>?,
) {

    /**
     * 格式化。
     *
     * @param offset 模式包含偏移字段时使用的偏移量
     * @param trimFraction 为 true 时裁剪小数秒末尾的零，并在小数秒全为零时去掉小数点
     */
    fun format(localDateTime: LocalDateTime, offset: UtcOffset?, trimFraction: Boolean): String {
        val selected = when {
            !trimFraction || !hasFraction -> fixedFormat
            isTruncatedFractionZero(localDateTime.nanosecond) -> zeroFractionFormat ?: fixedFormat
            else -> trimmedFormat ?: fixedFormat
        }
        return selected.format {
            if (hasOffset) {
                setDateTimeOffset(localDateTime, requireNotNull(offset))
            } else {
                setDateTime(localDateTime)
            }
        }
    }

    fun parseFixed(text: String): DateTimeComponents = fixedFormat.parse(text)

    fun parseLenient(text: String): DateTimeComponents? = lenientFormat?.parseOrNull(text)

    private fun isTruncatedFractionZero(nanosecond: Int): Boolean {
        var divisor = 0x1
        repeat(0x9 - fractionDigits) {
            divisor *= 0xA
        }
        return nanosecond / divisor == 0x0
    }

    companion object {
        private val OFFSET_XX: DateTimeFormat<UtcOffset> = UtcOffset.Format {
            optional(ifZero = "Z") {
                offsetHours(padding = Padding.ZERO)
                offsetMinutesOfHour(padding = Padding.ZERO)
            }
        }

        private val OFFSET_XXX: DateTimeFormat<UtcOffset> = UtcOffset.Format {
            optional(ifZero = "Z") {
                offsetHours(padding = Padding.ZERO)
                char(':')
                offsetMinutesOfHour(padding = Padding.ZERO)
            }
        }

        fun compile(pattern: String): DateTimePattern {
            val tokens = tokenize(pattern)
            var hasOffset = false
            var hasUnpaddedField = false
            var fractionDigits = 0x0
            var length = 0x0
            for (token in tokens) {
                when (token) {
                    is Token.Literal -> length += token.text.length

                    Token.Year -> length += 0x4

                    is Token.Month -> {
                        length += token.width
                        if (token.padding == Padding.NONE) hasUnpaddedField = true
                    }

                    is Token.Day -> {
                        length += token.width
                        if (token.padding == Padding.NONE) hasUnpaddedField = true
                    }

                    is Token.Hour -> {
                        length += token.width
                        if (token.padding == Padding.NONE) hasUnpaddedField = true
                    }

                    is Token.Minute -> {
                        length += token.width
                        if (token.padding == Padding.NONE) hasUnpaddedField = true
                    }

                    is Token.Second -> {
                        length += token.width
                        if (token.padding == Padding.NONE) hasUnpaddedField = true
                    }

                    is Token.Fraction -> {
                        if (fractionDigits == 0x0) fractionDigits = token.digits
                        length += token.digits
                    }

                    Token.OffsetIso -> {
                        hasOffset = true
                        length += 0x6
                    }

                    Token.OffsetBasic -> {
                        hasOffset = true
                        length += 0x5
                    }
                }
            }
            val hasFraction = fractionDigits != 0x0
            return DateTimePattern(
                hasOffset = hasOffset,
                hasFraction = hasFraction,
                hasUnpaddedField = hasUnpaddedField,
                fractionDigits = fractionDigits,
                length = length,
                fixedFormat = buildFormat(tokens, Mode.FIXED),
                trimmedFormat = if (hasFraction) buildFormat(tokens, Mode.TRIMMED) else null,
                zeroFractionFormat = if (hasFraction) buildFormat(tokens, Mode.TRIM_ZERO) else null,
                lenientFormat = if (hasFraction) buildFormat(tokens, Mode.LENIENT) else null,
            )
        }

        private fun tokenize(pattern: String): List<Token> {
            val tokens = ArrayList<Token>()
            val literal = StringBuilder()
            fun flushLiteral() {
                if (literal.isNotEmpty()) {
                    tokens.add(Token.Literal(literal.toString()))
                    literal.clear()
                }
            }

            var index = 0x0
            while (index < pattern.length) {
                when (val current = pattern[index]) {
                    '\'' -> {
                        flushLiteral()
                        index += 0x1
                        val quoted = StringBuilder()
                        if (index < pattern.length && pattern[index] == '\'') {
                            quoted.append('\'')
                            index += 0x1
                        } else {
                            var closed = false
                            while (index < pattern.length) {
                                val ch = pattern[index]
                                index += 0x1
                                if (ch == '\'') {
                                    if (index < pattern.length && pattern[index] == '\'') {
                                        quoted.append('\'')
                                        index += 0x1
                                    } else {
                                        closed = true
                                        break
                                    }
                                } else {
                                    quoted.append(ch)
                                }
                            }
                            require(closed) { "格式模板中的单引号未闭合: $pattern" }
                        }
                        if (quoted.isNotEmpty()) {
                            tokens.add(Token.Literal(quoted.toString()))
                        }
                    }

                    in 'A'..'Z', in 'a'..'z' -> {
                        flushLiteral()
                        var end = index + 0x1
                        while (end < pattern.length && pattern[end] == current) {
                            end += 0x1
                        }
                        val count = end - index
                        tokens.add(
                            when (current) {
                                'y' -> {
                                    require(count == 0x4) { "仅支持 yyyy 形式的年份: $pattern" }
                                    Token.Year
                                }

                                'M' -> Token.Month(paddingOf(count, current, pattern), count)

                                'd' -> Token.Day(paddingOf(count, current, pattern), count)

                                'H' -> Token.Hour(paddingOf(count, current, pattern), count)

                                'm' -> Token.Minute(paddingOf(count, current, pattern), count)

                                's' -> Token.Second(paddingOf(count, current, pattern), count)

                                'S' -> {
                                    require(count in 0x1..0x9) { "S 的位数必须在 1..9 内: $pattern" }
                                    Token.Fraction(count)
                                }

                                'X' -> when (count) {
                                    0x3 -> Token.OffsetIso
                                    0x2 -> Token.OffsetBasic
                                    else -> throw IllegalArgumentException("不支持的偏移模式: $pattern")
                                }

                                else -> throw IllegalArgumentException("不支持的格式字母 '$current': $pattern")
                            },
                        )
                        index = end
                    }

                    else -> {
                        literal.append(current)
                        index += 0x1
                    }
                }
            }
            flushLiteral()
            return tokens
        }

        private fun paddingOf(count: Int, field: Char, pattern: String): Padding = when (count) {
            0x1 -> Padding.NONE
            0x2 -> Padding.ZERO
            else -> throw IllegalArgumentException("不支持的格式模式 $field: $pattern")
        }

        private fun buildFormat(tokens: List<Token>, mode: Mode): DateTimeFormat<DateTimeComponents> =
            DateTimeComponents.Format {
                var index = 0x0
                while (index < tokens.size) {
                    val token = tokens[index]
                    val next = tokens.getOrNull(index + 0x1)
                    if (token is Token.Literal && next is Token.Fraction) {
                        when (mode) {
                            Mode.FIXED -> {
                                chars(token.text)
                                secondFraction(next.digits)
                            }

                            Mode.TRIM_ZERO -> {
                                if (token.text.endsWith('.')) {
                                    val remaining = token.text.dropLast(0x1)
                                    if (remaining.isNotEmpty()) chars(remaining)
                                } else if (token.text.isNotEmpty()) {
                                    chars(token.text)
                                }
                            }

                            Mode.TRIMMED, Mode.LENIENT -> {
                                val maxDigits = if (mode == Mode.LENIENT) 0x9 else next.digits
                                if (token.text.endsWith('.')) {
                                    val remaining = token.text.dropLast(0x1)
                                    if (remaining.isNotEmpty()) chars(remaining)
                                    optional(ifZero = "") {
                                        char('.')
                                        secondFraction(0x1, maxDigits)
                                    }
                                } else {
                                    if (token.text.isNotEmpty()) chars(token.text)
                                    optional(ifZero = "") {
                                        secondFraction(0x1, maxDigits)
                                    }
                                }
                            }
                        }
                        index += 0x2
                        continue
                    }

                    when (token) {
                        is Token.Literal -> if (token.text.isNotEmpty()) chars(token.text)
                        Token.Year -> year()
                        is Token.Month -> monthNumber(token.padding)
                        is Token.Day -> day(token.padding)
                        is Token.Hour -> hour(token.padding)
                        is Token.Minute -> minute(token.padding)
                        is Token.Second -> second(token.padding)
                        is Token.Fraction -> secondFraction(token.digits)
                        Token.OffsetIso -> offset(OFFSET_XXX)
                        Token.OffsetBasic -> offset(OFFSET_XX)
                    }
                    index += 0x1
                }
            }
    }

    private enum class Mode {
        FIXED,
        TRIMMED,
        TRIM_ZERO,
        LENIENT,
    }

    private sealed interface Token {
        class Literal(val text: String) : Token
        data object Year : Token
        class Month(val padding: Padding, val width: Int) : Token
        class Day(val padding: Padding, val width: Int) : Token
        class Hour(val padding: Padding, val width: Int) : Token
        class Minute(val padding: Padding, val width: Int) : Token
        class Second(val padding: Padding, val width: Int) : Token
        class Fraction(val digits: Int) : Token
        data object OffsetIso : Token
        data object OffsetBasic : Token
    }
}
