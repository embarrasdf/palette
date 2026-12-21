package com.embarrasdf.palette.theme.semantic.animation

import androidx.compose.animation.core.RepeatableSpec
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.embarrasdf.palette.theme.primitive.DampingRatioPrimitiveToken
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingValue
import com.embarrasdf.palette.theme.primitive.PrimitiveTokens
import com.embarrasdf.palette.theme.primitive.StiffnessPrimitiveToken
import com.embarrasdf.palette.theme.primitive.toEasing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import androidx.compose.animation.core.RepeatMode as ComposeRepeatMode

class AnimationSpecTest {

    private val primitives = PrimitiveTokens()

    @Test
    fun typeMatchesTheMechanism() {
        assertEquals(FiniteAnimationSpecType.Spring, AnimationSpec.Spring().type())
        assertEquals(FiniteAnimationSpecType.Tween, AnimationSpec.Tween().type())
        assertEquals(FiniteAnimationSpecType.Snap, AnimationSpec.Snap().type())
        // A finite repeat classifies as the mechanism it repeats.
        assertEquals(
            FiniteAnimationSpecType.Snap,
            AnimationSpec.Repeat.Finite(animation = AnimationSpec.Snap()).type(),
        )
    }

    @Test
    fun hierarchyMarkers() {
        val spring: AnimationSpec = AnimationSpec.Spring()
        val tween: AnimationSpec = AnimationSpec.Tween()
        val repeatFinite: AnimationSpec = AnimationSpec.Repeat.Finite()
        val repeatInfinite: AnimationSpec = AnimationSpec.Repeat.Infinite()

        assertTrue(spring is AnimationSpec.PhysicsBased)
        assertTrue(tween is AnimationSpec.DurationBased)
        assertTrue(repeatFinite is AnimationSpec.Finite)
        assertFalse(repeatInfinite is AnimationSpec.Finite)
    }

    @Test
    fun tweenResolvesItsPrimitivesThroughTheMaps() {
        val spec = AnimationSpec.Tween(
            duration = DurationPrimitiveToken.Long,
            delay = DurationPrimitiveToken.Short,
            easing = EasingValue.Preset(EasingPrimitiveToken.Emphasized),
        ).toComposeSpec<Float>(primitives = primitives) as TweenSpec

        assertEquals(primitives.duration.getValue(DurationPrimitiveToken.Long), spec.durationMillis)
        assertEquals(primitives.duration.getValue(DurationPrimitiveToken.Short), spec.delay)
        assertEquals(primitives.easing.getValue(EasingPrimitiveToken.Emphasized).toEasing(), spec.easing)
    }

    @Test
    fun editingAPrimitiveRetimesEverySpecThatSelectsIt() {
        val retimed = primitives.copy(
            duration = primitives.duration + (DurationPrimitiveToken.Medium to 420),
        )

        val spec = AnimationSpec.Tween().toComposeSpec<Float>(primitives = retimed) as TweenSpec

        assertEquals(420, spec.durationMillis)
    }

    @Test
    fun springResolvesItsPrimitivesThroughTheMaps() {
        val spec = AnimationSpec.Spring(
            dampingRatio = DampingRatioPrimitiveToken.MediumBouncy,
            stiffness = StiffnessPrimitiveToken.High,
        ).toComposeSpec<Float>(primitives = primitives) as SpringSpec

        assertEquals(primitives.dampingRatio.getValue(DampingRatioPrimitiveToken.MediumBouncy), spec.dampingRatio)
        assertEquals(primitives.stiffness.getValue(StiffnessPrimitiveToken.High), spec.stiffness)
    }

    @Test
    fun snapResolvesToSnapSpec() {
        val spec = AnimationSpec.Snap(delay = DurationPrimitiveToken.Short)
            .toComposeSpec<Float>(primitives = primitives) as SnapSpec

        assertEquals(primitives.duration.getValue(DurationPrimitiveToken.Short), spec.delay)
    }

    @Test
    fun repeatFiniteResolvesToRepeatableSpec() {
        val spec = AnimationSpec.Repeat.Finite(
            animation = AnimationSpec.Tween(duration = DurationPrimitiveToken.Short),
            iterations = 3,
            repeatMode = RepeatMode.Reverse,
        ).toComposeSpec<Float>(primitives = primitives) as RepeatableSpec

        assertEquals(3, spec.iterations)
        assertEquals(ComposeRepeatMode.Reverse, spec.repeatMode)
        assertEquals(
            primitives.duration.getValue(DurationPrimitiveToken.Short),
            (spec.animation as TweenSpec).durationMillis,
        )
    }

    @Test
    fun repeatInfiniteResolvesToInfiniteRepeatableSpec() {
        val spec = AnimationSpec.Repeat.Infinite(
            animation = AnimationSpec.Tween(duration = DurationPrimitiveToken.Long),
            repeatMode = RepeatMode.Restart,
        ).toComposeSpec<Float>(primitives = primitives)

        assertEquals(ComposeRepeatMode.Restart, spec.repeatMode)
        assertEquals(
            primitives.duration.getValue(DurationPrimitiveToken.Long),
            (spec.animation as TweenSpec).durationMillis,
        )
    }

    @Test
    fun repeatOverZeroDurationDriverFloorsToAPositiveCycle() {
        // A default Snap has no delay, so its cycle is 0; repeating it would divide by zero.
        val spec = AnimationSpec.Repeat.Infinite(animation = AnimationSpec.Snap())
            .toComposeSpec<Float>(primitives = primitives)

        assertEquals(1, (spec.animation as TweenSpec).durationMillis)
    }

    @Test
    fun repeatOverDelayedSnapIsPreserved() {
        // A snap with a delay already spans positive time (a periodic strobe), so it is kept as-is.
        val spec = AnimationSpec.Repeat.Infinite(animation = AnimationSpec.Snap(delay = DurationPrimitiveToken.Long))
            .toComposeSpec<Float>(primitives = primitives)

        assertEquals(primitives.duration.getValue(DurationPrimitiveToken.Long), (spec.animation as SnapSpec).delay)
    }
}
