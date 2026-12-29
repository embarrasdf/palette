package com.embarrasdf.palette.theme.primitive

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * A normalized easing curve, defined by its Bézier control points with the endpoints fixed at
 * (0, 0) and (1, 1). [Cubic] has two control points; [Quadratic] has one.
 */
sealed interface EasingCurve {
    data class Cubic(
        val x1: Float,
        val y1: Float,
        val x2: Float,
        val y2: Float,
    ) : EasingCurve

    data class Quadratic(
        val x1: Float,
        val y1: Float,
    ) : EasingCurve
}

private const val OneThird = 1f / 3f
private const val TwoThirds = 2f / 3f

/**
 * The cubic Bézier equal to this quadratic one: its control points sit two-thirds of the way from
 * each fixed endpoint toward the quadratic's single control point.
 */
fun EasingCurve.Quadratic.toCubic(): EasingCurve.Cubic = EasingCurve.Cubic(
    x1 = TwoThirds * x1,
    y1 = TwoThirds * y1,
    x2 = OneThird + TwoThirds * x1,
    y2 = OneThird + TwoThirds * y1,
)

fun EasingCurve.toEasing(): Easing = when (this) {
    is EasingCurve.Cubic -> CubicBezierEasing(a = x1, b = y1, c = x2, d = y2)
    is EasingCurve.Quadratic -> toCubic().toEasing()
}

/**
 * The easing curves the theme offers, named by shape rather than by use; which curve counts as
 * "standard" or "emphasized" is a semantic choice. Each is an [EasingCurve], so its control points
 * are readable and editable. The defaults are the Material reference curves.
 */
enum class EasingPrimitiveToken(val default: EasingCurve) {
    Linear(EasingCurve.Cubic(x1 = 0f, y1 = 0f, x2 = 1f, y2 = 1f)),

    /** Starts slowly, ends at full speed. */
    EaseIn(EasingCurve.Cubic(x1 = 0.4f, y1 = 0f, x2 = 1f, y2 = 1f)),

    /** Starts at full speed, slows into the end. */
    EaseOut(EasingCurve.Cubic(x1 = 0f, y1 = 0f, x2 = 0.2f, y2 = 1f)),

    /** Eases both in and out. */
    EaseInOut(EasingCurve.Cubic(x1 = 0.4f, y1 = 0f, x2 = 0.2f, y2 = 1f)),

    /** A brief ease-in into a long, pronounced ease-out. */
    EaseInOutStrong(EasingCurve.Cubic(x1 = 0.2f, y1 = 0f, x2 = 0f, y2 = 1f)),
}
