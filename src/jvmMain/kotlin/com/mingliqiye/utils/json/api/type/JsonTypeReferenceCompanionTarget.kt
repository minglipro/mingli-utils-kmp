package com.mingliqiye.utils.json.api.type

import java.lang.reflect.GenericArrayType
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import java.lang.reflect.WildcardType
import kotlin.jvm.java
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.KTypeProjection
import kotlin.reflect.KVariance
import kotlin.reflect.full.starProjectedType

actual interface JsonTypeReferenceCompanionTarget {

    /**
     * 根据 java.lang.Class 创建类型引用（JVM 平台扩展）。
     *
     * 泛型参数以星投影表示，如 Map::class.java 得到 Map<*, *>。
     * Java 侧通过 `JsonTypeReference.Companion.of(clazz)` 调用。
     *
     * @param clazz 目标类
     * @param T 目标类型
     * @return 类型引用实例
     */
    fun <T : Any> of(clazz: Class<T>): JsonTypeReference<T> = JsonTypeReference.of(clazz.kotlin.starProjectedType)

    /**
     * 根据 KClass 创建类型引用（JVM 平台扩展）。
     *
     * 泛型参数以星投影表示，如 Map::class 得到 Map<*, *>。
     *
     * @param kClass 目标类
     * @param T 目标类型
     * @return 类型引用实例
     */
    fun <T : Any> of(kClass: KClass<T>): JsonTypeReference<T> = JsonTypeReference.of(kClass.starProjectedType)

    /**
     * 将 Kotlin 的 KType 转换为 java.lang.reflect.Type。
     *
     * 供 Jackson、Gson、Fastjson 等 JVM JSON 库使用：
     * ```
     * val ref = JsonTypeReference.of<List<String>>()
     * val javaType: java.lang.reflect.Type = ref.type.toJavaType()
     * ```
     *
     * 转换规则：
     * - 无泛型参数的 KClass 映射为其 Class 对象；
     * - 带泛型参数的 KType 映射为 ParameterizedType；
     * - 数组类型（Array<T>）映射为 GenericArrayType；
     * - 类型参数（KTypeParameter，无法确定实参）降级为 Any。
     *
     * @return 对应的 java.lang.reflect.Type
     */
    fun KType.toJavaType(): Type {
        val classifier = classifier
        if (classifier is KClass<*>) {
            val javaClass: Class<*> = classifier.java
            if (javaClass.isArray) {
                val componentType = arguments.singleOrNull()?.type?.toJavaTypeOrNull()
                if (componentType != null && javaClass == Array<Any>::class.java) {
                    return GenericArrayTypeOf(componentType)
                }
                return javaClass
            }
            if (arguments.isEmpty()) {
                return javaClass
            }
            return ParameterizedTypeOf(javaClass, arguments.map { it.toJavaArgumentType() })
        }
        // 类型参数无法确定实参时降级为 Any
        return Any::class.java
    }

    actual fun <T> of(type: KType): JsonTypeReference<T>

    /** 单个 KType 的内部转换，失败返回 null。 */
    private fun KType.toJavaTypeOrNull(): Type? {
        val clazz = (classifier as? KClass<*>)?.java ?: return null
        if (clazz.isArray) {
            val component = arguments.singleOrNull()?.type?.toJavaTypeOrNull()
            return if (component != null && clazz == Array<Any>::class.java) {
                GenericArrayTypeOf(component)
            } else {
                clazz
            }
        }
        if (arguments.isEmpty()) {
            return clazz
        }
        return ParameterizedTypeOf(clazz, arguments.map { it.toJavaArgumentType() })
    }

    /** 将 KTypeProjection 转换为实参类型，星投影映射为无界通配符，类型参数降级为 Object。 */
    private fun KTypeProjection.toJavaArgumentType(): Type {
        val inner = type ?: // 星投影（KTypeProjection.STAR）→ 无界通配符 ?
            return WildcardTypeOf(null, null)
        return when (variance) {
            KVariance.OUT -> WildcardTypeOf(inner.toJavaTypeOrNull() ?: Any::class.java, null)
            KVariance.IN -> WildcardTypeOf(Any::class.java, inner.toJavaTypeOrNull())
            KVariance.INVARIANT -> inner.toJavaTypeOrNull() ?: Any::class.java
            null -> Any::class.java
        }
    }

    private class ParameterizedTypeOf(private val raw: Type, private val args: List<Type>) : ParameterizedType {
        override fun getActualTypeArguments(): Array<Type> = args.toTypedArray()
        override fun getRawType(): Type = raw
        override fun getOwnerType(): Type? = null
        override fun toString(): String = buildString {
            append(raw.typeName)
            append('<')
            append(args.joinToString(", ") { it.typeName })
            append('>')
        }
    }

    private class WildcardTypeOf(private val upper: Type?, private val lower: Type?) : WildcardType {
        override fun getUpperBounds(): Array<Type> = upper?.let { arrayOf(it) } ?: arrayOf(Any::class.java)
        override fun getLowerBounds(): Array<Type> = lower?.let { arrayOf(it) } ?: emptyArray()
        override fun toString(): String = when {
            lower != null -> "? super ${lower.typeName}"
            upper == null || upper == Any::class.java -> "?"
            else -> "? extends ${upper.typeName}"
        }
    }

    private class GenericArrayTypeOf(private val component: Type) : GenericArrayType {
        override fun getGenericComponentType(): Type = component
        override fun toString(): String = "${component.typeName}[]"
    }
}
