package com.embarrasdf.palette.theme.primitive

import androidx.compose.runtime.Immutable
import com.embarrasdf.palette.theme.platform.Platform
import androidx.compose.ui.text.font.FontFamily as ComposeFontFamily

/**
 * A key into [PrimitiveTokens.fontFamily].
 *
 * [Generic] families are resolved by the platform and are only available on the platforms listed in
 * [Generic.supportedPlatforms]. [Imported] families are backed by font files added at runtime (see
 * [com.embarrasdf.palette.theme.control.ThemeController.importFonts]) and are available everywhere.
 */
@Immutable
sealed interface FontFamily {
    val name: String

    fun isSupportedOn(platform: Platform): Boolean

    sealed class Generic(
        override val name: String,
        val supportedPlatforms: Set<Platform>,
    ) : FontFamily {
        override fun isSupportedOn(platform: Platform): Boolean = platform in supportedPlatforms
    }

    // Web has no system fonts: everything except Default falls back to Compose's single bundled
    // font, so the other generic families are indistinguishable from Default there.
    data object Default : Generic("Default", Platform.entries.toSet())
    data object Monospace : Generic("Monospace", NativePlatforms)
    data object SansSerif : Generic("SansSerif", NativePlatforms)
    data object Serif : Generic("Serif", NativePlatforms)
    data object Cursive : Generic("Cursive", NativePlatforms)

    @Immutable
    data class Imported(override val name: String) : FontFamily {
        override fun isSupportedOn(platform: Platform): Boolean = true
    }

    companion object {
        val generic: List<Generic> = listOf(Default, Monospace, SansSerif, Serif, Cursive)

        fun genericOrNull(name: String): Generic? = generic.firstOrNull { it.name == name }
    }
}

private val NativePlatforms: Set<Platform> = Platform.entries.toSet() - Platform.Web

val FontFamily.isSupported: Boolean
    get() = isSupportedOn(Platform.current)

fun FontFamily.Generic.toComposeFontFamily(): ComposeFontFamily {
    return when (this) {
        FontFamily.Default -> ComposeFontFamily.Default
        FontFamily.Monospace -> ComposeFontFamily.Monospace
        FontFamily.SansSerif -> ComposeFontFamily.SansSerif
        FontFamily.Serif -> ComposeFontFamily.Serif
        FontFamily.Cursive -> ComposeFontFamily.Cursive
    }
}

fun ComposeFontFamily.toFontFamily(): FontFamily.Generic {
    return when (this) {
        ComposeFontFamily.Default -> FontFamily.Default
        ComposeFontFamily.Monospace -> FontFamily.Monospace
        ComposeFontFamily.SansSerif -> FontFamily.SansSerif
        ComposeFontFamily.Serif -> FontFamily.Serif
        ComposeFontFamily.Cursive -> FontFamily.Cursive
        else -> throw IllegalArgumentException("Unknown FontFamily: $this")
    }
}
