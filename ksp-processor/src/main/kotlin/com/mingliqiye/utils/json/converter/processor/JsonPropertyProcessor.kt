package com.mingliqiye.utils.json.converter.processor

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration

/**
 * 扫描标注了 JsonProperty 的类与属性，将注解物化为 JsonClassMeta 运行时查找表源码。
 *
 * 处理器不要求注解类出现在处理器的 classpath 上，注解一律通过全限定名字符串匹配；
 * 本处理器只挂载在 kspCommonMainMetadata 配置（common 编译仅执行一次），
 * 生成文件写入 common 源集输出目录，全部平台共享，Native / JS 等无运行时
 * 反射的平台同样可用。
 */
internal class JsonPropertyProcessor(
    environment: SymbolProcessorEnvironment,
) : SymbolProcessor {

    private val codeGenerator: CodeGenerator = environment.codeGenerator
    private val logger: KSPLogger = environment.logger

    /** 是否已完成生成（KSP 可能多轮调用 process，仅生成一次）。 */
    private var generated: Boolean = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        if (generated) {
            return emptyList()
        }
        generated = true

        val classMetas = collectClassMetas(resolver)
        generateJsonMetadata(classMetas)
        return emptyList()
    }

    /** 收集所有标注类的元数据，按类全名排序以保证生成结果稳定。 */
    private fun collectClassMetas(resolver: Resolver): List<MutableClassMeta> {
        val classes = sortedMapOf<String, MutableClassMeta>()
        for (symbol in resolver.getSymbolsWithAnnotation(JSON_PROPERTY_ANNOTATION)) {
            when (symbol) {
                is KSClassDeclaration -> collectClassAnnotation(symbol, classes)
                is KSPropertyDeclaration -> collectPropertyAnnotation(symbol, classes)
                else -> Unit
            }
        }
        return classes.values.toList()
    }

    /** 处理类级注解。 */
    private fun collectClassAnnotation(
        classDeclaration: KSClassDeclaration,
        classes: MutableMap<String, MutableClassMeta>,
    ) {
        val className = classDeclaration.qualifiedName?.asString()
        if (className == null) {
            logger.warn("类 ${classDeclaration.simpleName.asString()} 无法解析全名，已跳过", classDeclaration)
            return
        }
        val annotation = findJsonPropertyAnnotation(classDeclaration) ?: return
        val nameResult = resolveJsonName(annotation, "类 $className")
        if (nameResult is NameResult.Invalid) {
            return
        }
        val jsonName = (nameResult as NameResult.Valid).name.ifEmpty { null }
        val classMeta = classes.getOrPut(className) { MutableClassMeta(className) }
        classMeta.jsonName = jsonName
    }

    /** 处理属性级注解。 */
    private fun collectPropertyAnnotation(
        property: KSPropertyDeclaration,
        classes: MutableMap<String, MutableClassMeta>,
    ) {
        val parentClass = property.parentDeclaration as? KSClassDeclaration
        if (parentClass == null) {
            logger.warn("属性 ${property.simpleName.asString()} 不属于任何类，已跳过", property)
            return
        }
        val className = parentClass.qualifiedName?.asString()
        if (className == null) {
            logger.warn("属性 ${property.simpleName.asString()} 的父类无法解析全名，已跳过", property)
            return
        }
        val annotation = findJsonPropertyAnnotation(property) ?: return
        val nameResult = resolveJsonName(annotation, "属性 $className.${property.simpleName.asString()}")
        if (nameResult is NameResult.Invalid) {
            return
        }
        val jsonName = (nameResult as NameResult.Valid).name
        if (jsonName.isEmpty()) {
            // 未显式指定 name 的属性不进入查找表
            return
        }
        val classMeta = classes.getOrPut(className) { MutableClassMeta(className) }
        classMeta.properties[property.simpleName.asString()] = jsonName
    }

    /** 在符号的注解列表中按全限定名查找 JsonProperty 注解。 */
    private fun findJsonPropertyAnnotation(symbol: KSAnnotated): KSAnnotation? =
        symbol.annotations.firstOrNull { annotation ->
            annotation.annotationType.resolve().declaration.qualifiedName?.asString() ==
                JSON_PROPERTY_ANNOTATION
        }

    /**
     * 解析注解的 name 参数。
     *
     * @return 缺省时返回空串；非字符串字面量（如常量引用）返回 [NameResult.Invalid] 并告警。
     */
    private fun resolveJsonName(annotation: KSAnnotation, location: String): NameResult {
        val nameArgument = annotation.arguments.firstOrNull { argument ->
            argument.name?.asString() == JSON_PROPERTY_NAME_ARGUMENT
        }
        if (nameArgument == null) {
            return NameResult.Valid("")
        }
        val value = nameArgument.value
        if (value is String) {
            return NameResult.Valid(value)
        }
        logger.warn("$location 的 @JsonProperty.name 不是字符串字面量，已跳过该条目", nameArgument)
        return NameResult.Invalid
    }

    /** 生成元数据查找表源文件。 */
    private fun generateJsonMetadata(classMetas: List<MutableClassMeta>) {
        val output = codeGenerator.createNewFile(
            dependencies = Dependencies(aggregating = true),
            packageName = GENERATED_PACKAGE,
            fileName = GENERATED_FILE_NAME,
            extensionName = "kt",
        )
        output.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(buildGeneratedSource(classMetas))
        }
    }

    /** 拼接生成文件源码。 */
    private fun buildGeneratedSource(classMetas: List<MutableClassMeta>): String {
        val builder = StringBuilder()
        builder.appendLine("package $GENERATED_PACKAGE")
        builder.appendLine()
        builder.appendLine("import com.mingliqiye.utils.json.converter.JsonClassMeta")
        builder.appendLine("import com.mingliqiye.utils.json.converter.JsonMetadataProvider")
        builder.appendLine()
        builder.appendLine("internal object GeneratedJsonMetadata : JsonMetadataProvider {")
        if (classMetas.isEmpty()) {
            builder.appendLine("    private val classes: Map<String, JsonClassMeta> = emptyMap()")
        } else {
            builder.appendLine("    private val classes: Map<String, JsonClassMeta> = mapOf(")
            for (classMeta in classMetas) {
                builder.appendLine("        ${quote(classMeta.className)} to JsonClassMeta(")
                builder.appendLine("            className = ${quote(classMeta.className)},")
                val jsonName = classMeta.jsonName
                if (jsonName != null) {
                    builder.appendLine("            jsonName = ${quote(jsonName)},")
                } else {
                    builder.appendLine("            jsonName = null,")
                }
                if (classMeta.properties.isEmpty()) {
                    builder.appendLine("            properties = emptyMap(),")
                } else {
                    builder.appendLine("            properties = mapOf(")
                    for ((propertyName, propertyJsonName) in classMeta.properties) {
                        builder.appendLine("                ${quote(propertyName)} to ${quote(propertyJsonName)},")
                    }
                    builder.appendLine("            ),")
                }
                builder.appendLine("        ),")
            }
            builder.appendLine("    )")
        }
        builder.appendLine()
        builder.appendLine("    override fun classMeta(className: String): JsonClassMeta? = classes[className]")
        builder.appendLine("}")
        return builder.toString()
    }

    /** 将字符串转义为 Kotlin 字符串字面量。 */
    private fun quote(value: String): String =
        "\"" +
            value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("$", "\\$")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") +
            "\""

    /** name 参数的解析结果。 */
    private sealed interface NameResult {
        /** 有效结果；参数缺省时 name 为空串。 */
        data class Valid(val name: String) : NameResult

        /** 非字符串字面量，条目应被跳过（告警已在解析处记录）。 */
        data object Invalid : NameResult
    }

    /** 收集中的类元数据。 */
    private class MutableClassMeta(
        val className: String,
    ) {
        var jsonName: String? = null
        val properties: MutableMap<String, String> = linkedMapOf()
    }

    private companion object {
        /** JsonProperty 注解的全限定名，处理器不直接依赖注解类。 */
        const val JSON_PROPERTY_ANNOTATION = "com.mingliqiye.utils.json.converter.JsonProperty"

        /** 注解 name 参数名。 */
        const val JSON_PROPERTY_NAME_ARGUMENT = "name"

        /** 生成文件的包名。 */
        const val GENERATED_PACKAGE = "com.mingliqiye.utils.json.converter.generated"

        /** 生成文件的文件名（不含扩展名）。 */
        const val GENERATED_FILE_NAME = "GeneratedJsonMetadata"
    }
}
