package com.embarrasdf.palette.theme.semantic.dimension

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.spacing.Spacing
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken

enum class PaddingValuesToken(val default: PaddingValuesTokenSet) {
    Wide(
        PaddingValuesTokenSet(
            start = SpacingToken.Large,
            top = SpacingToken.Small,
            end = SpacingToken.Large,
            bottom = SpacingToken.Small,
        ),
    ),
}

fun PaddingValuesToken.tokenSet(scheme: PaddingScheme): PaddingValuesTokenSet = scheme.tokenSet(this)

fun PaddingValuesToken.toPaddingValues(
    scheme: PaddingScheme,
    spacing: Spacing,
): PaddingValues = tokenSet(scheme).toPaddingValues(spacing)

@Composable
fun PaddingValuesToken.toPaddingValues(): PaddingValues = toPaddingValues(
    scheme = PaletteTheme.semantic.dimension.padding,
    spacing = PaletteTheme.semantic.dimension.spacing,
)
