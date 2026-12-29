package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.ToggleButton
import com.embarrasdf.palette.components.core.ToggleButtonStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo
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
    val token = state.buttonStyleTokenDemoState.token
    val contentColor = token.demoContentColor.toColor()
    val textStyle = PaletteTheme.component.core.text.headline.copy(color = contentColor)
    ToggleButton(
        value = state.toggleDemoState.value,
        onValueChange = { state.toggleDemoState.value = it },
        style = ToggleButtonStyle(
            buttonStyle = state.buttonStyleTokenDemoState.buttonStyle(PaletteTheme.component.core.button[token]),
        ),
        enabled = state.toggleDemoState.enabled,
        modifier = modifier,
    ) { isOn ->
        Text(text = if (isOn) "On" else "Off", style = textStyle)
    }
}

@Composable
fun rememberToggleButtonDemoState(
    stylesInitial: Map<ButtonStyleToken, ButtonStyle> = buttonStylesByToken(),
): ToggleButtonDemoState = rememberThemedSaveable(saver = ToggleButtonDemoStateSaver) {
    ToggleButtonDemoState(
        buttonStyleTokenDemoState = ButtonStyleTokenDemoState(
            tokenInitial = ButtonStyleToken.Secondary,
            buttonStyleDemoStates = stylesInitial.mapValues { (_, style) -> ButtonStyleDemoState(style) },
        ),
    )
}

@Stable
class ToggleButtonDemoState(
    val toggleDemoState: ToggleDemoState = ToggleDemoState(),
    val buttonStyleTokenDemoState: ButtonStyleTokenDemoState = ButtonStyleTokenDemoState(
        tokenInitial = ButtonStyleToken.Secondary,
    ),
)

private const val ToggleDemoStateKey = "toggleDemoState"
private const val ButtonStyleTokenDemoStateKey = "buttonStyleTokenDemoState"

val ToggleButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ToggleDemoStateKey to save(value = value.toggleDemoState, saver = ToggleDemoStateSaver, scope = this),
            ButtonStyleTokenDemoStateKey to save(
                value = value.buttonStyleTokenDemoState,
                saver = ButtonStyleTokenDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ToggleButtonDemoState(
            toggleDemoState = map.requireRestore(key = ToggleDemoStateKey, saver = ToggleDemoStateSaver),
            buttonStyleTokenDemoState = map.requireRestore(
                key = ButtonStyleTokenDemoStateKey,
                saver = ButtonStyleTokenDemoStateSaver,
            ),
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
    val toggleDemoControl = ToggleDemoControl(state = state.toggleDemoState, includeStyleControls = false)

    val toggleControls = Control.ControlColumn(
        name = "Toggle",
        indent = true,
        expandedInitial = true,
        controls = { toggleDemoControl.controls },
    )

    val buttonStyleTokenDemoControl = ButtonStyleTokenDemoControl(state = state.buttonStyleTokenDemoState)

    val buttonStyleTokenDemoControls = Control.ControlColumn(
        name = "Button",
        indent = true,
        expandedInitial = true,
        controls = { buttonStyleTokenDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        toggleControls,
        buttonStyleTokenDemoControls,
    )
}

@Preview
@Composable
private fun ToggleButtonDemoPreview() {
    PaletteTheme {
        ToggleButtonDemo()
    }
}
