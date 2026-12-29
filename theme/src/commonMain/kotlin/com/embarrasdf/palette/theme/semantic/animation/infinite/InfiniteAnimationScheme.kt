package com.embarrasdf.palette.theme.semantic.animation.infinite

import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationToken

/** Infinite (non-terminating) value-animation presets — loops / ambient motion — keyed by tempo. */
data class InfiniteAnimationScheme(
    val default: AnimationSpec.Repeat.Infinite = AnimationSpec.Repeat.Infinite(
        animation = AnimationSpec.Tween(duration = DurationToken.ExtraLong),
    ),
    val fast: AnimationSpec.Repeat.Infinite = AnimationSpec.Repeat.Infinite(
        animation = AnimationSpec.Tween(duration = DurationToken.Long),
    ),
    val slow: AnimationSpec.Repeat.Infinite = AnimationSpec.Repeat.Infinite(
        animation = AnimationSpec.Tween(duration = DurationToken.ExtraExtraLong),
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
