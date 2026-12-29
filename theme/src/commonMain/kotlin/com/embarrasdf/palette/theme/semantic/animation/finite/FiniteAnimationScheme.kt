package com.embarrasdf.palette.theme.semantic.animation.finite

import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationToken

/**
 * Named value-animation tempos built from finite (terminating) specs. Each tempo selects duration and
 * easing roles from the scheme's scales rather than holding raw values.
 */
data class FiniteAnimationScheme(
    val default: AnimationSpec.Finite = AnimationSpec.Tween(),
    val fast: AnimationSpec.Finite = AnimationSpec.Tween(duration = DurationToken.Short),
    val slow: AnimationSpec.Finite = AnimationSpec.Tween(duration = DurationToken.Long),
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
