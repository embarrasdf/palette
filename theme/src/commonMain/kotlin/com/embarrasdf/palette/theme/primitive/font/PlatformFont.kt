package com.embarrasdf.palette.theme.primitive.font

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

/**
 * Creates a [Font] from the raw bytes of a font file. [identity] must be unique per file and stable
 * across calls for the same bytes.
 */
internal expect fun createFont(
    identity: String,
    bytes: ByteArray,
    weight: FontWeight,
    style: FontStyle,
    variationSettings: FontVariation.Settings,
): Font
