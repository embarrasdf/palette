package com.embarrasdf.palette.theme.semantic.layout

import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.theme.semantic.spacing.PaletteSpacing
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken
import kotlin.test.Test
import kotlin.test.assertEquals

class SemanticLayoutTest {

    @Test
    fun defaultsHoldEveryEdgeSlotTokensDefault() {
        val layout = SemanticLayout()
        EdgeSlotToken.entries.forEach { token ->
            assertEquals(token.default, token.tokenSet(layout))
        }
    }

    @Test
    fun withEdgeSlotReplacesOnlyTheGivenToken() {
        val tokenSet = EdgeSlotTokenSet(alignment = EdgeAlignment.End, spacing = SpacingToken.Large)
        val updated = SemanticLayout().withEdgeSlot(InlineSlotToken.Default, tokenSet)
        assertEquals(tokenSet, InlineSlotToken.Default.tokenSet(updated))
        assertEquals(StackedSlotToken.Default.default, StackedSlotToken.Default.tokenSet(updated))
    }

    @Test
    fun resolveMapsSpacingTokensThroughTheSpacingScale() {
        val layout = SemanticLayout().withEdgeSlot(
            token = StackedSlotToken.Default,
            tokenSet = EdgeSlotTokenSet(alignment = EdgeAlignment.Center, spacing = SpacingToken.Medium),
        )
        val resolved = layout.resolve(PaletteSpacing)
        assertEquals(
            EdgeSlotStyle(alignment = EdgeAlignment.Center, spacing = PaletteSpacing.medium),
            resolved.edgeSlot.stacked.default,
        )
        assertEquals(resolved.edgeSlot.stacked.default, resolved.edgeSlot[StackedSlotToken.Default])
        assertEquals(
            EdgeSlotStyle(alignment = EdgeAlignment.Center, spacing = PaletteSpacing.small),
            resolved.edgeSlot.inline.default,
        )
    }
}
