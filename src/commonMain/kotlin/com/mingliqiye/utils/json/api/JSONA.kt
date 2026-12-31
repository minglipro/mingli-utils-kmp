package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.tree.JsonItem
import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference
import kotlin.reflect.KClass

object JSONA : JsonApi {

    private var _jsonApi: JsonApi? = null

    var jsonApi: JsonApi
        get() = _jsonApi ?: throw IllegalStateException("JSON API not initialized")
        set(value) {
            _jsonApi = value
        }

    override fun <T : Any> parse(json: String, kClass: KClass<T>): T = jsonApi.parse(json, kClass)
    override fun <T : Any> parse(json: ByteArray, kClass: KClass<T>): T = jsonApi.parse(json, kClass)

    override fun format(obj: Any): String = jsonApi.format(obj)

    override fun formatPretty(obj: Any): String = jsonApi.format(obj)
    override fun <T : Any> parseList(json: String, elementType: ListJsonTypeReference<T>): List<T> =
        jsonApi.parseList(json, elementType)

    override fun <K : Any, V : Any> parseMap(
        json: String,
        typeReference: MapJsonTypeReference<K, V>,
    ): MutableMap<K, V> = jsonApi.parseMap(json, typeReference)

    override fun isValidJson(json: String): Boolean = jsonApi.isValidJson(json)
    override fun merge(vararg jsons: String): String = jsonApi.merge(*jsons)

    override fun getNodeValue(json: String, path: String): String? = jsonApi.getNodeValue(json, path)

    override fun updateNodeValue(json: String, path: String, newValue: Any): String =
        jsonApi.updateNodeValue(json, path, newValue)

    override fun <D : Any> convert(source: Any, destinationClass: KClass<D>): D =
        jsonApi.convert(source, destinationClass)

    override fun <D> convert(source: Any, destinationType: JsonTypeReference<D>): D =
        jsonApi.convert(source, destinationType)

    override fun parseJsonItem(json: String): JsonItem = jsonApi.parseJsonItem(json)
    override fun <T> parse(json: ByteArray, type: JsonTypeReference<T>): T = jsonApi.parse(json, type)
    override fun <T> parse(json: String, type: JsonTypeReference<T>): T = jsonApi.parse(json, type)
}
