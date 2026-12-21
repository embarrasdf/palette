package com.embarrasdf.palette.components.demo.subject

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingPrimitiveToken
import com.embarrasdf.palette.theme.primitive.EasingValue
import com.embarrasdf.palette.theme.semantic.animation.AnimationSpec
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

/** The duration-based spec variants a [DurationBasedSpecState] can edit. */
enum class DurationBasedSpecType {
    Tween,
    Snap,
}

/**
 * Editable state for an [AnimationSpec.DurationBased] — a [AnimationSpec.Tween] or
 * [AnimationSpec.Snap]. Each parameter selects a primitive token. Every selection is retained across
 * type switches so toggling between the two does not lose values. Reused both as a stand-alone
 * duration-based editor and as the driver of a repeating spec.
 */
@Stable
class DurationBasedSpecState(
    typeInitial: DurationBasedSpecType = DurationBasedSpecType.Tween,
    durationInitial: DurationPrimitiveToken = AnimationSpec.Tween().duration,
    delayInitial: DurationPrimitiveToken = DurationPrimitiveToken.None,
    easingInitial: EasingPrimitiveToken = EasingPrimitiveToken.Standard,
) {
    var type by mutableStateOf(typeInitial)
        internal set
    var duration by mutableStateOf(durationInitial)
        internal set
    var delay by mutableStateOf(delayInitial)
        internal set
    var easing by mutableStateOf(easingInitial)
        internal set

    val spec: AnimationSpec.DurationBased
        get() = when (type) {
            DurationBasedSpecType.Tween -> AnimationSpec.Tween(
                duration = duration,
                delay = delay,
                easing = EasingValue.Preset(easing),
            )
            DurationBasedSpecType.Snap -> AnimationSpec.Snap(
                delay = delay,
            )
        }

    companion object {
        /** Builds a state seeded from an existing [AnimationSpec.DurationBased]. */
        fun from(spec: AnimationSpec.DurationBased): DurationBasedSpecState {
            val tween = spec as? AnimationSpec.Tween
            return DurationBasedSpecState(
                typeInitial = when (spec) {
                    is AnimationSpec.Tween -> DurationBasedSpecType.Tween
                    is AnimationSpec.Snap -> DurationBasedSpecType.Snap
                },
                durationInitial = tween?.duration ?: AnimationSpec.Tween().duration,
                delayInitial = when (spec) {
                    is AnimationSpec.Tween -> spec.delay
                    is AnimationSpec.Snap -> spec.delay
                },
                easingInitial = (tween?.easing as? EasingValue.Preset)?.token ?: EasingPrimitiveToken.Standard,
            )
        }
    }
}

private const val TypeKey = "type"
private const val DurationKey = "duration"
private const val DelayKey = "delay"
private const val EasingKey = "easing"

val DurationBasedSpecStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TypeKey to value.type,
            DurationKey to value.duration,
            DelayKey to value.delay,
            EasingKey to value.easing,
        )
    },
    restore = { value ->
        DurationBasedSpecState(
            typeInitial = value[TypeKey] as DurationBasedSpecType,
            durationInitial = value[DurationKey] as DurationPrimitiveToken,
            delayInitial = value[DelayKey] as DurationPrimitiveToken,
            easingInitial = value[EasingKey] as EasingPrimitiveToken,
        )
    },
)

/**
 * Exposes controls for a [DurationBasedSpecState]: a type selector plus the parameters relevant to
 * the selected type (the `GridScaleControl` pattern). Each parameter selects a primitive token; the
 * primitive values themselves are edited on the Primitive → Animation screens.
 */
@Stable
class DurationBasedSpecControl(
    val state: DurationBasedSpecState,
    val onChanged: (() -> Unit)? = null,
) {
    val typeControl = enumControl(
        name = "Type",
        values = { DurationBasedSpecType.entries },
        selectedValue = { state.type },
        onValueChange = {
            state.type = it
            onChanged?.invoke()
        },
    )

    val durationControl = enumControl(
        name = "Duration",
        values = { DurationPrimitiveToken.entries },
        selectedValue = { state.duration },
        onValueChange = {
            state.duration = it
            onChanged?.invoke()
        },
    )

    val delayControl = enumControl(
        name = "Delay",
        values = { DurationPrimitiveToken.entries },
        selectedValue = { state.delay },
        onValueChange = {
            state.delay = it
            onChanged?.invoke()
        },
    )

    val easingControl = enumControl(
        name = "Easing",
        values = { EasingPrimitiveToken.entries },
        selectedValue = { state.easing },
        onValueChange = {
            state.easing = it
            onChanged?.invoke()
        },
    )

    val controls: PersistentList<Control>
        get() = when (state.type) {
            DurationBasedSpecType.Tween -> persistentListOf(
                typeControl,
                durationControl,
                delayControl,
                easingControl,
            )
            DurationBasedSpecType.Snap -> persistentListOf(
                typeControl,
                delayControl,
            )
        }
}
