package com.embarrasdf.palette.theme.semantic.animation.infinite

import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec

/** Infinite (non-terminating) value-animation presets — loops / ambient motion — keyed by tempo. */
data class InfiniteAnimationScheme(
    val default: AnimationSpec.Repeat.Infinite = AnimationSpec.Repeat.Infinite(
        animation = AnimationSpec.Tween(duration = DurationPrimitiveToken.ExtraLong),
    ),
    val fast: AnimationSpec.Repeat.Infinite = AnimationSpec.Repeat.Infinite(
        animation = AnimationSpec.Tween(duration = DurationPrimitiveToken.Long),
    ),
    val slow: AnimationSpec.Repeat.Infinite = AnimationSpec.Repeat.Infinite(
        animation = AnimationSpec.Tween(duration = DurationPrimitiveToken.ExtraExtraLong),
    ),
)

val PaletteInfiniteAnimationScheme = InfiniteAnimationScheme()

fun InfiniteAnimationScheme.copy(
    token: InfiniteAnimationToken,
    spec: AnimationSpec.Repeat.Infinite,
) = this.copy(
    default = if (token == InfiniteAnimationToken.Default) spec else this.default,
    fast = if (token == InfiniteAnimationToken.Fast) spec else this.fast,
    slow = if (token == InfiniteAnimationToken.Slow) spec else this.slow,
)
