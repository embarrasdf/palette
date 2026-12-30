package com.embarrasdf.palette.components.util

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.layout.Edge

/** This padding on the given [edges], and none on the others. */
@Composable
fun PaddingValues.only(edges: Set<Edge>): PaddingValues =
    only(edges = edges, layoutDirection = LocalLayoutDirection.current)

fun PaddingValues.only(
    edges: Set<Edge>,
    layoutDirection: LayoutDirection,
): PaddingValues = PaddingValues(
    start = if (Edge.Leading in edges) calculateStartPadding(layoutDirection) else 0.dp,
    top = if (Edge.Top in edges) calculateTopPadding() else 0.dp,
    end = if (Edge.Trailing in edges) calculateEndPadding(layoutDirection) else 0.dp,
    bottom = if (Edge.Bottom in edges) calculateBottomPadding() else 0.dp,
)
