package com.mingliqiye.utils.json.converter.processor

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider

/**
 * JsonProperty 注解物化处理器入口。
 *
 * 通过 META-INF/services 下的服务文件注册，由 KSP 在编译期发现并实例化。
 */
class JsonPropertyProcessorProvider : SymbolProcessorProvider {

    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        JsonPropertyProcessor(environment)
}
