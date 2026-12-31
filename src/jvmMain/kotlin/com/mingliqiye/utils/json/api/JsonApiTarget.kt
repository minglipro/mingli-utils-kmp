package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import com.mingliqiye.utils.json.api.type.from
import kotlinx.io.asSink
import kotlinx.io.asSource
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Path
import kotlin.jvm.kotlin

actual interface JsonApiTarget {

    actual fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T
    actual fun <T> parse(json: String, type: JsonTypeReference<T>): T

    /**
     * JVM 平台：Class 版解析委托类型引用实现。
     */
    fun <T : Any> parse(json: String, clazz: Class<T>): T = parse(json, JsonTypeReference.of(clazz))

    /**
     * JVM 平台：Class 版字节数组解析委托类型引用实现。
     */
    fun <T : Any> parse(json: ByteArray, clazz: Class<T>): T = parse(json, JsonTypeReference.of(clazz))

    /**
     * JVM 平台：Class 版列表解析委托具名类型引用实现。
     *
     * JsonApiTarget 不直接继承 JsonApi（expect/actual 接口各自独立），
     * 而实现类必然实现 JsonApi，这里 cast 到 JsonApi 委托其具名类型引用版方法。
     */
    fun <T : Any> parseList(json: String, elementType: Class<T>): List<T> =
        (this as JsonApi).parseList(json, ListJsonTypeReference.from(elementType.kotlin))

    /**
     * JVM 平台：Class 版 Map 解析委托具名类型引用实现。
     */
    fun <K : Any, V : Any> parseMap(json: String, keyType: Class<K>, valueType: Class<V>): MutableMap<K, V> =
        (this as JsonApi).parseMap(json, MapJsonTypeReference.from(keyType.kotlin, valueType.kotlin))

    /**
     * JVM 平台：Class 版转换委托类型引用实现。
     */
    fun <D : Any> convert(source: Any, destinationClass: Class<D>): D =
        (this as JsonApi).convert(source, JsonTypeReference.of(destinationClass))

    fun <T> parse(inputStream: InputStream, typeReference: JsonTypeReference<T>) =
        (this as JsonApi).parse(inputStream.asSource(), typeReference)

    fun <T> parse(file: File, typeReference: JsonTypeReference<T>) = parse(file.inputStream(), typeReference)
    fun <T> parse(path: Path, typeReference: JsonTypeReference<T>) = parse(path.toFile(), typeReference)
    fun formatWrite(obj: Any?, outputStream: OutputStream) = (this as JsonApi).formatWrite(obj, outputStream.asSink())
    fun formatWrite(obj: Any?, file: File) = formatWrite(obj, file.outputStream())
    fun formatWrite(obj: Any?, path: Path) = formatWrite(obj, path.toFile())
}

inline fun <reified T> JsonApi.parse(inputStream: InputStream) = parse(inputStream, JsonTypeReference.of<T>())
inline fun <reified T> JsonApi.parse(file: File) = parse(file, JsonTypeReference.of<T>())
inline fun <reified T> JsonApi.parse(path: Path) = parse(path, JsonTypeReference.of<T>())
