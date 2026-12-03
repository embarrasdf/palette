package com.embarrasdf.palette.theme.primitive.font

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontVariation
import com.embarrasdf.palette.theme.primitive.FontFamily
import androidx.compose.ui.text.font.FontFamily as ComposeFontFamily
import androidx.compose.ui.text.font.FontStyle as ComposeFontStyle
import androidx.compose.ui.text.font.FontWeight as ComposeFontWeight

/** A TrueType (`.ttf`) or OpenType (`.otf`) font file, e.g. one downloaded from Google Fonts. */
class FontFile(
    val name: String,
    val bytes: ByteArray,
)

data class FontImportResult(
    /** The families that were added or extended, in the order they first appeared in the input. */
    val fontFamilies: List<FontFamily.Imported>,
    val failures: List<FontImportFailure>,
)

data class FontImportFailure(
    val fileName: String,
    val reason: String,
)

/**
 * Reads [files] and groups them into font families by the family name embedded in each file. Each
 * file is registered with the weight and style it declares, so importing every file of a family
 * (e.g. `Inter-Regular.ttf`, `Inter-Bold.ttf`, `Inter-Italic.ttf`) yields a single family that
 * supports all of them. Variable fonts with a weight axis are registered once per standard weight
 * (100, 200, …, 900) within the axis range.
 *
 * Fonts are merged into any [existing] family of the same name.
 */
internal fun importFontFamilies(
    files: List<FontFile>,
    existing: Map<FontFamily, ComposeFontFamily>,
): ImportedFontFamilies {
    val fontsByFamily = linkedMapOf<FontFamily.Imported, MutableList<Font>>()
    val failures = mutableListOf<FontImportFailure>()
    for (file in files) {
        val metadata = try {
            parseFontFileMetadata(file.bytes)
        } catch (e: FontFormatException) {
            failures += FontImportFailure(fileName = file.name, reason = e.message.orEmpty())
            continue
        }
        val family = FontFamily.Imported(metadata.familyName)
        fontsByFamily.getOrPut(family) { mutableListOf() } += createFonts(file, metadata)
    }
    val composeFontFamilies = fontsByFamily.mapValues { (family, fonts) ->
        val existingFonts = (existing[family] as? FontListFontFamily)?.fonts.orEmpty()
        ComposeFontFamily(existingFonts + fonts)
    }
    return ImportedFontFamilies(
        composeFontFamilies = composeFontFamilies,
        result = FontImportResult(
            fontFamilies = fontsByFamily.keys.toList(),
            failures = failures,
        ),
    )
}

internal class ImportedFontFamilies(
    val composeFontFamilies: Map<FontFamily.Imported, ComposeFontFamily>,
    val result: FontImportResult,
)

private fun createFonts(
    file: FontFile,
    metadata: FontFileMetadata,
): List<Font> {
    val identity = buildString {
        append(metadata.familyName)
        metadata.subfamilyName?.let { append('-').append(it) }
        append('-').append(file.bytes.size)
        append('-').append(file.bytes.contentHashCode().toUInt().toString(16))
    }
    val style = if (metadata.isItalic) ComposeFontStyle.Italic else ComposeFontStyle.Normal
    val weightAxis = metadata.weightAxis
    if (weightAxis == null) {
        return listOf(
            createFont(
                identity = identity,
                bytes = file.bytes,
                weight = ComposeFontWeight(metadata.weight),
                style = style,
                variationSettings = FontVariation.Settings(),
            ),
        )
    }
    return StandardWeights.filter { it in weightAxis }.ifEmpty { listOf(metadata.weight) }.map { weight ->
        createFont(
            identity = identity,
            bytes = file.bytes,
            weight = ComposeFontWeight(weight),
            style = style,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
        )
    }
}

private val StandardWeights = (100..900 step 100).toList()
