package com.embarrasdf.palette.theme.semantic.animation.easing

import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken

/** The theme's easing roles: which primitive curve each role selects. */
data class EasingScheme(
    val linear: EasingPrimitiveToken = EasingPrimitiveToken.Linear,
    val standard: EasingPrimitiveToken = EasingPrimitiveToken.EaseInOut,
    val decelerate: EasingPrimitiveToken = EasingPrimitiveToken.EaseOut,
    val accelerate: EasingPrimitiveToken = EasingPrimitiveToken.EaseIn,
    val emphasized: EasingPrimitiveToken = EasingPrimitiveToken.EaseInOutStrong,
)

val PaletteEasingScheme = EasingScheme()

fun EasingScheme.copy(
    token: EasingToken,
    easingPrimitiveToken: EasingPrimitiveToken,
) = this.copy(
    linear = if (token == EasingToken.Linear) easingPrimitiveToken else this.linear,
    standard = if (token == EasingToken.Standard) easingPrimitiveToken else this.standard,
    decelerate = if (token == EasingToken.Decelerate) easingPrimitiveToken else this.decelerate,
    accelerate = if (token == EasingToken.Accelerate) easingPrimitiveToken else this.accelerate,
    emphasized = if (token == EasingToken.Emphasized) easingPrimitiveToken else this.emphasized,
)
