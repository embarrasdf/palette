plugins {
    alias(libs.plugins.embarrasdf.format)
    alias(libs.plugins.embarrasdf.github.release)
    alias(libs.plugins.embarrasdf.static.analysis)
}

val detektRules = projects.detektRules

subprojects {
    plugins.withId("dev.detekt") {
        if (path != detektRules.path) {
            dependencies.add("detektPlugins", detektRules)
        }
    }
    plugins.withId("app.cash.paparazzi") {
        // Defer until afterEvaluate so that testImplementation is created by Android plugin.
        afterEvaluate {
            dependencies.constraints {
                add("testImplementation", libs.guava) {
                    attributes {
                        attribute(
                            TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
                            objects.named(TargetJvmEnvironment::class.java, TargetJvmEnvironment.STANDARD_JVM),
                        )
                    }
                    because(
                        "LayoutLib and sdk-common depend on Guava's -jre published variant." +
                            "See https://github.com/cashapp/paparazzi/issues/906.",
                    )
                }
            }
        }
    }
}

githubRelease {
    githubToken = System.getenv("GITHUB_TOKEN")
    repository = "embarrasdf/palette"
    enabled = !version.toString().endsWith("SNAPSHOT")
    newTagRevision = System.getenv("GITHUB_SHA")
}

tasks.register("generateAllBaselineProfiles") {
    group = "Baseline Profile"
    description = "Generates baseline profiles for app, components, and modifiers"

    dependsOn(
        "${projects.app.baselineProfile.path}:generateBaselineProfile",
        "${projects.components.baselineProfile.path}:generateBaselineProfile",
        "${projects.formats.baselineProfile.path}:generateBaselineProfile",
        "${projects.modifiers.baselineProfile.path}:generateBaselineProfile",
    )
}
