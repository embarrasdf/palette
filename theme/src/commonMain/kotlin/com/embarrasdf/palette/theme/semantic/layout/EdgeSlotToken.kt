package com.embarrasdf.palette.theme.semantic.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.theme.semantic.LocalSemanticTokens

/**
 * How content is placed on an edge of other content, by the role it plays. Each axis has its own token type,
 * [InlineSlotToken] beside the content and [StackedSlotToken] above or below it, so a role can't be used on an
 * edge it wasn't designed for. The edge itself is a component's choice (see `EdgePlacementTokenSet`); these
 * tokens only set the alignment along the edge and the spacing.
 */
sealed interface EdgeSlotToken {
    val name: String
    val default: EdgeSlotTokenSet

    companion object {
        val entries: List<EdgeSlotToken>
            get() = InlineSlotToken.entries + StackedSlotToken.entries
    }
}

fun EdgeSlotToken.tokenSet(layout: SemanticLayout): EdgeSlotTokenSet = layout.edgeSlot.getValue(this)

@Composable
@ReadOnlyComposable
fun EdgeSlotToken.tokenSet(): EdgeSlotTokenSet = tokenSet(LocalSemanticTokens.current.layout)

@Composable
fun EdgeSlotToken.toEdgeSlotStyle(): EdgeSlotStyle = tokenSet().toEdgeSlotStyle()
