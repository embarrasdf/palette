package com.embarrasdf.palette.theme.semantic.animation.easing

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.primitive.EasingCurve
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.primitive.toEasing

/**
 * An easing role: what a curve is used for. [Decelerate] suits elements entering, [Accelerate]
 * elements leaving, and [Emphasized] motion that should draw attention.
 */
enum class EasingToken {
    Linear,
    Standard,
    Decelerate,
    Accelerate,
    Emphasized,
}

fun EasingToken.primitiveToken(easingScheme: EasingScheme): EasingPrimitiveToken {
    return when (this) {
        EasingToken.Linear -> easingScheme.linear
        EasingToken.Standard -> easingScheme.standard
        EasingToken.Decelerate -> easingScheme.decelerate
        EasingToken.Accelerate -> easingScheme.accelerate
        EasingToken.Emphasized -> easingScheme.emphasized
    }
}

/** Resolves this role to a Compose [Easing] through the primitive curve the scheme selects. */
fun EasingToken.toEasing(
    easingScheme: EasingScheme,
    easingPrimitives: Map<EasingPrimitiveToken, EasingCurve>,
): Easing {
    return easingPrimitives.getValue(primitiveToken(easingScheme)).toEasing()
}

@Composable
@ReadOnlyComposable
fun EasingToken.toEasing(): Easing {
    return toEasing(
        easingScheme = PaletteTheme.semantic.animation.easing,
        easingPrimitives = PaletteTheme.primitive.easing,
    )
}
