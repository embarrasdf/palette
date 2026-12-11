package com.embarrasdf.palette.theme.semantic.animation.finite

import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec

/**
 * Named value-animation tempos built from finite (terminating) specs. Each tempo selects primitive
 * tokens (a duration, an easing curve) rather than holding raw values.
 */
data class FiniteAnimationScheme(
    val default: AnimationSpec.Finite = AnimationSpec.Tween(),
    val fast: AnimationSpec.Finite = AnimationSpec.Tween(duration = DurationPrimitiveToken.Short),
    val slow: AnimationSpec.Finite = AnimationSpec.Tween(duration = DurationPrimitiveToken.Long),
)

val PaletteFiniteAnimationScheme = FiniteAnimationScheme()

fun FiniteAnimationScheme.copy(
    token: FiniteAnimationToken,
    spec: AnimationSpec.Finite,
) = this.copy(
    default = if (token == FiniteAnimationToken.Default) spec else this.default,
    fast = if (token == FiniteAnimationToken.Fast) spec else this.fast,
    slow = if (token == FiniteAnimationToken.Slow) spec else this.slow,
)
