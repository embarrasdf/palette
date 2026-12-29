package com.embarrasdf.palette.theme.semantic.layout

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.spacing.Spacing
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken
import com.embarrasdf.palette.theme.semantic.spacing.toSpacing

data class EdgeSlotTokenSet(
    val alignment: EdgeAlignment,
    val spacing: SpacingToken,
)

fun EdgeSlotTokenSet.toEdgeSlotStyle(spacingScale: Spacing): EdgeSlotStyle = EdgeSlotStyle(
    alignment = alignment,
    spacing = spacing.toSpacing(spacingScale),
)

@Composable
fun EdgeSlotTokenSet.toEdgeSlotStyle(): EdgeSlotStyle = toEdgeSlotStyle(PaletteTheme.semantic.dimension.spacing)
