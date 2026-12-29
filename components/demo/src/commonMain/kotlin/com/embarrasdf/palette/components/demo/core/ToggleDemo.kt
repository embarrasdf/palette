package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.Toggle
import com.embarrasdf.palette.components.core.ToggleButton
import com.embarrasdf.palette.components.core.ToggleStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun ToggleDemo(
    modifier: Modifier = Modifier,
    state: ToggleDemoState = rememberToggleDemoState(),
    control: ToggleDemoControl = rememberToggleDemoControl(state = state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ToggleDemo(
            state = state,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
fun DemoScope.ToggleDemo(
    modifier: Modifier = Modifier,
    state: ToggleDemoState = rememberToggleDemoState(),
) {
    val textStyle = PaletteTheme.component.core.text.headline.copy(color = PaletteTheme.semantic.color.onSurface)
    Toggle(
        value = state.value,
        onValueChange = { state.value = it },
        style = state.toggleStyle(PaletteTheme.component.core.toggle),
        enabled = state.enabled,
        modifier = modifier,
    ) { isOn ->
        Text(text = if (isOn) "On" else "Off", style = textStyle)
    }
}

@Composable
fun rememberToggleDemoState(styleInitial: ToggleStyle = PaletteTheme.component.core.toggle): ToggleDemoState =
    rememberThemedSaveable(saver = ToggleDemoStateSaver) { ToggleDemoState(styleInitial = styleInitial) }

@Stable
class ToggleDemoState(
    valueInitial: Boolean = false,
    enabledInitial: Boolean = true,
    styleInitial: ToggleStyle = ToggleStyle(),
) {
    var value by mutableStateOf(valueInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var disabledContentAlpha by mutableFloatStateOf(styleInitial.disabledContentAlpha)
        internal set
    var minTouchTargetSize by mutableStateOf(styleInitial.minTouchTargetSize)
        internal set

    /** [style] with the values edited in this demo. */
    fun toggleStyle(style: ToggleStyle): ToggleStyle = style.copy(
        disabledContentAlpha = disabledContentAlpha,
        minTouchTargetSize = minTouchTargetSize,
    )
}

private const val ValueKey = "value"
private const val EnabledKey = "enabled"
private const val DisabledContentAlphaKey = "disabledContentAlpha"
private const val MinTouchTargetSizeKey = "minTouchTargetSize"

val ToggleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ValueKey to value.value,
            EnabledKey to value.enabled,
            DisabledContentAlphaKey to value.disabledContentAlpha,
            MinTouchTargetSizeKey to value.minTouchTargetSize.value,
        )
    },
    restore = { map ->
        ToggleDemoState(
            valueInitial = map[ValueKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
            styleInitial = ToggleStyle(
                disabledContentAlpha = map[DisabledContentAlphaKey] as Float,
                minTouchTargetSize = (map[MinTouchTargetSizeKey] as Float).dp,
            ),
        )
    },
)

@Composable
fun rememberToggleDemoControl(state: ToggleDemoState = rememberToggleDemoState()) =
    remember(state) { ToggleDemoControl(state) }

/**
 * Controls for a [ToggleDemoState]. Demos of components built on [Toggle] or [ToggleButton] reuse it, naming the
 * value control for what it means there ([valueName]), leaving out [includeEnabledControl] when the enabled state
 * comes from elsewhere, and leaving out [includeStyleControls] when the component has no [ToggleStyle].
 */
@Stable
class ToggleDemoControl(
    val state: ToggleDemoState,
    valueName: String = "Value",
    includeEnabledControl: Boolean = true,
    includeStyleControls: Boolean = true,
) {
    val valueControl = Control.Toggle(
        name = valueName,
        value = { state.value },
        onValueChange = { state.value = it },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val disabledContentAlphaControl = Control.Slider(
        name = "Disabled content alpha",
        value = { state.disabledContentAlpha },
        onValueChange = { state.disabledContentAlpha = it },
    )

    val minTouchTargetSizeControl = Control.Slider(
        name = "Min touch target size",
        value = { state.minTouchTargetSize.value },
        onValueChange = { state.minTouchTargetSize = it.dp },
        valueRange = { 0f..128f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                disabledContentAlphaControl,
                minTouchTargetSizeControl,
            )
        },
    )

    val controls: PersistentList<Control> = buildList {
        add(valueControl)
        if (includeEnabledControl) add(enabledControl)
        if (includeStyleControls) add(styleControls)
    }.toPersistentList()
}

@Preview
@Composable
private fun ToggleDemoPreview() {
    PaletteTheme {
        ToggleDemo()
    }
}
