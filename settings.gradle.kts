pluginManagement {
    val embarrasdfGradlePluginsVersion = file("gradle/libs.versions.toml").readLines()
        .first { it.startsWith("embarrasdf-gradle-plugins") }
        .substringAfter('"').substringBefore('"')
    plugins {
        id("com.embarrasdf.gradle.plugin.settings") version embarrasdfGradlePluginsVersion
    }
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://central.sonatype.com/repository/maven-snapshots/")
    }
}

plugins {
    id("com.embarrasdf.gradle.plugin.settings")
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
        maven("https://central.sonatype.com/repository/maven-snapshots/")
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "palette"

// The Compose desktop artifacts named after the machine's platform differ between Linux, which writes
// the lockfiles in CI, and macOS. Locking them would fail the build everywhere but Linux.
gradle.lifecycle.beforeProject {
    dependencyLocking {
        ignoredDependencies.add("org.jetbrains.compose.desktop:desktop-jvm-*")
        ignoredDependencies.add("org.jetbrains.skiko:skiko-awt-runtime-*")
    }
}

include(":app:androidApp")
include(":app:baseline-profile")
include(":app:benchmark")
include(":app:composeApp")
include(":app:desktopApp")
include(":app:uiautomator-fixtures")
include(":app:webApp")
include(":components")
include(":components:android-test")
include(":components:baseline-profile")
include(":components:demo")
include(":formats")
include(":formats:baseline-profile")
include(":formats:demo")
include(":modifiers")
include(":modifiers:android-test")
include(":modifiers:baseline-profile")
include(":modifiers:demo")
include(":navigation")
include(":static-analysis-rules")
include(":testing")
include(":theme")
include(":theme:components")
include(":theme:components:navigation3")

val localPropsFile = rootDir.resolve("local.properties").takeIf { it.exists() }
val localProps = java.util.Properties().apply {
    localPropsFile?.inputStream()?.use { load(it) }
}

val includeLogging = localProps.getProperty("includeLogging")?.toBoolean() ?: false
if (includeLogging && file("../logging").exists()) {
    includeBuild("../logging") {
        dependencySubstitution {
            substitute(module("com.embarrasdf.logging:logger-api")).using(project(":logger-api"))
            substitute(module("com.embarrasdf.logging:logger-impl")).using(project(":logger-impl"))
            substitute(module("com.embarrasdf.logging:loggable")).using(project(":loggable"))
        }
    }
}

val includeTrace = localProps.getProperty("includeTrace")?.toBoolean() ?: false
if (includeTrace && file("../trace").exists()) {
    includeBuild("../trace") {
        dependencySubstitution {
            substitute(module("com.embarrasdf.trace:trace")).using(project(":trace"))
        }
    }
}

val includeUievent = localProps.getProperty("includeUievent")?.toBoolean() ?: false
if (includeUievent && file("../uievent").exists()) {
    includeBuild("../uievent") {
        dependencySubstitution {
            substitute(module("com.embarrasdf.uievent:uievent")).using(project(":uievent"))
        }
    }
}
