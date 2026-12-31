package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.annotation.DateTimeJsonFormat
import com.mingliqiye.utils.annotation.SpringComponent
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.converter.getAnnotation
import com.mingliqiye.utils.time.DateTime
import com.mingliqiye.utils.time.DateTimeFormatter
import kotlin.reflect.KClass

/**
 * [com.mingliqiye.utils.time.DateTime] 的 JSON 字符串转换器。
 *
 * 根据字段上的 [com.mingliqiye.utils.annotation.DateTimeJsonFormat] 注解选择格式化器，
 * 在日期时间对象与 JSON 字符串之间进行双向转换。
 *
 * ### 时区
 * 默认格式以及不含时区/偏移的模式只写入本地钟面时间，反序列化时按 JVM 默认时区解释，
 * 因此不会保留 [com.mingliqiye.utils.time.DateTime] 的原始时区。需要保留时区或偏移时，请在 `formatter` 中使用
 * `XXX`、`z`、`VV` 等模式字符；此类模式会通过 DateTime 的时区感知格式化与解析保留输入偏移/时区。
 * 枚举 `Formatter.STANDARD_ISO` 会按 UTC 输出并带 `Z`，解析时也按 UTC 处理；自定义字符串模板中
 * 的 `'Z'` 仍是普通字面量，不会自动转换到 UTC。
 */
@SpringComponent
open class DateTimeJsonConverter : BaseJsonConverter<DateTime> {
    /**
     * 按 [com.mingliqiye.utils.annotation.DateTimeJsonFormat] 注解指定的格式将日期时间写为 JSON 字符串，null 时写入 null
     */
    @Throws(Exception::class)
    override fun convert(obj: DateTime?, jsonWriter: BaseJsonWriter, annotationGetter: AnnotationGetter) {
        if (obj == null) {
            jsonWriter.setNull()
            return
        }
        val dateTimeJsonFormat: DateTimeJsonFormat? = annotationGetter.getAnnotation<DateTimeJsonFormat>()
        val value =
            if (DateTimeFormatter.NONE != dateTimeJsonFormat?.value && dateTimeJsonFormat != null) {
                obj.format(dateTimeJsonFormat.value, dateTimeJsonFormat.repcZero)
            } else if (dateTimeJsonFormat?.formatter?.isEmpty() == false) {
                obj.format(dateTimeJsonFormat.formatter, dateTimeJsonFormat.repcZero)
            } else {
                obj.format(DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9, dateTimeJsonFormat?.repcZero ?: true)
            }
        jsonWriter.setString(value)
    }

    /**
     * 按 [DateTimeJsonFormat] 注解指定的格式从 JSON 字符串解析日期时间
     *
     * @throws com.mingliqiye.utils.exception.JsonParserException 当节点不是字符串类型时抛出
     */
    override fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): DateTime? {
        val dateTimeJsonFormat: DateTimeJsonFormat? = annotationGetter.getAnnotation<DateTimeJsonFormat>()
        if (jsonReader.isNull) return null
        if (!jsonReader.isString) throw JsonParserException("type item not string")
        val obj = jsonReader.getString()
        return if (DateTimeFormatter.NONE != dateTimeJsonFormat?.value && dateTimeJsonFormat != null) {
            DateTime.parse(obj, dateTimeJsonFormat.value, dateTimeJsonFormat.repcZero)
        } else if (dateTimeJsonFormat?.formatter?.isEmpty() == false) {
            DateTime.parse(obj, dateTimeJsonFormat.formatter, dateTimeJsonFormat.repcZero)
        } else {
            DateTime.parse(obj, DateTimeFormatter.STANDARD_DATETIME_MILLISECOND9, dateTimeJsonFormat?.repcZero ?: true)
        }
    }
    override fun getType(): JsonTypeReference<DateTime> = JsonTypeReference.of<DateTime>()

    override fun getClazz(): KClass<DateTime> = DateTime::class
}
