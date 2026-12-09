package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.Toggle
import com.embarrasdf.palette.components.core.ToggleStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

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
        style = state.toggleStyle(base = PaletteTheme.component.core.toggle),
        enabled = state.enabled,
        modifier = modifier,
    ) { isOn ->
        Text(text = if (isOn) "On" else "Off", style = textStyle)
    }
}

@Composable
fun rememberToggleDemoState(): ToggleDemoState = rememberSaveable(saver = ToggleDemoStateSaver) { ToggleDemoState() }

@Stable
class ToggleDemoState(
    valueInitial: Boolean = false,
    enabledInitial: Boolean = true,
    containedInitial: Boolean = false,
) {
    var value by mutableStateOf(valueInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var contained by mutableStateOf(containedInitial)
        internal set
}

/** Applies this state's style choices to [base], such as the toggle inside another component's style. */
@Composable
fun ToggleDemoState.toggleStyle(base: ToggleStyle): ToggleStyle =
    base.copy(container = if (contained) PaletteTheme.component.core.button.secondary else null)

private const val ValueKey = "value"
private const val EnabledKey = "enabled"
private const val ContainedKey = "contained"

val ToggleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ValueKey to value.value,
            EnabledKey to value.enabled,
            ContainedKey to value.contained,
        )
    },
    restore = { map ->
        ToggleDemoState(
            valueInitial = map[ValueKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
            containedInitial = map[ContainedKey] as Boolean,
        )
    },
)

@Composable
fun rememberToggleDemoControl(state: ToggleDemoState = rememberToggleDemoState()) =
    remember(state) { ToggleDemoControl(state) }

/**
 * Controls for a [ToggleDemoState]. Demos of components built on [Toggle] reuse it, naming the value control
 * for what it means there ([valueName]) and leaving out [includeEnabledControl] when the enabled state comes
 * from elsewhere.
 */
@Stable
class ToggleDemoControl(
    val state: ToggleDemoState,
    valueName: String = "Value",
    includeEnabledControl: Boolean = true,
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

    val containedControl = Control.Toggle(
        name = "Container",
        value = { state.contained },
        onValueChange = { state.contained = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { persistentListOf(containedControl) },
    )

    val controls: PersistentList<Control> = if (includeEnabledControl) {
        persistentListOf(valueControl, enabledControl, styleControls)
    } else {
        persistentListOf(valueControl, styleControls)
    }
}

@Preview
@Composable
private fun ToggleDemoPreview() {
    PaletteTheme {
        ToggleDemo()
    }
}
