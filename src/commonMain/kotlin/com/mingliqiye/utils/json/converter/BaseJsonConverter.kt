package com.mingliqiye.utils.json.converter

import com.mingliqiye.utils.json.api.tree.BaseJsonReader
import com.mingliqiye.utils.json.api.tree.BaseJsonWriter
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import kotlin.reflect.KClass

expect interface BaseJsonConverter<T : Any> {
    /**
     * 序列化：将对象转换并写入 JSON
     *
     * @param obj 待写入的对象，可能为null
     * @param jsonWriter JSON写入器
     * @param annotationGetter 注解获取器，用于读取字段上的格式注解
     * @throws Exception 当写入失败时抛出
     */
    fun convert(obj: T?, jsonWriter: BaseJsonWriter, annotationGetter: AnnotationGetter)

    /**
     * 反序列化：从 JSON 读取并还原对象
     *
     * @param jsonReader JSON读取器
     * @param annotationGetter 注解获取器，用于读取字段上的格式注解
     * @return 还原后的对象，JSON为null时返回null
     * @throws Exception 当读取失败时抛出
     */
    fun deConvert(jsonReader: BaseJsonReader, annotationGetter: AnnotationGetter): T?

    /**
     * 获取本转换器处理的目标类型引用。
     *
     * 注意：Gson 桥接支持参数化目标类型并按完整声明类型匹配；Jackson2、Jackson3 与 Fastjson2
     * 的注册接口只能表达原始类，因此这些桥接只接受非泛型目标类型，泛型转换器会在注册时抛出
     * [IllegalArgumentException]，不会按 raw type 静默扩大适用范围。
     *
     * @return 目标类型的JsonTypeReference
     * @throws Exception 当获取类型失败时抛出
     */
    fun getType(): JsonTypeReference<T>

    /**
     * 获取本转换器处理的目标类型的原始Class
     *
     * @return 目标类型的Class对象
     */
    fun getClazz(): KClass<T>
}
