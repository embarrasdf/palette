package com.embarrasdf.palette.components.demo.subject

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.util.lerp
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.primitive.LocalPrimitiveTokens
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import com.embarrasdf.palette.theme.semantic.animation.toComposeSpec
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

/**
 * Simple, illustrative subjects for observing an [AnimationSpec] in real time. Each drives a single
 * 0f..1f value with the resolved spec and applies it in a different way.
 */
enum class AnimationDemoSubject {
    /** A dot translating left to right and back. */
    Ball,

    /** A square growing and shrinking. */
    Scale,

    /** A block fading in and out — a non-spatial subject. */
    Fade,
}

/**
 * State for an [AnimationDemoSubject]: which subject to show, and how long to hold at each end of
 * the loop before reversing.
 */
@Stable
class AnimationDemoSubjectState(
    subjectInitial: AnimationDemoSubject = AnimationDemoSubject.Ball,
    holdMillisInitial: Long = DefaultHoldMillis,
) {
    var subject by mutableStateOf(subjectInitial)
        internal set
    var holdMillis by mutableStateOf(holdMillisInitial)
        internal set

    companion object {
        const val DefaultHoldMillis: Long = 600L
    }
}

private const val SubjectKey = "subject"
private const val HoldMillisKey = "holdMillis"

val AnimationDemoSubjectStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            SubjectKey to value.subject,
            HoldMillisKey to value.holdMillis,
        )
    },
    restore = { value ->
        AnimationDemoSubjectState(
            subjectInitial = value[SubjectKey] as AnimationDemoSubject,
            holdMillisInitial = value[HoldMillisKey] as Long,
        )
    },
)

@Stable
class AnimationDemoSubjectControl(
    val state: AnimationDemoSubjectState,
) {
    val subjectControl = enumControl(
        name = "Subject",
        values = { AnimationDemoSubject.entries },
        selectedValue = { state.subject },
        onValueChange = { state.subject = it },
    )

    val holdControl = Control.Slider(
        name = "Hold (ms)",
        value = { state.holdMillis.toFloat() },
        onValueChange = { state.holdMillis = it.toLong() },
        valueRange = { 0f..2000f },
        stepIncrement = 50f,
    )

    val controls: PersistentList<Control> = persistentListOf(
        subjectControl,
        holdControl,
    )
}

@Composable
fun AnimationDemoSubject(
    subject: AnimationDemoSubject,
    spec: AnimationSpec.Finite,
    modifier: Modifier = Modifier,
    holdMillis: Long = AnimationDemoSubjectState.DefaultHoldMillis,
) {
    AnimationDemoSubject(
        subject = subject,
        spec = spec.toComposeSpec<Float>(
            animationScheme = PaletteTheme.semantic.animation,
            primitives = LocalPrimitiveTokens.current,
        ),
        modifier = modifier,
        holdMillis = holdMillis,
    )
}

/**
 * An [AnimationDemoSubject] driven by an already-resolved Compose spec, for previewing values that
 * are not themselves an [AnimationSpec], such as a single primitive.
 */
@Composable
fun AnimationDemoSubject(
    subject: AnimationDemoSubject,
    spec: FiniteAnimationSpec<Float>,
    modifier: Modifier = Modifier,
    holdMillis: Long = AnimationDemoSubjectState.DefaultHoldMillis,
) {
    val progress = remember { Animatable(0f) }

    // Keyed on the resolved spec (Compose specs implement value equality), so an edit at any layer it
    // resolves through restarts the loop but recompositions that leave it unchanged do not.
    LaunchedEffect(subject, spec, holdMillis) {
        progress.snapTo(0f)
        while (isActive) {
            progress.animateTo(targetValue = 1f, animationSpec = spec)
            delay(holdMillis)
            progress.animateTo(targetValue = 0f, animationSpec = spec)
            delay(holdMillis)
        }
    }

    val color = PaletteTheme.semantic.color.primary
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(PaletteTheme.semantic.color.surface),
    ) {
        drawAnimationSubject(subject = subject, progress = progress.value, color = color)
    }
}

/** Draws an [AnimationDemoSubject] for the given 0f..1f [progress]. Shared by the finite and
 *  infinite demo subjects. */
internal fun DrawScope.drawAnimationSubject(
    subject: AnimationDemoSubject,
    progress: Float,
    color: Color,
) {
    when (subject) {
        AnimationDemoSubject.Ball -> {
            val radius = size.minDimension * 0.08f
            val cx = lerp(radius, size.width - radius, progress)
            drawCircle(color = color, radius = radius, center = Offset(cx, size.height / 2f))
        }
        AnimationDemoSubject.Scale -> {
            val minSide = size.minDimension * 0.12f
            val maxSide = size.minDimension * 0.6f
            val side = lerp(minSide, maxSide, progress)
            drawRect(
                color = color,
                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                size = Size(side, side),
            )
        }
        AnimationDemoSubject.Fade -> {
            val side = size.minDimension * 0.4f
            drawRect(
                color = color,
                topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f),
                size = Size(side, side),
                alpha = progress,
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        AnimationDemoSubject(
            subject = AnimationDemoSubject.Ball,
            spec = AnimationSpec.Tween(),
        )
    }
}
