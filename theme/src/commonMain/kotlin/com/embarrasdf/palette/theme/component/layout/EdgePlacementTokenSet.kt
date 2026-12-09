package com.embarrasdf.palette.theme.component.layout

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.EdgePlacement
import com.embarrasdf.palette.theme.semantic.layout.EdgeSlotToken
import com.embarrasdf.palette.theme.semantic.layout.toEdgeSlotStyle

/** A component's choice of [edge] for a piece of content, with the semantic [slot] that styles it. */
data class EdgePlacementTokenSet(
    val edge: Edge,
    val slot: EdgeSlotToken,
)

@Composable
fun EdgePlacementTokenSet.toEdgePlacement(): EdgePlacement = EdgePlacement(
    edge = edge,
    slotStyle = slot.toEdgeSlotStyle(),
)
