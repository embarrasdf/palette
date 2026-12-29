package com.embarrasdf.palette.theme.semantic.animation

import com.embarrasdf.palette.theme.semantic.animation.duration.DurationScheme
import com.embarrasdf.palette.theme.semantic.animation.duration.PaletteDurationScheme
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingScheme
import com.embarrasdf.palette.theme.semantic.animation.easing.PaletteEasingScheme
import com.embarrasdf.palette.theme.semantic.animation.finite.FiniteAnimationScheme
import com.embarrasdf.palette.theme.semantic.animation.finite.PaletteFiniteAnimationScheme
import com.embarrasdf.palette.theme.semantic.animation.infinite.InfiniteAnimationScheme
import com.embarrasdf.palette.theme.semantic.animation.infinite.PaletteInfiniteAnimationScheme

/**
 * Value-animation tokens. [duration] and [easing] are the semantic scales a spec's parameters select
 * from; [finite] and [infinite] are spec presets grouped by family (terminating and non-terminating).
 */
data class AnimationScheme(
    val duration: DurationScheme = PaletteDurationScheme,
    val easing: EasingScheme = PaletteEasingScheme,
    val finite: FiniteAnimationScheme = PaletteFiniteAnimationScheme,
    val infinite: InfiniteAnimationScheme = PaletteInfiniteAnimationScheme,
)

val PaletteAnimationScheme = AnimationScheme(
    duration = PaletteDurationScheme,
    easing = PaletteEasingScheme,
    finite = PaletteFiniteAnimationScheme,
    infinite = PaletteInfiniteAnimationScheme,
)
