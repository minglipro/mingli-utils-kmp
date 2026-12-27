import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsPlugin
import org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootEnvSpec
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.text.toInt


plugins {
    kotlin("multiplatform") version "2.4.10"
    id("org.jetbrains.dokka") version "2.1.0"
    `maven-publish`
    signing
    idea
}

val jdkVersions = providers.gradleProperty("JDK_VERSIONS").get().toInt()
val groupsIds = providers.gradleProperty("GROUPS_ID").get()
val artifactIds = providers.gradleProperty("ARTIFACT_ID").get()
val versions = providers.gradleProperty("VERSIONS").get()

group = groupsIds
version = versions

repositories {
    mavenCentral()
}

kotlin {
    withSourcesJar()

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(jdkVersions.toString()))
        }
    }

    jvmToolchain(jdkVersions)
    js {
        browser()
        nodejs()
    }
    iosArm64()
    macosArm64()
    iosSimulatorArm64()
    linuxX64()
    mingwX64()
    androidNativeArm64()
    androidNativeX64()
    iosX64()
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.oshai:kotlin-logging:8.0.7")
            api("org.jetbrains.kotlinx:kotlinx-io-core:0.9.3")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jvmTest.dependencies {
            implementation(kotlin("test-junit5"))
            implementation("org.junit.jupiter:junit-jupiter:5.12.2")
        }
        jsMain.dependencies {
            api(kotlin("reflect"))
        }
    }
}

tasks.named<Test>("jvmTest") {
    useJUnitPlatform()
}

tasks.withType<JavaExec> {
    jvmArgs(
        "-Dfile.encoding=UTF-8",
        "-Dsun.stdout.encoding=UTF-8",
        "-Dsun.stderr.encoding=UTF-8",
    )
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

signing {
    useGpgCmd()
}

fun isOnPath(vararg names: String): Boolean {
    val path = System.getenv("PATH") ?: return false
    return path.split(File.pathSeparator).any { dir ->
        names.any { name -> File(dir, name).isFile }
    }
}
val hasLocalNode = isOnPath("node.exe", "node")
val hasLocalYarn = isOnPath("yarn.cmd", "yarn")
rootProject.plugins.withType<NodeJsPlugin> {
    rootProject.extensions.configure<NodeJsEnvSpec>("kotlinNodeJsSpec") { download = !hasLocalNode }
}
rootProject.plugins.withType<YarnPlugin> {
    rootProject.extensions.configure<YarnRootEnvSpec>("kotlinYarnSpec") { download = !hasLocalYarn }
}