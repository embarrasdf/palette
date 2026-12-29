package com.embarrasdf.palette.components.demo.subject

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.primitive.DampingRatioPrimitiveToken
import com.embarrasdf.palette.theme.primitive.StiffnessPrimitiveToken
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import com.embarrasdf.palette.theme.semantic.animation.FiniteAnimationSpecType
import com.embarrasdf.palette.theme.semantic.animation.RepeatMode
import com.embarrasdf.palette.theme.semantic.animation.duration.DurationToken
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingToken
import com.embarrasdf.palette.theme.semantic.animation.easing.EasingValue
import com.embarrasdf.palette.theme.semantic.animation.type
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/**
 * Editable state for an [AnimationSpec.Finite]. A mechanism ([type]) is chosen among spring / tween /
 * snap, each parameter selecting a token (a semantic duration or easing role, or a spring primitive), and — for the duration-based mechanisms —
 * [repeat] wraps it in an [AnimationSpec.Repeat.Finite] with [iterations] and [repeatMode]. Every
 * selection is retained across type switches (as in `GridScaleState`) so toggling doesn't lose values.
 */
@Stable
class FiniteAnimationSpecState(
    typeInitial: FiniteAnimationSpecType = FiniteAnimationSpecType.Tween,
    dampingRatioInitial: DampingRatioPrimitiveToken = AnimationSpec.Spring().dampingRatio,
    stiffnessInitial: StiffnessPrimitiveToken = AnimationSpec.Spring().stiffness,
    durationInitial: DurationToken = AnimationSpec.Tween().duration,
    delayInitial: DurationToken = DurationToken.None,
    easingInitial: EasingToken = EasingToken.Standard,
    repeatInitial: Boolean = false,
    iterationsInitial: Int = AnimationSpec.DefaultIterations,
    repeatModeInitial: RepeatMode = RepeatMode.Restart,
) {
    var type by mutableStateOf(typeInitial)
        internal set
    var dampingRatio by mutableStateOf(dampingRatioInitial)
        internal set
    var stiffness by mutableStateOf(stiffnessInitial)
        internal set
    var duration by mutableStateOf(durationInitial)
        internal set
    var delay by mutableStateOf(delayInitial)
        internal set
    var easing by mutableStateOf(easingInitial)
        internal set
    var repeat by mutableStateOf(repeatInitial)
        internal set
    var iterations by mutableStateOf(iterationsInitial)
        internal set
    var repeatMode by mutableStateOf(repeatModeInitial)
        internal set

    /** The chosen mechanism, before any repeat wrapping. */
    private val mechanism: AnimationSpec.Finite
        get() = when (type) {
            FiniteAnimationSpecType.Spring -> AnimationSpec.Spring(
                dampingRatio = dampingRatio,
                stiffness = stiffness,
            )
            FiniteAnimationSpecType.Tween -> AnimationSpec.Tween(
                duration = duration,
                delay = delay,
                easing = EasingValue.Preset(token = easing),
            )
            FiniteAnimationSpecType.Snap -> AnimationSpec.Snap(
                delay = delay,
            )
        }

    val spec: AnimationSpec.Finite
        get() {
            val mechanism = mechanism
            return if (repeat && mechanism is AnimationSpec.DurationBased) {
                AnimationSpec.Repeat.Finite(
                    animation = mechanism,
                    iterations = iterations,
                    repeatMode = repeatMode,
                )
            } else {
                mechanism
            }
        }

    companion object {
        /** Builds a state seeded from an existing [AnimationSpec.Finite], unwrapping a repeat into
         *  its mechanism and keeping sensible defaults for the parameters that variant does not carry. */
        fun from(spec: AnimationSpec.Finite): FiniteAnimationSpecState {
            val springDefaults = AnimationSpec.Spring()
            val repeat = spec as? AnimationSpec.Repeat.Finite
            val mechanism: AnimationSpec.Finite = repeat?.animation ?: spec
            val spring = mechanism as? AnimationSpec.Spring
            val tween = mechanism as? AnimationSpec.Tween
            return FiniteAnimationSpecState(
                typeInitial = mechanism.type(),
                dampingRatioInitial = spring?.dampingRatio ?: springDefaults.dampingRatio,
                stiffnessInitial = spring?.stiffness ?: springDefaults.stiffness,
                durationInitial = tween?.duration ?: AnimationSpec.Tween().duration,
                delayInitial = when (mechanism) {
                    is AnimationSpec.Tween -> mechanism.delay
                    is AnimationSpec.Snap -> mechanism.delay
                    else -> DurationToken.None
                },
                easingInitial = (tween?.easing as? EasingValue.Preset)?.token ?: EasingToken.Standard,
                repeatInitial = repeat != null,
                iterationsInitial = repeat?.iterations ?: AnimationSpec.DefaultIterations,
                repeatModeInitial = repeat?.repeatMode ?: RepeatMode.Restart,
            )
        }
    }
}

private const val TypeKey = "type"
private const val DampingRatioKey = "dampingRatio"
private const val StiffnessKey = "stiffness"
private const val DurationKey = "duration"
private const val DelayKey = "delay"
private const val EasingKey = "easing"
private const val RepeatKey = "repeat"
private const val IterationsKey = "iterations"
private const val RepeatModeKey = "repeatMode"

val FiniteAnimationSpecStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TypeKey to value.type,
            DampingRatioKey to value.dampingRatio,
            StiffnessKey to value.stiffness,
            DurationKey to value.duration,
            DelayKey to value.delay,
            EasingKey to value.easing,
            RepeatKey to value.repeat,
            IterationsKey to value.iterations,
            RepeatModeKey to value.repeatMode,
        )
    },
    restore = { value ->
        FiniteAnimationSpecState(
            typeInitial = value[TypeKey] as FiniteAnimationSpecType,
            dampingRatioInitial = value[DampingRatioKey] as DampingRatioPrimitiveToken,
            stiffnessInitial = value[StiffnessKey] as StiffnessPrimitiveToken,
            durationInitial = value[DurationKey] as DurationToken,
            delayInitial = value[DelayKey] as DurationToken,
            easingInitial = value[EasingKey] as EasingToken,
            repeatInitial = value[RepeatKey] as Boolean,
            iterationsInitial = value[IterationsKey] as Int,
            repeatModeInitial = value[RepeatModeKey] as RepeatMode,
        )
    },
)

/**
 * Exposes controls for an [FiniteAnimationSpecState]. The type selector is always shown, followed by
 * the controls relevant to the selected mechanism (the `GridScaleControl` pattern); each selects a
 * token: a semantic duration or easing role (mapped on the Semantic → Animation screens) or a spring
 * primitive (edited on the Primitive → Animation screens). For the duration-based
 * mechanisms a "Repeat" toggle is shown last; enabling it reveals an indented column with the
 * [AnimationSpec.Repeat.Finite] controls (a spring can't be repeated, so there is no toggle there).
 */
@Stable
class FiniteAnimationSpecControl(
    val state: FiniteAnimationSpecState,
    val onChanged: (() -> Unit)? = null,
) {
    val typeControl = enumControl(
        name = "Type",
        values = { FiniteAnimationSpecType.entries },
        selectedValue = { state.type },
        onValueChange = {
            state.type = it
            onChanged?.invoke()
        },
    )

    val dampingRatioControl = enumControl(
        name = "Damping ratio",
        values = { DampingRatioPrimitiveToken.entries },
        selectedValue = { state.dampingRatio },
        onValueChange = {
            state.dampingRatio = it
            onChanged?.invoke()
        },
    )

    val stiffnessControl = enumControl(
        name = "Stiffness",
        values = { StiffnessPrimitiveToken.entries },
        selectedValue = { state.stiffness },
        onValueChange = {
            state.stiffness = it
            onChanged?.invoke()
        },
    )

    val durationControl = enumControl(
        name = "Duration",
        values = { DurationToken.entries },
        selectedValue = { state.duration },
        onValueChange = {
            state.duration = it
            onChanged?.invoke()
        },
    )

    val delayControl = enumControl(
        name = "Delay",
        values = { DurationToken.entries },
        selectedValue = { state.delay },
        onValueChange = {
            state.delay = it
            onChanged?.invoke()
        },
    )

    val easingControl = enumControl(
        name = "Easing",
        values = { EasingToken.entries },
        selectedValue = { state.easing },
        onValueChange = {
            state.easing = it
            onChanged?.invoke()
        },
    )

    val repeatControl = Control.Toggle(
        name = "Repeat",
        value = { state.repeat },
        onValueChange = {
            state.repeat = it
            onChanged?.invoke()
        },
    )

    val iterationsControl = Control.Slider(
        name = "Iterations",
        value = { state.iterations.toFloat() },
        onValueChange = {
            state.iterations = it.toInt()
            onChanged?.invoke()
        },
        valueRange = { 2f..10f },
        stepIncrement = 1f,
    )

    val repeatModeControl = enumControl(
        name = "Repeat mode",
        values = { RepeatMode.entries },
        selectedValue = { state.repeatMode },
        onValueChange = {
            state.repeatMode = it
            onChanged?.invoke()
        },
    )

    private val repeatColumn = Control.ControlColumn(
        indent = true,
        expandedInitial = true,
        controls = { persistentListOf(iterationsControl, repeatModeControl) },
    )

    val controls: PersistentList<Control>
        get() = buildList {
            add(typeControl)
            when (state.type) {
                FiniteAnimationSpecType.Spring -> {
                    add(dampingRatioControl)
                    add(stiffnessControl)
                }
                FiniteAnimationSpecType.Tween -> {
                    add(durationControl)
                    add(delayControl)
                    add(easingControl)
                }
                FiniteAnimationSpecType.Snap -> {
                    add(delayControl)
                }
            }
            // Only duration-based mechanisms can be repeated.
            if (state.type != FiniteAnimationSpecType.Spring) {
                add(repeatControl)
                if (state.repeat) {
                    add(repeatColumn)
                }
            }
        }.toPersistentList()
}
