package com.embarrasdf.palette.theme.semantic.animation.easing

import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.primitive.EasingCurve
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.primitive.toEasing

/**
 * A selected easing: a reference to an [EasingToken] role (themeable through the scheme and the
 * primitive curves), or an inline [EasingCurve] as a deliberate escape hatch for a one-off curve.
 */
sealed interface EasingValue {
    data class Preset(val token: EasingToken) : EasingValue

    data class Custom(val curve: EasingCurve) : EasingValue
}

/** Resolves this easing value to a Compose [Easing], looking a role up through the scheme. */
fun EasingValue.toEasing(
    easingScheme: EasingScheme,
    easingPrimitives: Map<EasingPrimitiveToken, EasingCurve>,
): Easing = when (this) {
    is EasingValue.Preset -> token.toEasing(easingScheme = easingScheme, easingPrimitives = easingPrimitives)
    is EasingValue.Custom -> curve.toEasing()
}

@Composable
@ReadOnlyComposable
fun EasingValue.toEasing(): Easing = toEasing(
    easingScheme = PaletteTheme.semantic.animation.easing,
    easingPrimitives = PaletteTheme.primitive.easing,
)
