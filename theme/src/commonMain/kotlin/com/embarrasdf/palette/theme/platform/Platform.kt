package com.embarrasdf.palette.theme.platform

/**
 * The platforms Palette runs on. Used to declare platform-specific capabilities (e.g. which
 * [com.embarrasdf.palette.theme.primitive.FontFamily]s render correctly) as data in common code,
 * so only the detection of the current platform needs an `expect`/`actual`.
 */
enum class Platform {
    Android,
    Desktop,
    Ios,
    Web,
    ;

    companion object {
        val current: Platform
            get() = currentPlatform
    }
}

internal expect val currentPlatform: Platform
