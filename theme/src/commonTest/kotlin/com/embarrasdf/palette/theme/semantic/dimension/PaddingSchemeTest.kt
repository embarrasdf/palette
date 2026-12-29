package com.embarrasdf.palette.theme.semantic.dimension

import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken
import kotlin.test.Test
import kotlin.test.assertEquals

class PaddingSchemeTest {

    @Test
    fun defaultsHoldEveryTokensDefault() {
        PaddingValuesToken.entries.forEach { token ->
            assertEquals(token.default, PaddingScheme().tokenSet(token))
        }
    }

    @Test
    fun copyReplacesTheGivenToken() {
        val tokenSet = PaddingValuesTokenSet(all = SpacingToken.Medium)
        val updated = PaddingScheme().copy(token = PaddingValuesToken.Wide, tokenSet = tokenSet)
        assertEquals(tokenSet, PaddingValuesToken.Wide.tokenSet(updated))
        assertEquals(tokenSet, updated.wide)
    }
}
