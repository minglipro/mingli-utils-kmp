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
 * ModuleName mingli-utils.commonMain
 * CurrentFile JsonException.kt
 * LastUpdate 2026-12-25 23:22:00
 * UpdateUser MingLiPro
 */

package com.mingliqiye.utils.exception

/**
 * 自定义异常类，用于处理 JSON 相关操作中出现的错误。
 *
 * 该类继承自 [MingLiUtilsBaseException]，是其他 JSON 相关异常的基类。
 * 主构造函数含 4 个默认参数；迁移到 commonMain 后移除了 `@JvmOverloads`，改为显式
 * 次级构造器保留 Java 侧的单参、双参、三参重载（连同无参隐式构造器与四参主构造器，
 * 共 5 种构造形式），以便 Java 侧可按不同参数个数创建异常实例。
 *
 * @param message 异常信息，默认为 null
 * @param throwable 异常原因，默认为 null
 * @param enableSuppression 是否启用异常抑制，默认为 false
 * @param writableStackTrace 是否可写入堆栈跟踪信息，默认为 true
 */
open class JsonException(
    message: String? = null,
    throwable: Throwable? = null,
    enableSuppression: Boolean = false,
    writableStackTrace: Boolean = true,
) : MingLiUtilsBaseException(message, throwable, enableSuppression, writableStackTrace) {
    /** 仅指定异常信息，其余参数使用默认值（保留 Java 侧的单参构造器）。 */
    constructor(message: String?) : this(message, null)

    /** 指定异常信息与原因，其余参数使用默认值（保留 Java 侧的双参构造器）。 */
    constructor(message: String?, throwable: Throwable?) : this(message, throwable, false)

    /** 指定异常信息、原因与抑制开关，堆栈信息保持可写（保留 Java 侧的三参构造器）。 */
    constructor(
        message: String?,
        throwable: Throwable?,
        enableSuppression: Boolean,
    ) : this(message, throwable, enableSuppression, true)
}
