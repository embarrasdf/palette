package com.embarrasdf.palette.theme.semantic.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.theme.semantic.LocalSemanticTokens
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken

/**
 * How content is placed on an edge of other content, by the role it plays. The edge itself is a component's
 * choice (see `EdgePlacementTokenSet`); these tokens only set the alignment along the edge and the spacing.
 */
enum class EdgeSlotToken(val default: EdgeSlotTokenSet) {
    /** Content beside the main content, such as an icon or toggle next to a text field's text. */
    Inline(EdgeSlotTokenSet(alignment = EdgeAlignment.Center, spacing = SpacingToken.Small)),

    /** Content above or below the main content, such as a label or supporting text. */
    Stacked(EdgeSlotTokenSet(alignment = EdgeAlignment.Center, spacing = SpacingToken.XS)),
}

fun EdgeSlotToken.tokenSet(layout: SemanticLayout): EdgeSlotTokenSet = layout.edgeSlot.getValue(this)

@Composable
@ReadOnlyComposable
fun EdgeSlotToken.tokenSet(): EdgeSlotTokenSet = tokenSet(LocalSemanticTokens.current.layout)

@Composable
fun EdgeSlotToken.toEdgeSlotStyle(): EdgeSlotStyle = tokenSet().toEdgeSlotStyle()
