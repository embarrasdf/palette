package com.embarrasdf.palette.theme.component.layout

import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.theme.semantic.layout.InlineSlotToken
import com.embarrasdf.palette.theme.semantic.layout.StackedSlotToken
import kotlin.test.Test
import kotlin.test.assertEquals

class EdgePlacementTokenSetTest {

    @Test
    fun edgeMapsTheTypedEdgeToItsEdge() {
        assertEquals(Edge.Leading, EdgePlacementTokenSet.Inline(inlineEdge = InlineEdge.Leading).edge)
        assertEquals(Edge.Trailing, EdgePlacementTokenSet.Inline(inlineEdge = InlineEdge.Trailing).edge)
        assertEquals(Edge.Top, EdgePlacementTokenSet.Stacked(stackedEdge = StackedEdge.Top).edge)
        assertEquals(Edge.Bottom, EdgePlacementTokenSet.Stacked(stackedEdge = StackedEdge.Bottom).edge)
    }

    @Test
    fun withEdgeOnTheSameAxisKeepsTheSlot() {
        val placement = EdgePlacementTokenSet.Inline(inlineEdge = InlineEdge.Trailing, slot = InlineSlotToken.Default)
        assertEquals(
            EdgePlacementTokenSet.Inline(inlineEdge = InlineEdge.Leading, slot = InlineSlotToken.Default),
            placement.withEdge(Edge.Leading),
        )
    }

    @Test
    fun withEdgeOnTheOtherAxisUsesThatAxissDefaultSlot() {
        val inline = EdgePlacementTokenSet.Inline(inlineEdge = InlineEdge.Trailing)
        assertEquals(
            EdgePlacementTokenSet.Stacked(stackedEdge = StackedEdge.Top, slot = StackedSlotToken.Default),
            inline.withEdge(Edge.Top),
        )
        val stacked = EdgePlacementTokenSet.Stacked(stackedEdge = StackedEdge.Bottom)
        assertEquals(
            EdgePlacementTokenSet.Inline(inlineEdge = InlineEdge.Leading, slot = InlineSlotToken.Default),
            stacked.withEdge(Edge.Leading),
        )
    }
}
