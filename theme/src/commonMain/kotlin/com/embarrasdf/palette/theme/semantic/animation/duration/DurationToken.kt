package com.embarrasdf.palette.theme.semantic.animation.duration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken

/**
 * A magnitude on the theme's duration scale. [None] is a real step, so a zero delay is a token rather
 * than a literal.
 */
enum class DurationToken {
    None,
    Short,
    Medium,
    Long,
    ExtraLong,
    ExtraExtraLong,
}

fun DurationToken.primitiveToken(durationScheme: DurationScheme): DurationPrimitiveToken {
    return when (this) {
        DurationToken.None -> durationScheme.none
        DurationToken.Short -> durationScheme.short
        DurationToken.Medium -> durationScheme.medium
        DurationToken.Long -> durationScheme.long
        DurationToken.ExtraLong -> durationScheme.extraLong
        DurationToken.ExtraExtraLong -> durationScheme.extraExtraLong
    }
}

/** Resolves this magnitude to milliseconds through the primitive step the scheme selects. */
fun DurationToken.toMillis(
    durationScheme: DurationScheme,
    durationPrimitives: Map<DurationPrimitiveToken, Int>,
): Int {
    return durationPrimitives.getValue(primitiveToken(durationScheme))
}

@Composable
@ReadOnlyComposable
fun DurationToken.toMillis(): Int {
    return toMillis(
        durationScheme = PaletteTheme.semantic.animation.duration,
        durationPrimitives = PaletteTheme.primitive.duration,
    )
}
