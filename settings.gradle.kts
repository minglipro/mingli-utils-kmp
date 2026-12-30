plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":ksp-processor")

val artifactIds = settings.extra["ARTIFACT_ID"] as String
rootProject.name = artifactIds

val versions = providers.gradleProperty("VERSIONS").get()
val isSnapshot = providers.gradleProperty("SNAPSHOT").get().toBoolean()
val fullVersions = versions + "-" + if (isSnapshot) "SNAPSHOT" else "RELEASE"

rootProject.name = "$artifactIds-$fullVersions"
