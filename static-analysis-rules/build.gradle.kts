plugins {
    id(libs.plugins.embarrasdf.static.analysis.rules.get().pluginId)
}

dependencies {
    testImplementation(kotlin("test"))
}
