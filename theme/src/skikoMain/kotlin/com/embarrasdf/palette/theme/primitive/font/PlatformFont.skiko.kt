package com.embarrasdf.palette.theme.primitive.font

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

internal actual fun createFont(
    identity: String,
    bytes: ByteArray,
    weight: FontWeight,
    style: FontStyle,
    variationSettings: FontVariation.Settings,
): Font = androidx.compose.ui.text.platform.Font(
    identity = "$identity-${weight.weight}-$style",
    data = bytes,
    weight = weight,
    style = style,
    variationSettings = variationSettings,
)
