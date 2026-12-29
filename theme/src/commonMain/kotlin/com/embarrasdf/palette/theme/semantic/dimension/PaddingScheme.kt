package com.embarrasdf.palette.theme.semantic.dimension

data class PaddingScheme(
    val tokens: Map<PaddingValuesToken, PaddingValuesTokenSet> =
        PaddingValuesToken.entries.associateWith { it.default },
) {
    val wide: PaddingValuesTokenSet get() = tokenSet(PaddingValuesToken.Wide)
}

val PalettePaddingScheme = PaddingScheme()

fun PaddingScheme.copy(
    token: PaddingValuesToken,
    tokenSet: PaddingValuesTokenSet,
) = this.copy(tokens = tokens + (token to tokenSet))

fun PaddingScheme.tokenSet(token: PaddingValuesToken): PaddingValuesTokenSet = tokens.getValue(token)
