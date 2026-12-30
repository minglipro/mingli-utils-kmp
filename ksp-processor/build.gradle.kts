import org.gradle.api.plugins.JavaPluginExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

// 根项目已通过 kotlin("multiplatform") 2.4.10 将 Kotlin Gradle 插件加载到构建类路径。
// 子项目直接应用同版本插件（而非在 plugins 块中声明版本），规避 Gradle 9
// "插件已在类路径上但版本未知"的严格校验冲突；相应地使用动态 API 配置扩展。
apply(plugin = "org.jetbrains.kotlin.jvm")

repositories {
    mavenCentral()
}

dependencies {
    // KSP 自 2.3.0 起不再使用 <kotlin 版本>-<ksp 版本> 的绑定版本号（该方案止于 2.2.21-2.0.5），
    // Maven Central 上不存在任何 2.4.10-x 版本。
    // 2.3.16 为 Central 上的最新稳定版：官方文档确认 KSP 2.3.x 支持 Kotlin 2.4.x 系列，
    // 且要求 KGP >= 2.2.10、Gradle >= 8.13（本工程 KGP 2.4.10 / Gradle 9.9.1 均满足）。
    add("implementation", "com.google.devtools.ksp:symbol-processing-api:2.3.16")
}

configure<KotlinJvmProjectExtension> {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// 与 Kotlin 的 jvmTarget 保持一致，满足 KGP 的 Java/Kotlin JVM target 一致性校验。
configure<JavaPluginExtension> {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
