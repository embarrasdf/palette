package com.embarrasdf.palette.theme.component.layout

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.layout.EdgeSlotToken

/** The semantic slot each of an `EdgeLayout`'s edges uses. */
data class EdgeLayoutStyleTokenSet(
    val leading: EdgeSlotToken = EdgeSlotToken.Inline,
    val trailing: EdgeSlotToken = EdgeSlotToken.Inline,
    val top: EdgeSlotToken = EdgeSlotToken.Stacked,
    val bottom: EdgeSlotToken = EdgeSlotToken.Stacked,
)

@Composable
fun EdgeLayoutStyleTokenSet.toEdgeLayoutStyle(): EdgeLayoutStyle {
    val edgeSlot = PaletteTheme.semantic.layout.edgeSlot
    return EdgeLayoutStyle(
        leading = edgeSlot[leading],
        trailing = edgeSlot[trailing],
        top = edgeSlot[top],
        bottom = edgeSlot[bottom],
    )
}
