package com.embarrasdf.palette.theme.semantic.layout

import com.embarrasdf.palette.components.layout.EdgeSlotStyle

/** Resolved layout tokens, from `PaletteTheme.semantic.layout`. */
data class Layout(
    val edgeSlot: EdgeSlots,
)

data class EdgeSlots(
    val inline: InlineSlots,
    val stacked: StackedSlots,
) {
    operator fun get(token: EdgeSlotToken): EdgeSlotStyle = when (token) {
        is InlineSlotToken -> inline[token]
        is StackedSlotToken -> stacked[token]
    }
}

/** Resolved [InlineSlotToken]s. */
data class InlineSlots(
    val default: EdgeSlotStyle,
) {
    operator fun get(token: InlineSlotToken): EdgeSlotStyle = when (token) {
        InlineSlotToken.Default -> default
    }
}

/** Resolved [StackedSlotToken]s. */
data class StackedSlots(
    val default: EdgeSlotStyle,
    val label: EdgeSlotStyle,
) {
    operator fun get(token: StackedSlotToken): EdgeSlotStyle = when (token) {
        StackedSlotToken.Default -> default
        StackedSlotToken.Label -> label
    }
}
