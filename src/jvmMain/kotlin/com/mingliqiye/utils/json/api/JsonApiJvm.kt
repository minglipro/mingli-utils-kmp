@file:JvmName("JsonApiJvm")

package com.mingliqiye.utils.json.api

import com.mingliqiye.utils.json.api.type.JsonTypeReference
import com.mingliqiye.utils.json.api.type.of

/**
 * JVM 平台专用便捷方法，供 Java 代码直接使用。
 *
 * Java 侧调用示例：
 * ```java
 * User user = JsonApiJvm.parse(api, json, User.class);
 * ```
 *
 * 类型信息基于 [JsonTypeReference.of]（Class 泛型参数以星投影表示）；
 * 需要完整泛型（如 List<User>）时，请使用 [JsonTypeReference] 的匿名子类方式：
 * ```java
 * JsonTypeReference<List<User>> typeRef = new JsonTypeReference<List<User>>() {};
 * ```
 */

/**
 * 将 JSON 字符串解析为指定 Class 类型的对象
 *
 * @param json 待解析的 JSON 字符串
 * @param clazz 目标对象的 java.lang.Class
 * @param T 目标类型
 * @return 解析后的对象实例
 */
fun <T : Any> JsonApi.parse(json: String, clazz: Class<T>): T = parse(json, JsonTypeReference.of(clazz))
