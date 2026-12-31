package com.mingliqiye.utils.annotation

import com.mingliqiye.utils.time.DateTimeFormatter

/**
 * 日期时间JSON格式化注解，用于标注字段的日期时间格式化方式。
 *
 * @property value 格式化器类型，默认为NONE（未指定）
 * @property formatter 自定义格式化字符串，默认为空字符串；`value` 为 NONE 时使用
 * @property repcZero 是否去除输出小数秒末尾多余的 0，并在解析不含时区/偏移的模板时是否补齐小数秒，默认为true
 */
@Target(AnnotationTarget.FIELD)
annotation class DateTimeJsonFormat(
    val value: DateTimeFormatter = DateTimeFormatter.NONE,
    val formatter: String = "",
    val repcZero: Boolean = true,
)
