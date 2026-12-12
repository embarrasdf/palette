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
import com.embarrasdf.palette.components.core.ToggleButton
import com.embarrasdf.palette.components.core.ToggleButtonStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ToggleButtonDemo(
    modifier: Modifier = Modifier,
    state: ToggleButtonDemoState = rememberToggleButtonDemoState(),
    control: ToggleButtonDemoControl = rememberToggleButtonDemoControl(state = state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ToggleButtonDemo(
            state = state,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
fun DemoScope.ToggleButtonDemo(
    modifier: Modifier = Modifier,
    state: ToggleButtonDemoState = rememberToggleButtonDemoState(),
) {
    // Like any content on a button, the text's color is the caller's to match to the button's container,
    // as in ButtonDemo.
    val contentColor = when (state.buttonStyle) {
        ButtonStyleToken.Primary -> ColorToken.OnPrimary
        ButtonStyleToken.Secondary -> ColorToken.Secondary
        ButtonStyleToken.Tertiary -> ColorToken.Primary
    }.toColor()
    val textStyle = PaletteTheme.component.core.text.headline.copy(color = contentColor)
    ToggleButton(
        value = state.toggleDemoState.value,
        onValueChange = { state.toggleDemoState.value = it },
        style = ToggleButtonStyle(buttonStyle = PaletteTheme.component.core.button[state.buttonStyle]),
        enabled = state.toggleDemoState.enabled,
        modifier = modifier,
    ) { isOn ->
        Text(text = if (isOn) "On" else "Off", style = textStyle)
    }
}

@Composable
fun rememberToggleButtonDemoState(): ToggleButtonDemoState =
    rememberSaveable(saver = ToggleButtonDemoStateSaver) { ToggleButtonDemoState() }

@Stable
class ToggleButtonDemoState(
    val toggleDemoState: ToggleDemoState = ToggleDemoState(),
    buttonStyleInitial: ButtonStyleToken = ButtonStyleToken.Secondary,
) {
    var buttonStyle by mutableStateOf(buttonStyleInitial)
        internal set
}

private const val ToggleDemoStateKey = "toggleDemoState"
private const val ButtonStyleKey = "buttonStyle"

val ToggleButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ToggleDemoStateKey to save(value = value.toggleDemoState, saver = ToggleDemoStateSaver, scope = this),
            ButtonStyleKey to value.buttonStyle.name,
        )
    },
    restore = { map ->
        ToggleButtonDemoState(
            toggleDemoState = map.requireRestore(key = ToggleDemoStateKey, saver = ToggleDemoStateSaver),
            buttonStyleInitial = ButtonStyleToken.valueOf(map[ButtonStyleKey] as String),
        )
    },
)

@Composable
fun rememberToggleButtonDemoControl(state: ToggleButtonDemoState = rememberToggleButtonDemoState()) =
    remember(state) { ToggleButtonDemoControl(state) }

@Stable
class ToggleButtonDemoControl(
    val state: ToggleButtonDemoState,
) {
    val toggleDemoControl = ToggleDemoControl(state.toggleDemoState)

    val toggleControls = Control.ControlColumn(
        name = "Toggle",
        indent = true,
        expandedInitial = true,
        controls = { toggleDemoControl.controls },
    )

    val buttonStyleControl = enumControl(
        name = "Button style",
        values = { ButtonStyleToken.entries },
        selectedValue = { state.buttonStyle },
        onValueChange = { state.buttonStyle = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { persistentListOf(buttonStyleControl) },
    )

    val controls: PersistentList<Control> = persistentListOf(
        toggleControls,
        styleControls,
    )
}

@Preview
@Composable
private fun ToggleButtonDemoPreview() {
    PaletteTheme {
        ToggleButtonDemo()
    }
}
