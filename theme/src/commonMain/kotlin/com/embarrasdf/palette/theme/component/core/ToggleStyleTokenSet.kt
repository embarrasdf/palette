package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.core.ToggleStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.dimension.SizeToken
import com.embarrasdf.palette.theme.semantic.dimension.toSize
import com.embarrasdf.palette.theme.semantic.interaction.IndicationToken
import com.embarrasdf.palette.theme.semantic.interaction.toIndication

data class ToggleStyleTokenSet(
    val indication: IndicationToken = IndicationToken.Default,
    val minTouchTargetSize: SizeToken = SizeToken.TouchTargetMin,
)

@Composable
fun ToggleStyleTokenSet.toComponentStyle(): ToggleStyle = ToggleStyle(
    indication = indication.toIndication(),
    disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
    minTouchTargetSize = minTouchTargetSize.toSize(),
)
