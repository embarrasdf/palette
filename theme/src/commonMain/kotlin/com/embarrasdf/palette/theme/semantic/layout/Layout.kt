package com.embarrasdf.palette.theme.semantic.layout

import com.embarrasdf.palette.components.layout.EdgeSlotStyle

/** Resolved layout tokens, from `PaletteTheme.semantic.layout`. */
data class Layout(
    val edgeSlot: EdgeSlots,
)

data class EdgeSlots(
    val inline: EdgeSlotStyle,
    val stacked: EdgeSlotStyle,
) {
    operator fun get(token: EdgeSlotToken): EdgeSlotStyle = when (token) {
        EdgeSlotToken.Inline -> inline
        EdgeSlotToken.Stacked -> stacked
    }
}
