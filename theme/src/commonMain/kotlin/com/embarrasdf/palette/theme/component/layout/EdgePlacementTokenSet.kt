package com.embarrasdf.palette.theme.component.layout

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.EdgePlacement
import com.embarrasdf.palette.theme.semantic.layout.InlineSlotToken
import com.embarrasdf.palette.theme.semantic.layout.StackedSlotToken
import com.embarrasdf.palette.theme.semantic.layout.toEdgeSlotStyle

/** The edges content can sit on beside the main content, which take an [InlineSlotToken]. */
enum class InlineEdge(val edge: Edge) {
    Leading(Edge.Leading),
    Trailing(Edge.Trailing),
}

/** The edges content can sit on above or below the main content, which take a [StackedSlotToken]. */
enum class StackedEdge(val edge: Edge) {
    Top(Edge.Top),
    Bottom(Edge.Bottom),
}

/**
 * A component's choice of edge for a piece of content, with the semantic slot that styles it. The edge decides
 * which slot tokens are allowed: an [Inline] placement takes an [InlineSlotToken], a [Stacked] one a
 * [StackedSlotToken].
 */
sealed interface EdgePlacementTokenSet {
    val edge: Edge

    data class Inline(
        val inlineEdge: InlineEdge,
        val slot: InlineSlotToken = InlineSlotToken.Default,
    ) : EdgePlacementTokenSet {
        override val edge: Edge get() = inlineEdge.edge
    }

    data class Stacked(
        val stackedEdge: StackedEdge,
        val slot: StackedSlotToken = StackedSlotToken.Default,
    ) : EdgePlacementTokenSet {
        override val edge: Edge get() = stackedEdge.edge
    }
}

/**
 * This placement moved to [edge]. On the same axis the slot is kept; on the other axis it becomes that axis's
 * `Default` slot, since the current one doesn't apply there.
 */
fun EdgePlacementTokenSet.withEdge(edge: Edge): EdgePlacementTokenSet = when (edge) {
    Edge.Leading, Edge.Trailing -> {
        val inlineEdge = if (edge == Edge.Leading) InlineEdge.Leading else InlineEdge.Trailing
        when (this) {
            is EdgePlacementTokenSet.Inline -> copy(inlineEdge = inlineEdge)
            is EdgePlacementTokenSet.Stacked -> EdgePlacementTokenSet.Inline(inlineEdge = inlineEdge)
        }
    }
    Edge.Top, Edge.Bottom -> {
        val stackedEdge = if (edge == Edge.Top) StackedEdge.Top else StackedEdge.Bottom
        when (this) {
            is EdgePlacementTokenSet.Stacked -> copy(stackedEdge = stackedEdge)
            is EdgePlacementTokenSet.Inline -> EdgePlacementTokenSet.Stacked(stackedEdge = stackedEdge)
        }
    }
}

@Composable
fun EdgePlacementTokenSet.toEdgePlacement(): EdgePlacement = EdgePlacement(
    edge = edge,
    slotStyle = when (this) {
        is EdgePlacementTokenSet.Inline -> slot.toEdgeSlotStyle()
        is EdgePlacementTokenSet.Stacked -> slot.toEdgeSlotStyle()
    },
)
