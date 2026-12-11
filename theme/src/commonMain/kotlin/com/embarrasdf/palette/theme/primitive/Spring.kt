package com.embarrasdf.palette.theme.primitive

import androidx.compose.animation.core.Spring

/**
 * How quickly a spring's oscillation dies out, from fully damped (no overshoot) to very bouncy.
 * Defaults to Compose's `Spring.DampingRatio*` constants.
 */
enum class DampingRatioPrimitiveToken(val default: Float) {
    NoBouncy(default = Spring.DampingRatioNoBouncy),
    LowBouncy(default = Spring.DampingRatioLowBouncy),
    MediumBouncy(default = Spring.DampingRatioMediumBouncy),
    HighBouncy(default = Spring.DampingRatioHighBouncy),
}

/**
 * How strongly a spring pulls toward its target; stiffer springs settle sooner. Defaults to
 * Compose's `Spring.Stiffness*` constants.
 */
enum class StiffnessPrimitiveToken(val default: Float) {
    VeryLow(default = Spring.StiffnessVeryLow),
    Low(default = Spring.StiffnessLow),
    MediumLow(default = Spring.StiffnessMediumLow),
    Medium(default = Spring.StiffnessMedium),
    High(default = Spring.StiffnessHigh),
}
