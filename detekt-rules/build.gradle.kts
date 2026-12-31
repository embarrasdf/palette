plugins {
    id(libs.plugins.embarrasdf.jvm.library.get().pluginId)
}

dependencies {
    compileOnly(libs.detekt.api)

    testImplementation(kotlin("test"))
    testImplementation(libs.detekt.api)
    testImplementation(libs.detekt.test)
}
