package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.core.ToggleStyle
import com.embarrasdf.palette.theme.PaletteTheme

data class ToggleStyleTokenSet(
    /** The button drawn behind the toggle's content, or null for just the content. */
    val container: ButtonStyleToken? = null,
)

@Composable
fun ToggleStyleTokenSet.toComponentStyle(): ToggleStyle = ToggleStyle(
    container = container?.resolve(),
    indication = PaletteTheme.semantic.indication,
    disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
)
