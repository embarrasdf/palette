package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.SolidColor
import com.embarrasdf.palette.components.core.TextFieldStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor

data class TextFieldStyleTokenSet(
    val textStyle: TextStyleToken,
    val cursorColor: ColorToken,
    val decoration: TextFieldDecorationTokenSet = TextFieldDecorationTokenSet(),
)

@Composable
fun TextFieldStyleTokenSet.toComponentStyle(): TextFieldStyle = TextFieldStyle(
    textStyle = textStyle.resolve(),
    cursorBrush = SolidColor(cursorColor.toColor()),
    decorationStyle = decoration.toComponentStyle(),
    disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
)
