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
 * CurrentFile BufferEntity.kt
 * LastUpdate 2026-12-24 14:55:51
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.buffer

/**
 * 可缓冲序列化的实体标记接口。
 *
 * 实现本接口后，可以使用顶层扩展 [toByteArray] 与 [toByteArrayWithSize] 对实体编码。
 * 实体还需要在伴生对象中继承 [BufferEntityMapper] 并实现 [BufferEntityMapper.write] 与
 * [BufferEntityMapper.read]，例如：
 *
 * ```kotlin
 * data class User(val id: Long) : BufferEntity {
 *     companion object : BufferEntityMapper<User>() {
 *         override fun write(data: User, buffer: ByteBuffer) {
 *             buffer.putLong(data.id)
 *         }
 *
 *         override fun read(buffer: ByteBuffer): User = User(buffer.getLong())
 *     }
 * }
 *
 * val bytes = User(1L).toByteArray()
 * val user = User.decode(bytes)
 * ```
 *
 * 本接口不包含任何成员，仅用于约束实体类型，并为扩展函数提供类型边界。
 * 解码可通过伴生对象上的 [BufferEntityMapper.decode] 或 [BufferEntityMapper.decodeWithSize] 完成。
 */
interface BufferEntity
