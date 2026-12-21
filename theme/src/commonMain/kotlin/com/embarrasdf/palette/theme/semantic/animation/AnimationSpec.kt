package com.embarrasdf.palette.theme.semantic.animation

import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.theme.primitive.DampingRatioPrimitiveToken
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingValue
import com.embarrasdf.palette.theme.primitive.LocalPrimitiveTokens
import com.embarrasdf.palette.theme.primitive.PrimitiveTokens
import com.embarrasdf.palette.theme.primitive.StiffnessPrimitiveToken
import com.embarrasdf.palette.theme.primitive.toEasing
import androidx.compose.animation.core.RepeatMode as ComposeRepeatMode

/**
 * A time-driven, target-based animation: a value evolving over time toward a target. This is
 * Palette's application-neutral counterpart to Compose's animation spec.
 *
 * Two mechanism families generate motion:
 *
 * - [DurationBased] — a curve sampled over an explicit duration ([Tween], [Snap]). Only these may be
 *   wrapped by a [Repeat], since repeating wraps time around a known cycle length.
 * - [PhysicsBased] — a simulation that settles on thresholds ([Spring]), with no fixed duration.
 *
 * A mechanism holds no raw values: each parameter selects a primitive token (a duration, an easing
 * curve, a damping ratio, a stiffness), so editing a primitive retimes every spec that selects it.
 *
 * [Finite] crosscuts the mechanisms as the "settles" marker that one-shot consumers (transitions)
 * require; both mechanism families are [Finite]. [Repeat] is a combinator that loops a
 * [DurationBased] spec: [Repeat.Finite] repeats a fixed number of times and then settles (so it too
 * is [Finite]), while [Repeat.Infinite] loops forever and so is the one spec that never settles.
 */
sealed interface AnimationSpec {

    /** Specs that settle on a final value. Transitions and other one-shot animations require this. */
    sealed interface Finite : AnimationSpec

    /** A curve sampled over an explicit duration; only these may be wrapped by a [Repeat]. */
    sealed interface DurationBased : Finite

    /** A physics simulation that settles on thresholds, with no fixed duration. */
    sealed interface PhysicsBased : Finite

    data class Tween(
        val duration: DurationPrimitiveToken = DurationPrimitiveToken.Medium,
        val delay: DurationPrimitiveToken = DurationPrimitiveToken.None,
        val easing: EasingValue = EasingValue.Preset(EasingPrimitiveToken.Standard),
    ) : DurationBased

    data class Snap(
        val delay: DurationPrimitiveToken = DurationPrimitiveToken.None,
    ) : DurationBased

    data class Spring(
        val dampingRatio: DampingRatioPrimitiveToken = DampingRatioPrimitiveToken.NoBouncy,
        val stiffness: StiffnessPrimitiveToken = StiffnessPrimitiveToken.Medium,
    ) : PhysicsBased

    /**
     * Loops a [DurationBased] mechanism, restarting or reversing after each iteration. The variant
     * records whether the loop terminates: [Finite] settles after a set number of iterations,
     * [Infinite] never does.
     */
    sealed interface Repeat : AnimationSpec {
        val animation: DurationBased
        val repeatMode: RepeatMode

        /**
         * Repeats [animation] a fixed number of [iterations], then settles on the final value.
         * Because it terminates it is [AnimationSpec.Finite] and may be used anywhere a one-shot
         * spec is required.
         */
        data class Finite(
            override val animation: DurationBased = Tween(),
            val iterations: Int = DefaultIterations,
            override val repeatMode: RepeatMode = RepeatMode.Restart,
        ) : Repeat, AnimationSpec.Finite

        /** Repeats [animation] forever; the one spec that never settles. */
        data class Infinite(
            override val animation: DurationBased = Tween(),
            override val repeatMode: RepeatMode = RepeatMode.Restart,
        ) : Repeat
    }

    companion object {
        const val DefaultIterations: Int = 2
    }
}

/** How a [AnimationSpec.Repeat] behaves at the end of each iteration. */
enum class RepeatMode {
    /** Jump back to the start value. */
    Restart,

    /** Play back toward the start value. */
    Reverse,
}

private fun RepeatMode.toCompose(): ComposeRepeatMode = when (this) {
    RepeatMode.Restart -> ComposeRepeatMode.Restart
    RepeatMode.Reverse -> ComposeRepeatMode.Reverse
}

/** The leaf mechanisms a finite spec presents as in a demo type selector. */
enum class FiniteAnimationSpecType {
    Spring,
    Tween,
    Snap,
}

/**
 * The leaf mechanism this finite spec presents as. A [AnimationSpec.Repeat.Finite] classifies as the
 * [AnimationSpec.DurationBased] mechanism it repeats.
 */
fun AnimationSpec.Finite.type(): FiniteAnimationSpecType = when (this) {
    is AnimationSpec.Spring -> FiniteAnimationSpecType.Spring
    is AnimationSpec.Tween -> FiniteAnimationSpecType.Tween
    is AnimationSpec.Snap -> FiniteAnimationSpecType.Snap
    is AnimationSpec.Repeat.Finite -> animation.type()
}

/**
 * Resolves this finite spec to a Compose [FiniteAnimationSpec], looking each selected primitive up
 * through [primitives].
 */
fun <T> AnimationSpec.Finite.toComposeSpec(primitives: PrimitiveTokens): FiniteAnimationSpec<T> = when (this) {
    is AnimationSpec.Spring -> spring(
        dampingRatio = primitives.dampingRatio.getValue(dampingRatio),
        stiffness = primitives.stiffness.getValue(stiffness),
    )
    is AnimationSpec.DurationBased -> toComposeSpec(primitives = primitives)
    is AnimationSpec.Repeat.Finite -> repeatable(
        iterations = iterations,
        animation = animation.toRepeatDriver(primitives = primitives),
        repeatMode = repeatMode.toCompose(),
    )
}

@Composable
@ReadOnlyComposable
fun <T> AnimationSpec.Finite.toComposeSpec(): FiniteAnimationSpec<T> {
    return toComposeSpec(primitives = LocalPrimitiveTokens.current)
}

/** Resolves this duration-based spec to a Compose [DurationBasedAnimationSpec]. */
fun <T> AnimationSpec.DurationBased.toComposeSpec(primitives: PrimitiveTokens): DurationBasedAnimationSpec<T> =
    when (this) {
        is AnimationSpec.Tween -> tween(
            durationMillis = primitives.duration.getValue(duration),
            delayMillis = primitives.duration.getValue(delay),
            easing = easing.toEasing(curves = primitives.easing),
        )
        is AnimationSpec.Snap -> snap(delayMillis = primitives.duration.getValue(delay))
    }

/** Resolves this forever-repeating spec to a Compose [InfiniteRepeatableSpec]. */
fun <T> AnimationSpec.Repeat.Infinite.toComposeSpec(primitives: PrimitiveTokens): InfiniteRepeatableSpec<T> =
    infiniteRepeatable(
        animation = animation.toRepeatDriver(primitives = primitives),
        repeatMode = repeatMode.toCompose(),
    )

@Composable
@ReadOnlyComposable
fun <T> AnimationSpec.Repeat.Infinite.toComposeSpec(): InfiniteRepeatableSpec<T> {
    return toComposeSpec(primitives = LocalPrimitiveTokens.current)
}

private const val MinRepeatCycleMillis = 1

/**
 * Resolves the driver of a repeat, guaranteeing a positive cycle. Compose's repeatable specs divide
 * by the driver's duration, so a driver whose resolved duration and delay are both zero — a default
 * [AnimationSpec.Snap], or anything selecting [DurationPrimitiveToken.None] — would divide by zero.
 * A driver that already spans positive time, including a delayed snap (a periodic strobe), is kept.
 */
private fun <T> AnimationSpec.DurationBased.toRepeatDriver(primitives: PrimitiveTokens): DurationBasedAnimationSpec<T> {
    val cycleMillis = when (this) {
        is AnimationSpec.Tween -> primitives.duration.getValue(duration) + primitives.duration.getValue(delay)
        is AnimationSpec.Snap -> primitives.duration.getValue(delay)
    }
    return if (cycleMillis > 0) {
        toComposeSpec(primitives = primitives)
    } else {
        tween(durationMillis = MinRepeatCycleMillis)
    }
}
