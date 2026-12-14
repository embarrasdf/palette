package com.embarrasdf.palette.theme.component.core

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.TextFieldDecorationStyle
import com.embarrasdf.palette.theme.component.layout.EdgeLayoutStyleTokenSet
import com.embarrasdf.palette.theme.component.layout.toEdgeLayoutStyle
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import com.embarrasdf.palette.theme.semantic.dimension.PaddingValuesTokenSet
import com.embarrasdf.palette.theme.semantic.dimension.toPaddingValues
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken

data class TextFieldDecorationTokenSet(
    val borderColor: ColorToken = ColorToken.Outline,
    val borderWidth: Dp = 1.dp,
    val contentPadding: PaddingValuesTokenSet = PaddingValuesTokenSet(all = SpacingToken.Small),
    val edgeLayout: EdgeLayoutStyleTokenSet = EdgeLayoutStyleTokenSet(),
)

@Composable
fun TextFieldDecorationTokenSet.toComponentStyle(): TextFieldDecorationStyle = TextFieldDecorationStyle(
    borderStroke = BorderStroke(width = borderWidth, color = borderColor.toColor()),
    contentPadding = contentPadding.toPaddingValues(),
    edgeLayoutStyle = edgeLayout.toEdgeLayoutStyle(),
)
