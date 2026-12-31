import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsEnvSpec
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin
import org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootEnvSpec
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.text.toInt


plugins {
    kotlin("multiplatform") version "2.4.10"
    kotlin("plugin.serialization") version "2.4.10"
    id("org.jetbrains.dokka") version "2.1.0"
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
    `maven-publish`
    signing
    idea
}

val jdkVersions = providers.gradleProperty("JDK_VERSIONS").get().toInt()
val groupsIds = providers.gradleProperty("GROUPS_ID").get()
val artifactIds = providers.gradleProperty("ARTIFACT_ID").get()
val versions = providers.gradleProperty("VERSIONS").get()
val isSnapshot = providers.gradleProperty("SNAPSHOT").get().toBoolean()
val fullVersions = versions + "-" + if (isSnapshot) "SNAPSHOT" else "RELEASE"

val buildDir = file("./build")

group = groupsIds

// 1.0.0-SNAPSHOT   -   1.0.0-RELEASE
version = fullVersions

repositories {
    mavenCentral()
    maven { url = uri("https://repository.mingliqiye.com/repository/maven-releases/") }
    maven { url = uri("https://repository.mingliqiye.com/repository/maven-snapshots/") }
    maven { url = uri("https://repository.mingliqiye.com/repository/gradle-plugin-releases/") }
    maven { url = uri("https://repository.mingliqiye.com/repository/gradle-plugin-snapshots/") }
}

kotlin {
    withSourcesJar()

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    jvmToolchain(jdkVersions)
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(jdkVersions.toString()))
        }
    }
    androidNativeX64()
    androidNativeX86()
    androidNativeArm32()
    androidNativeArm64()
    iosX64()
    iosArm64()
    macosArm64()
    iosSimulatorArm64()
    watchosArm32()
    watchosArm64()
    watchosSimulatorArm64()
    watchosDeviceArm64()
    tvosArm64()
    tvosSimulatorArm64()
    linuxX64()
    linuxArm64()
    mingwX64 {
        compilations.getByName("main") {
            cinterops {
                create("iphlpapi") {
                    defFile(project.file("src/nativeInterop/cinterop/iphlpapi.def"))
                }
            }
        }
    }
    js {
        nodejs()
        binaries.library()
        generateTypeScriptDefinitions()
    }
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.oshai:kotlin-logging:8.0.7")
            api("org.jetbrains.kotlinx:kotlinx-io-core:0.9.3")
            api("org.jetbrains.kotlinx:kotlinx-datetime:0.9.1")
            api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
            api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
            api("com.mingliqiye.exception:mingli-exception:1.1.5-Final")
            api("io.ktor:ktor-client-core:3.6.3")
            api("io.ktor:ktor-network:3.6.3")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
        }
        jvmMain.dependencies {
            api("com.mingliqiye.utils.satoken:kotlinx-coroutines-satoken:1.0.0")
            implementation(kotlin("reflect"))
            api("com.mingliqiye.document:mingli-document-all:2.6.0")
            compileOnly("tools.jackson.module:jackson-module-kotlin:3.1.0")
            compileOnly("tools.jackson.core:jackson-databind:3.1.0")
            compileOnly("com.fasterxml.jackson.core:jackson-databind:2.21.0")
            compileOnly("com.fasterxml.jackson.module:jackson-module-kotlin:2.21.0")
            compileOnly("com.alibaba.fastjson2:fastjson2:2.0.66")
            compileOnly("com.google.code.gson:gson:2.13.2")
            compileOnly("org.springframework:spring-context:5.3.0")
            compileOnly("org.springframework.boot:spring-boot-autoconfigure:2.7.16")
            compileOnly("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.8")
            compileOnly("com.squareup.okhttp3:okhttp:5.3.2")
            compileOnly("com.mingliqiye.document:spring-boot4:2.8.1")
            compileOnly("org.mybatis:mybatis:3.5.19")
            compileOnly("com.baomidou:mybatis-plus-core:3.5.15")
            compileOnly("com.baomidou:mybatis-plus-extension:3.5.15")
            compileOnly("com.baomidou:mybatis-plus-jsqlparser:3.5.15")
            compileOnly("com.baomidou:mybatis-plus-spring:3.5.9")
            compileOnly(fileTree("lib"))
        }
        jvmTest.dependencies {
            implementation(kotlin("test-junit5"))
            implementation("org.junit.jupiter:junit-jupiter:5.12.2")
            implementation("tools.jackson.module:jackson-module-kotlin:3.1.0")
            implementation("tools.jackson.core:jackson-databind:3.1.0")
            implementation("com.fasterxml.jackson.core:jackson-databind:2.21.0")
            implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.21.0")
            implementation("com.alibaba.fastjson2:fastjson2:2.0.66")
            implementation("com.google.code.gson:gson:2.13.2")
            implementation("org.springframework:spring-context:5.3.39")
            implementation("org.springframework:spring-web:5.3.39")
            implementation("org.springframework.boot:spring-boot-test:2.7.16")
            implementation("org.springframework.boot:spring-boot-autoconfigure:2.7.16")
            implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.8")
            implementation("com.squareup.okhttp3:okhttp:5.3.2")
            implementation("com.mingliqiye.document:spring-boot4:2.8.1")
            implementation("org.mybatis:mybatis:3.5.19")
            implementation("com.baomidou:mybatis-plus-core:3.5.15")
            implementation("com.baomidou:mybatis-plus-extension:3.5.15")
            implementation("com.baomidou:mybatis-plus-jsqlparser:3.5.15")
            implementation("com.baomidou:mybatis-plus-spring:3.5.9")
        }
        jsMain.dependencies {
            api(kotlin("reflect"))
            implementation(npm("@js-joda/timezone", "3.2.1"))
        }
    }
}

tasks.register("publishing-windows") {
    description = "推送构建@Windows"
    group = "publishing"
    if (isSnapshot) {
        dependsOn("publishAllPublicationsToMingliqiyeSnapshotsRepository")
    } else {
        dependsOn("publishAllPublicationsToMingliqiyeReleasesRepository")
    }
}

tasks.register("publishing-macos") {
    description = "推送构建@MacOs"
    group = "publishing"
    if (isSnapshot) {
        dependsOn(
            "publishIosArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishIosX64PublicationToMingliqiyeSnapshotsRepository",
            "publishIosSimulatorArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishMacosArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishMacosX64PublicationToMingliqiyeSnapshotsRepository",
            "publishTvosArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishTvosX64PublicationToMingliqiyeSnapshotsRepository",
            "publishTvosSimulatorArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishWatchosArm32PublicationToMingliqiyeSnapshotsRepository",
            "publishWatchosArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishWatchosX64PublicationToMingliqiyeSnapshotsRepository",
            "publishWatchosSimulatorArm64PublicationToMingliqiyeSnapshotsRepository",
            "publishWatchosDeviceArm64PublicationToMingliqiyeSnapshotsRepository",
        )
    } else {
        dependsOn(
            "publishIosArm64PublicationToMingliqiyeReleasesRepository",
            "publishIosX64PublicationToMingliqiyeReleasesRepository",
            "publishIosSimulatorArm64PublicationToMingliqiyeReleasesRepository",
            "publishMacosArm64PublicationToMingliqiyeReleasesRepository",
            "publishMacosX64PublicationToMingliqiyeReleasesRepository",
            "publishTvosArm64PublicationToMingliqiyeReleasesRepository",
            "publishTvosX64PublicationToMingliqiyeReleasesRepository",
            "publishTvosSimulatorArm64PublicationToMingliqiyeReleasesRepository",
            "publishWatchosArm32PublicationToMingliqiyeReleasesRepository",
            "publishWatchosArm64PublicationToMingliqiyeReleasesRepository",
            "publishWatchosX64PublicationToMingliqiyeReleasesRepository",
            "publishWatchosSimulatorArm64PublicationToMingliqiyeReleasesRepository",
            "publishWatchosDeviceArm64PublicationToMingliqiyeReleasesRepository",
        )
    }
    doLast {
        println("publishing-windows $version ok !!!")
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

fun isOnPath(vararg names: String): Boolean {
    val path = System.getenv("PATH") ?: return false
    return path.split(File.pathSeparator).any { dir ->
        names.any { name -> File(dir, name).isFile }
    }
}

rootProject.plugins.withType<NodeJsPlugin> {
    rootProject.extensions.configure<NodeJsEnvSpec>("kotlinNodeJsSpec") { download = false }
}
rootProject.plugins.withType<YarnPlugin> {
    rootProject.extensions.configure<YarnRootEnvSpec>("kotlinYarnSpec") { download = false }
}

tasks.build {
    dependsOn("kotlinDocJar")
}

tasks.withType<org.gradle.jvm.tasks.Jar> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from("LICENSE") { into("META-INF") }
    from("NOTICE") { into("META-INF") }
    manifest {
        attributes(
            mapOf(
                "Specification-Title" to name,
                "Specification-Version" to version,
                "Specification-Vendor" to "minglipro",
                "Specification-Build-Time" to
                    LocalDateTime
                        .now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSS")),
                "Specification-Package" to groupsIds,
                "Specification-Build-Number" to "1",
                "Specification-Build-Toolchain-Jvm" to jdkVersions,
                "Specification-Build-OS" to System.getProperty("os.name"),
                "Specification-Build-Java" to System.getProperty("java.version"),
                "Specification-Build-Java-Vendor" to System.getProperty("java.vendor"),
                "Specification-Build-Java-Vendor-URL" to System.getProperty("java.vendor.url"),
                "Implementation-Title" to name,
                "Implementation-Version" to version,
                "Implementation-Package" to groupsIds,
                "Implementation-Vendor" to "minglipro",
                "Implementation-Build-Time" to
                    LocalDateTime
                        .now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSS")),
            ),
        )
    }
}

tasks.register<Jar>("kotlinDocJar") {
    group = "build"
    archiveClassifier.set("kotlindoc")
    dependsOn("dokkaGeneratePublicationHtml")
    from(buildDir.resolve("dokka/html"))
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        // 文档 jar 是同一个物理文件，只能挂到根发布（kotlinMultiplatform）。
        // 如果所有 target 发布都挂它，signing 会为每个发布生成 Sign 任务，并都去写同一个
        // ...-kotlindoc.jar.asc，触发 Gradle 的 overlapping outputs / implicit dependency 校验失败。
        if (name == "kotlinMultiplatform") {
            artifact(tasks.named("kotlinDocJar"))
        }
        pom {
            name = "mingli-utils-kmp"
            url = "https://mingli-utils-kmp.mingliqiye.com"
            description = "一个kotlin多平台工具库"
            licenses {
                license {
                    name = "The Apache License, Version 2.0"
                    url = "http://www.apache.org/licenses/LICENSE-2.0.txt"
                }
            }
            developers {
                developer {
                    id = "minglipro"
                    name = "mingli"
                    email = "minglipro@163.com"
                }
            }
            scm {
                connection = "scm:git:https://github.com/minglipro/mingli-utils-kmp.git"
                developerConnection = "scm:git:https://github.com/minglipro/mingli-utils-kmp.git"
                url = "https://github.com/minglipro/mingli-utils-kmp"
            }
            issueManagement {
                url = "https://github.com/mingli-utils-kmp/issues"
                system.set("GitHub")
            }
        }
    }
    signing {
        sign(publishing.publications)
    }
}

val repoUser = System.getenv("MAVEN_REPO_USER")
val repoPass = System.getenv("MAVEN_REPO_PASS")

publishing {
    repositories {
        maven {
            name = "MingliqiyeReleases"
            url = uri("https://repository.mingliqiye.com/repository/maven-releases/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                releasesOnly()
            }
        }
        maven {
            name = "MingliqiyeSnapshots"
            url = uri("https://repository.mingliqiye.com/repository/maven-snapshots/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                snapshotsOnly()
            }
        }
        maven {
            name = "MingliqiyeGradlePluginReleases"
            url = uri("https://repository.mingliqiye.com/repository/gradle-plugin-releases/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                releasesOnly()
            }
        }
        maven {
            name = "MingliqiyeGradlePluginSnapshots"
            url = uri("https://repository.mingliqiye.com/repository/gradle-plugin-snapshots/")
            credentials {
                username = repoUser
                password = repoPass
            }
            mavenContent {
                snapshotsOnly()
            }
        }
    }
}

val gpgPrivateKey = System.getenv("GPG_PRIVATE_KEY")?.replace("\r\n", "\n")
val gpgPassphrase: String? = System.getenv("GPG_PASSPHRASE")

signing {
    if (!gpgPrivateKey.isNullOrBlank()) {
        useInMemoryPgpKeys(gpgPrivateKey, gpgPassphrase ?: "")
    } else {
        useGpgCmd()
    }
}
