package com.embarrasdf.palette.theme.semantic.layout

import com.embarrasdf.palette.theme.semantic.spacing.Spacing

/** The editable layout tokens. Resolved through `PaletteTheme.semantic.layout` as a [Layout]. */
data class SemanticLayout(
    val edgeSlot: Map<EdgeSlotToken, EdgeSlotTokenSet> =
        EdgeSlotToken.entries.associateWith { it.default },
) {
    fun withEdgeSlot(
        token: EdgeSlotToken,
        tokenSet: EdgeSlotTokenSet,
    ): SemanticLayout = copy(edgeSlot = edgeSlot + (token to tokenSet))
}

fun SemanticLayout.resolve(spacing: Spacing): Layout {
    fun edgeSlot(token: EdgeSlotToken) = token.tokenSet(this).toEdgeSlotStyle(spacing)
    return Layout(
        edgeSlot = EdgeSlots(
            inline = InlineSlots(default = edgeSlot(InlineSlotToken.Default)),
            stacked = StackedSlots(
                default = edgeSlot(StackedSlotToken.Default),
                label = edgeSlot(StackedSlotToken.Label),
            ),
        ),
    )
}
