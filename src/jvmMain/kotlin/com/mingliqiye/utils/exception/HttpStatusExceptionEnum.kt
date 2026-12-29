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
 * ModuleName mingli-utils.jvmMain
 * CurrentFile HttpStatusExceptionEnum.kt
 * LastUpdate 2026-12-25 23:25:00
 * UpdateUser MingLiPro
 */

@file:JvmName("HttpStatusExceptionEnumJvm")

package com.mingliqiye.utils.exception

/**
 * [HttpStatusExceptionEnum.kClazz] 对应的 Java `Class` 视图，便于反射或按 `Class` 注册。
 *
 * 迁移到 commonMain 后枚举不能再声明 `Class` 类型成员（`KClass.java` 仅 JVM 可用），
 * 因此 `clazz` 从枚举成员改为 JVM 平台扩展属性：
 * - Kotlin 调用：`HttpStatusExceptionEnum.NOT_FOUND_EXCEPTION.clazz`
 *   （需 `import com.mingliqiye.utils.exception.clazz` 或使用通配符导入）；
 * - Java 调用：`HttpStatusExceptionEnumJvm.getClazz(HttpStatusExceptionEnum.NOT_FOUND_EXCEPTION)`。
 */
val HttpStatusExceptionEnum.clazz: Class<out HttpStatusException>
    get() = kClazz.java
