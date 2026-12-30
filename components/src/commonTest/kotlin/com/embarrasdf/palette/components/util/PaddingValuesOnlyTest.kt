package com.embarrasdf.palette.components.util

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.layout.Edge
import kotlin.test.Test
import kotlin.test.assertEquals

class PaddingValuesOnlyTest {

    private val padding = PaddingValues(start = 1.dp, top = 2.dp, end = 3.dp, bottom = 4.dp)

    @Test
    fun only_keepsGivenEdges() {
        LayoutDirection.entries.forEach { layoutDirection ->
            assertEquals(
                PaddingValues(start = 1.dp, bottom = 4.dp),
                padding.only(edges = setOf(Edge.Leading, Edge.Bottom), layoutDirection = layoutDirection),
            )
            assertEquals(
                PaddingValues(top = 2.dp, end = 3.dp),
                padding.only(edges = setOf(Edge.Top, Edge.Trailing), layoutDirection = layoutDirection),
            )
        }
    }

    @Test
    fun only_noEdges_isZero() {
        assertEquals(
            PaddingValues(0.dp),
            padding.only(edges = emptySet(), layoutDirection = LayoutDirection.Ltr),
        )
    }
}
