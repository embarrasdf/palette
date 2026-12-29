package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import com.embarrasdf.palette.theme.semantic.dimension.PaddingValuesToken
import com.embarrasdf.palette.theme.semantic.dimension.PaddingValuesTokenSet
import com.embarrasdf.palette.theme.semantic.dimension.toPaddingValues
import com.embarrasdf.palette.theme.semantic.shape.ShapeToken
import com.embarrasdf.palette.theme.semantic.shape.toShape
import com.embarrasdf.palette.components.core.ButtonStyle as ComponentButtonStyle
import com.embarrasdf.palette.components.core.SurfaceStyle as ComponentSurfaceStyle

data class ButtonStyleTokenSet(
    val containerColor: ColorToken,
    val shape: ShapeToken,
    val borderStyle: BorderStyleToken?,
    val contentPadding: PaddingValuesTokenSet = PaddingValuesToken.Wide.default,
)

@Composable
fun ButtonStyleTokenSet.toComponentStyle(): ComponentButtonStyle = ComponentButtonStyle(
    surfaceStyle = ComponentSurfaceStyle(
        shape = shape.toShape(),
        color = containerColor.toColor(),
        borderStyle = borderStyle?.resolve(),
        indication = PaletteTheme.semantic.indication,
        disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
        disabledContainerAlpha = PaletteTheme.semantic.color.disabledContainerAlpha,
    ),
    contentPadding = contentPadding.toPaddingValues(),
)
