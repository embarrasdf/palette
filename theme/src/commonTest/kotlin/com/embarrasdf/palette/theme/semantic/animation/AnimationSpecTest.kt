package com.embarrasdf.palette.theme.semantic.animation

import androidx.compose.animation.core.RepeatableSpec
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.embarrasdf.palette.theme.primitive.DampingRatioPrimitiveToken
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingCurve
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.primitive.PrimitiveTokens
import com.embarrasdf.palette.theme.primitive.StiffnessPrimitiveToken
import com.embarrasdf.palette.theme.primitive.toEasing
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationToken
import com.embarrasdf.palette.theme.semantic.animation.duration.copy
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingToken
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingValue
import com.embarrasdf.palette.theme.semantic.animation.easing.copy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import androidx.compose.animation.core.RepeatMode as ComposeRepeatMode

class AnimationSpecTest {

    private val animationScheme = PaletteAnimationScheme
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
    fun tweenResolvesThroughTheSemanticScalesToThePrimitives() {
        val spec = AnimationSpec.Tween(
            duration = DurationToken.Long,
            delay = DurationToken.Short,
            easing = EasingValue.Preset(token = EasingToken.Emphasized),
        ).toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives) as TweenSpec

        // Palette's scale: Long selects Duration500, Short selects Duration150, Emphasized selects
        // EaseInOutStrong.
        assertEquals(500, spec.durationMillis)
        assertEquals(150, spec.delay)
        assertEquals(primitives.easing.getValue(EasingPrimitiveToken.EaseInOutStrong).toEasing(), spec.easing)
    }

    @Test
    fun customEasingBypassesTheScale() {
        val curve = EasingCurve.Cubic(x1 = 0.1f, y1 = 0.2f, x2 = 0.3f, y2 = 0.4f)

        val spec = AnimationSpec.Tween(easing = EasingValue.Custom(curve = curve))
            .toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives) as TweenSpec

        assertEquals(curve.toEasing(), spec.easing)
    }

    @Test
    fun editingAPrimitiveRetimesEverySpecThatSelectsIt() {
        // Medium selects Duration300; retuning that ramp step retimes the default tween.
        val retimed = primitives.copy(
            duration = primitives.duration + (DurationPrimitiveToken.Duration300 to 420),
        )

        val spec = AnimationSpec.Tween()
            .toComposeSpec<Float>(animationScheme = animationScheme, primitives = retimed) as TweenSpec

        assertEquals(420, spec.durationMillis)
    }

    @Test
    fun editingTheSemanticScaleRetimesEverySpecThatSelectsTheRole() {
        val rescaled = animationScheme.copy(
            duration = animationScheme.duration.copy(
                token = DurationToken.Medium,
                durationPrimitiveToken = DurationPrimitiveToken.Duration1000,
            ),
            easing = animationScheme.easing.copy(
                token = EasingToken.Standard,
                easingPrimitiveToken = EasingPrimitiveToken.Linear,
            ),
        )

        val spec = AnimationSpec.Tween()
            .toComposeSpec<Float>(animationScheme = rescaled, primitives = primitives) as TweenSpec

        assertEquals(1000, spec.durationMillis)
        assertEquals(primitives.easing.getValue(EasingPrimitiveToken.Linear).toEasing(), spec.easing)
    }

    @Test
    fun springResolvesItsPrimitivesThroughTheMaps() {
        val spec = AnimationSpec.Spring(
            dampingRatio = DampingRatioPrimitiveToken.MediumBouncy,
            stiffness = StiffnessPrimitiveToken.High,
        ).toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives) as SpringSpec

        assertEquals(primitives.dampingRatio.getValue(DampingRatioPrimitiveToken.MediumBouncy), spec.dampingRatio)
        assertEquals(primitives.stiffness.getValue(StiffnessPrimitiveToken.High), spec.stiffness)
    }

    @Test
    fun snapResolvesToSnapSpec() {
        val spec = AnimationSpec.Snap(delay = DurationToken.Short)
            .toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives) as SnapSpec

        assertEquals(150, spec.delay)
    }

    @Test
    fun repeatFiniteResolvesToRepeatableSpec() {
        val spec = AnimationSpec.Repeat.Finite(
            animation = AnimationSpec.Tween(duration = DurationToken.Short),
            iterations = 3,
            repeatMode = RepeatMode.Reverse,
        ).toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives) as RepeatableSpec

        assertEquals(3, spec.iterations)
        assertEquals(ComposeRepeatMode.Reverse, spec.repeatMode)
        assertEquals(150, (spec.animation as TweenSpec).durationMillis)
    }

    @Test
    fun repeatInfiniteResolvesToInfiniteRepeatableSpec() {
        val spec = AnimationSpec.Repeat.Infinite(
            animation = AnimationSpec.Tween(duration = DurationToken.Long),
            repeatMode = RepeatMode.Restart,
        ).toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives)

        assertEquals(ComposeRepeatMode.Restart, spec.repeatMode)
        assertEquals(500, (spec.animation as TweenSpec).durationMillis)
    }

    @Test
    fun repeatOverZeroDurationDriverFloorsToAPositiveCycle() {
        // A default Snap has no delay, so its cycle is 0; repeating it would divide by zero.
        val spec = AnimationSpec.Repeat.Infinite(animation = AnimationSpec.Snap())
            .toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives)

        assertEquals(1, (spec.animation as TweenSpec).durationMillis)
    }

    @Test
    fun repeatOverDelayedSnapIsPreserved() {
        // A snap with a delay already spans positive time (a periodic strobe), so it is kept as-is.
        val spec = AnimationSpec.Repeat.Infinite(animation = AnimationSpec.Snap(delay = DurationToken.Long))
            .toComposeSpec<Float>(animationScheme = animationScheme, primitives = primitives)

        assertEquals(500, (spec.animation as SnapSpec).delay)
    }
}
