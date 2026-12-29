/*
 * Copyright 2026 mingliqiye
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ProjectName mingli-utils
 * ModuleName mingli-utils.main
 * CurrentFile ByteEnumInf.kt
 * LastUpdate 2026-12-24 14:59:36
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.buffer

/**
 * 读取枚举值的 Kotlin 具体化类型参数便捷重载。
 *
 * 等价于 `getEnum(enumValues<E>())`；需与 [ByteBuffer.putEnum] 的写入格式一致。
 *
 * @param E 枚举类型
 * @return 读取到的枚举常量
 */
inline fun <reified E : Enum<E>> ByteBuffer.getEnum(): E = getEnum(enumValues<E>())

/**
 * 读取枚举值的 Kotlin 具体化类型参数便捷重载。
 *
 * @param E 枚举类型
 * @return 读取到的枚举常量
 */
inline fun <reified E : Enum<E>> FixedByteBuffer.getEnum(): E = getEnum(enumValues<E>())

interface ByteEnumInf<VALUE_TYPE> {

    /**
     * 该枚举项在二进制数据中使用的自定义整数值。
     */
    val byteEnumValue: VALUE_TYPE
}
