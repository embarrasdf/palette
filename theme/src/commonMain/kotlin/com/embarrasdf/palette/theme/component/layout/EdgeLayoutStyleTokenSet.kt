package com.embarrasdf.palette.theme.component.layout

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.layout.InlineSlotToken
import com.embarrasdf.palette.theme.semantic.layout.StackedSlotToken

/** The semantic slot each of an `EdgeLayout`'s edges uses: inline beside the content, stacked above and below. */
data class EdgeLayoutStyleTokenSet(
    val leading: InlineSlotToken = InlineSlotToken.Default,
    val trailing: InlineSlotToken = InlineSlotToken.Default,
    val top: StackedSlotToken = StackedSlotToken.Default,
    val bottom: StackedSlotToken = StackedSlotToken.Default,
)

@Composable
fun EdgeLayoutStyleTokenSet.toEdgeLayoutStyle(): EdgeLayoutStyle {
    val edgeSlot = PaletteTheme.semantic.layout.edgeSlot
    return EdgeLayoutStyle(
        leading = edgeSlot.inline[leading],
        trailing = edgeSlot.inline[trailing],
        top = edgeSlot.stacked[top],
        bottom = edgeSlot.stacked[bottom],
    )
}
