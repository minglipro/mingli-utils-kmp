package com.mingliqiye.utils.time

/**
 * 时间格式化枚举类
 *
 *
 * 定义了常用的时间格式化模式，用于日期时间的解析和格式化操作
 * 每个枚举常量包含对应的格式化字符串和字符串长度
 *
 */
enum class DateTimeFormatter(val value: String) {
    /**
     * 标准日期时间格式：yyyy-MM-dd HH:mm:ss
     */
    STANDARD_DATETIME("yyyy-MM-dd HH:mm:ss"),

    /**
     * 空格式：不定义任何格式化模式
     */
    NONE(""),

    /**
     * 标准日期时间格式(7位毫秒)：yyyy-MM-dd HH:mm:ss.SSSSSSS
     */
    STANDARD_DATETIME_MILLISECOND7("yyyy-MM-dd HH:mm:ss.SSSSSSS"),

    /**
     * 标准日期时间格式(8位毫秒)：yyyy-MM-dd HH:mm:ss.SSSSSSSS
     */
    STANDARD_DATETIME_MILLISECOND8("yyyy-MM-dd HH:mm:ss.SSSSSSSS"),

    /**
     * 标准日期时间格式(9位毫秒)：yyyy-MM-dd HH:mm:ss.SSSSSSSSS
     */
    STANDARD_DATETIME_MILLISECOND9("yyyy-MM-dd HH:mm:ss.SSSSSSSSS"),

    /**
     * 标准日期时间格式(6位毫秒)：yyyy-MM-dd HH:mm:ss.SSSSSS
     */
    STANDARD_DATETIME_MILLISECOND6("yyyy-MM-dd HH:mm:ss.SSSSSS"),

    /**
     * 标准日期时间格式(5位毫秒)：yyyy-MM-dd HH:mm:ss.SSSSS
     */
    STANDARD_DATETIME_MILLISECOND5("yyyy-MM-dd HH:mm:ss.SSSSS"),

    /**
     * 标准日期时间格式(4位毫秒)：yyyy-MM-dd HH:mm:ss.SSSS
     */
    STANDARD_DATETIME_MILLISECOND4("yyyy-MM-dd HH:mm:ss.SSSS"),

    /**
     * 标准日期时间格式(3位毫秒)：yyyy-MM-dd HH:mm:ss.SSS
     */
    STANDARD_DATETIME_MILLISECOND3("yyyy-MM-dd HH:mm:ss.SSS"),

    /**
     * 标准日期时间格式(2位毫秒)：yyyy-MM-dd HH:mm:ss.SS
     */
    STANDARD_DATETIME_MILLISECOND2("yyyy-MM-dd HH:mm:ss.SS"),

    /**
     * 标准日期时间格式(1位毫秒)：yyyy-MM-dd HH:mm:ss.S
     */
    STANDARD_DATETIME_MILLISECOND1("yyyy-MM-dd HH:mm:ss.S"),

    /**
     * 标准 ISO UTC 格式：yyyy-MM-dd'T'HH:mm:ss.SSS'Z'。
     *
     * [DateTime.format] 使用该枚举时会先转换到 UTC，[DateTime.parse] 会把末尾的 Z 按 UTC 解析。
     */
    STANDARD_ISO("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"),

    /**
     * 标准日期时间秒格式：yyyy-MM-dd HH:mm:ss
     */
    STANDARD_DATETIME_SECOND("yyyy-MM-dd HH:mm:ss"),

    /**
     * 标准日期格式：yyyy-MM-dd
     */
    STANDARD_DATE("yyyy-MM-dd"),

    /**
     * ISO8601格式：yyyy-MM-dd'T'HH:mm:ss.SSSSSS
     */
    ISO8601("yyyy-MM-dd'T'HH:mm:ss.SSSSSS"),

    /**
     * 紧凑型日期时间格式：yyyyMMddHHmmss
     */
    COMPACT_DATETIME("yyyyMMddHHmmss"),
    ;

    private val len: Int = value.replace("'", "").length

    /**
     * 获取格式化模板的长度（不含单引号转义字符）。
     */
    fun getLen(): Int = len
}
