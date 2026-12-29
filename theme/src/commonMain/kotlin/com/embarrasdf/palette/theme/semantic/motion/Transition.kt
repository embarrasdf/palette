package com.embarrasdf.palette.theme.semantic.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.IntOffset
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.primitive.LocalPrimitiveTokens
import com.embarrasdf.palette.theme.primitive.PrimitiveTokens
import com.embarrasdf.palette.theme.semantic.animation.AnimationScheme
import com.embarrasdf.palette.theme.semantic.animation.finite.FiniteAnimationToken
import com.embarrasdf.palette.theme.semantic.animation.finite.toSpec
import com.embarrasdf.palette.theme.semantic.animation.toComposeSpec

/** The axis a [TransitionEffect.Translate] moves along. */
enum class Axis {
    X,
    Y,
}

/**
 * A single property animation. Each effect references the value-animation preset that times it, so
 * effects composed into one [Transition] can run at independent speeds.
 */
sealed interface TransitionEffect {
    val animation: FiniteAnimationToken

    data class Fade(
        override val animation: FiniteAnimationToken = FiniteAnimationToken.Default,
    ) : TransitionEffect

    data class Scale(
        val from: Float = 0.9f,
        val to: Float = 0.9f,
        override val animation: FiniteAnimationToken = FiniteAnimationToken.Default,
    ) : TransitionEffect

    data class Translate(
        val axis: Axis = Axis.X,
        val fraction: Float = 0.2f,
        override val animation: FiniteAnimationToken = FiniteAnimationToken.Default,
    ) : TransitionEffect
}

enum class TransitionEffectType {
    Fade,
    Scale,
    Translate,
}

fun TransitionEffect.type(): TransitionEffectType = when (this) {
    is TransitionEffect.Fade -> TransitionEffectType.Fade
    is TransitionEffect.Scale -> TransitionEffectType.Scale
    is TransitionEffect.Translate -> TransitionEffectType.Translate
}

/** An ordered list of [TransitionEffect]s composited into one enter/exit animation. */
typealias Transition = List<TransitionEffect>

fun Transition.toEnter(
    animationScheme: AnimationScheme,
    primitives: PrimitiveTokens,
    forward: Boolean,
): EnterTransition = fold(EnterTransition.None) { acc, effect ->
    acc + effect.toEnter(animationScheme = animationScheme, primitives = primitives, forward = forward)
}

fun Transition.toExit(
    animationScheme: AnimationScheme,
    primitives: PrimitiveTokens,
    forward: Boolean,
): ExitTransition = fold(ExitTransition.None) { acc, effect ->
    acc + effect.toExit(animationScheme = animationScheme, primitives = primitives, forward = forward)
}

fun Transition.toContentTransform(
    animationScheme: AnimationScheme,
    primitives: PrimitiveTokens,
    forward: Boolean,
): ContentTransform {
    val enter = toEnter(animationScheme = animationScheme, primitives = primitives, forward = forward)
    val exit = toExit(animationScheme = animationScheme, primitives = primitives, forward = forward)
    return enter togetherWith exit
}

@Composable
@ReadOnlyComposable
fun Transition.toContentTransform(forward: Boolean): ContentTransform = toContentTransform(
    animationScheme = PaletteTheme.semantic.animation,
    primitives = LocalPrimitiveTokens.current,
    forward = forward,
)

private fun TransitionEffect.toEnter(
    animationScheme: AnimationScheme,
    primitives: PrimitiveTokens,
    forward: Boolean,
): EnterTransition {
    val spec = animation.toSpec(animationScheme)
    val floatSpec = spec.toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives)
    return when (this) {
        is TransitionEffect.Fade -> fadeIn(animationSpec = floatSpec)
        is TransitionEffect.Scale -> scaleIn(animationSpec = floatSpec, initialScale = from)
        is TransitionEffect.Translate -> {
            val offsetSpec = spec.toComposeSpec<IntOffset>(animationScheme = animationScheme, primitives = primitives)
            val direction = if (forward) 1 else -1
            when (axis) {
                Axis.X -> slideInHorizontally(animationSpec = offsetSpec) { size ->
                    (direction * size * fraction).toInt()
                }
                Axis.Y -> slideInVertically(animationSpec = offsetSpec) { size ->
                    (direction * size * fraction).toInt()
                }
            }
        }
    }
}

private fun TransitionEffect.toExit(
    animationScheme: AnimationScheme,
    primitives: PrimitiveTokens,
    forward: Boolean,
): ExitTransition {
    val spec = animation.toSpec(animationScheme)
    val floatSpec = spec.toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives)
    return when (this) {
        is TransitionEffect.Fade -> fadeOut(animationSpec = floatSpec)
        is TransitionEffect.Scale -> scaleOut(animationSpec = floatSpec, targetScale = to)
        is TransitionEffect.Translate -> {
            val offsetSpec = spec.toComposeSpec<IntOffset>(animationScheme = animationScheme, primitives = primitives)
            val direction = if (forward) 1 else -1
            when (axis) {
                Axis.X -> slideOutHorizontally(animationSpec = offsetSpec) { size ->
                    (-direction * size * fraction).toInt()
                }
                Axis.Y -> slideOutVertically(animationSpec = offsetSpec) { size ->
                    (-direction * size * fraction).toInt()
                }
            }
        }
    }
}
