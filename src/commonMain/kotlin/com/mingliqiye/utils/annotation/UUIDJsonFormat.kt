package com.mingliqiye.utils.annotation

import com.mingliqiye.utils.base.BaseType
import com.mingliqiye.utils.uuid.UUIDFormatType

/**
 * UUID JSON格式化注解，用于指定UUID字段在JSON序列化/反序列化时的格式。
 *
 * 该注解依赖字段上下文读取：
 * - Jackson2、Jackson3 与 mingli-document 适配器会读取字段注解并应用；
 * - Gson 与 Fastjson2 适配器无法获取所属字段，**字段注解会被静默忽略**，不会报错。
 *
 * @property value UUID格式类型，默认为 NO_UPPER_SPACE；仅在 `base` 为 BASE16 时生效
 * @property base 基数类型，默认为 BASE16；非 BASE16 时由对应编码器决定字符串形式
 */
@Target(AnnotationTarget.FIELD)
annotation class UUIDJsonFormat(
    val value: UUIDFormatType = UUIDFormatType.NO_UPPER_SPACE,
    val base: BaseType = BaseType.BASE16,
)
