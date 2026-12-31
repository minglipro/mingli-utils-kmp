package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.annotation.SpringComponent
import com.mingliqiye.utils.annotation.UUIDJsonFormat
import com.mingliqiye.utils.base.BaseType
import com.mingliqiye.utils.exception.JsonParserException
import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.converter.getAnnotation
import com.mingliqiye.utils.uuid.UUID
import com.mingliqiye.utils.uuid.UUIDFormatType
import kotlin.reflect.KClass

@SpringComponent
open class UUIDJsonConverter : BaseJsonConverter<UUID> {
    /**
     * 按 [com.mingliqiye.utils.annotation.UUIDJsonFormat] 注解指定的进制与格式将 UUID 写为 JSON 字符串，null 时写入 null
     */
    override fun convert(obj: UUID?, jsonWriter: BaseJsonWriter, annotationGetter: AnnotationGetter) {
        if (obj == null) {
            jsonWriter.setNull()
            return
        }
        val uuidJsonFormat: UUIDJsonFormat? = annotationGetter.getAnnotation<UUIDJsonFormat>()

        val uuid =
            if (uuidJsonFormat == null) {
                obj.getString()
            } else if (BaseType.BASE16 != uuidJsonFormat.base) {
                obj.getBaseCodeString(uuidJsonFormat.base)
            } else if (UUIDFormatType.NO_UPPER_SPACE != uuidJsonFormat.value) {
                obj.getString(uuidJsonFormat.value)
            } else {
                obj.getString()
            }

        jsonWriter.setString(uuid)
    }

    /**
     * 按 [UUIDJsonFormat] 注解指定的进制从 JSON 字符串解析 UUID
     *
     * @throws com.mingliqiye.utils.exception.JsonParserException 当节点不是字符串类型时抛出
     */
    override fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): UUID? {
        if (jsonReader.isNull) return null
        if (!jsonReader.isString) throw JsonParserException("type item not string")

        val obj = jsonReader.getString()

        val dateTimeJsonFormat: UUIDJsonFormat =
            annotationGetter.getAnnotation<UUIDJsonFormat>() ?: return UUID.fromString(obj)
        return if (BaseType.BASE16 != dateTimeJsonFormat.base) {
            UUID.fromBaseCodeString(obj, dateTimeJsonFormat.base)
        } else {
            UUID.fromString(obj)
        }
    }

    /**
     * 获取转换器处理的类型。
     *
     * @return [UUID] 类型引用
     */
    override fun getType(): JsonTypeReference<UUID> = JsonTypeReference.Companion.of()
    override fun getClazz(): KClass<UUID> = UUID::class
}
