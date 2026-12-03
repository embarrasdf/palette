package com.embarrasdf.palette.theme.primitive.font

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import java.io.File

// Android can't create a Typeface from bytes, so the font is written to the app's cache directory
// (which Android sets as java.io.tmpdir). The file name is derived from the identity, so importing
// the same file again reuses it.
internal actual fun createFont(
    identity: String,
    bytes: ByteArray,
    weight: FontWeight,
    style: FontStyle,
    variationSettings: FontVariation.Settings,
): Font {
    val directory = File(System.getProperty("java.io.tmpdir"), "palette-fonts").apply { mkdirs() }
    val file = File(directory, identity.replace(UnsafeFileNameChars, "_"))
    if (!file.exists() || file.length() != bytes.size.toLong()) {
        file.writeBytes(bytes)
    }
    return Font(
        file = file,
        weight = weight,
        style = style,
        variationSettings = variationSettings,
    )
}

private val UnsafeFileNameChars = Regex("[^A-Za-z0-9._-]")
