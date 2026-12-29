package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoControl
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoState
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.IconDemoControl
import com.embarrasdf.palette.components.demo.core.IconDemoState
import com.embarrasdf.palette.components.demo.core.IconDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.media.SkipBackButton
import com.embarrasdf.palette.components.media.SkipButton
import com.embarrasdf.palette.components.media.SkipButtonStyle
import com.embarrasdf.palette.components.media.SkipIconStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun SkipButtonDemo(
    modifier: Modifier = Modifier,
    state: SkipButtonDemoState = rememberSkipButtonDemoState(),
    control: SkipButtonDemoControl = rememberSkipButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        SkipButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.SkipButtonDemo(
    modifier: Modifier = Modifier,
    state: SkipButtonDemoState = rememberSkipButtonDemoState(),
) {
    val skipBackStyle = PaletteTheme.component.media.skipBackButton
    val skipStyle = PaletteTheme.component.media.skipButton
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .align(Alignment.Center),
    ) {
        SkipBackButton(
            onClick = {},
            enabled = state.enabled,
            style = skipBackStyle.copy(
                buttonStyle = state.buttonStyleDemoState.buttonStyle(skipBackStyle.buttonStyle),
                skipIconStyle = SkipIconStyle(iconStyle = state.iconDemoState.iconStyle),
            ),
            modifier = Modifier.size(52.dp),
        )
        SkipButton(
            onClick = {},
            enabled = state.enabled,
            style = skipStyle.copy(
                buttonStyle = state.buttonStyleDemoState.buttonStyle(skipStyle.buttonStyle),
                skipIconStyle = SkipIconStyle(iconStyle = state.iconDemoState.iconStyle),
            ),
            modifier = Modifier.size(52.dp),
        )
    }
}

@Composable
fun rememberSkipButtonDemoState(
    styleInitial: SkipButtonStyle = PaletteTheme.component.media.skipButton,
): SkipButtonDemoState = rememberThemedSaveable(saver = SkipButtonDemoStateSaver) {
    SkipButtonDemoState(
        buttonStyleDemoState = ButtonStyleDemoState(styleInitial.buttonStyle),
        iconDemoState = IconDemoState(styleInitial = styleInitial.skipIconStyle.iconStyle),
    )
}

/** The skip and skip back buttons share the values edited in this demo. */
@Stable
class SkipButtonDemoState(
    enabledInitial: Boolean = true,
    val buttonStyleDemoState: ButtonStyleDemoState = ButtonStyleDemoState(),
    val iconDemoState: IconDemoState = IconDemoState(),
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
}

private const val EnabledKey = "enabled"
private const val ButtonStyleDemoStateKey = "buttonStyleDemoState"
private const val IconDemoStateKey = "iconDemoState"

val SkipButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            ButtonStyleDemoStateKey to save(
                value = value.buttonStyleDemoState,
                saver = ButtonStyleDemoStateSaver,
                scope = this,
            ),
            IconDemoStateKey to save(value = value.iconDemoState, saver = IconDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        SkipButtonDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            buttonStyleDemoState = map.requireRestore(key = ButtonStyleDemoStateKey, saver = ButtonStyleDemoStateSaver),
            iconDemoState = map.requireRestore(key = IconDemoStateKey, saver = IconDemoStateSaver),
        )
    },
)

@Composable
fun rememberSkipButtonDemoControl(state: SkipButtonDemoState = rememberSkipButtonDemoState()): SkipButtonDemoControl =
    remember(state) { SkipButtonDemoControl(state) }

@Stable
class SkipButtonDemoControl(
    val state: SkipButtonDemoState,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val buttonStyleDemoControl = ButtonStyleDemoControl(
        state = state.buttonStyleDemoState,
        includeMinWidthControl = false,
        includeMinHeightControl = false,
    )

    val buttonStyleDemoControls = Control.ControlColumn(
        name = "Button",
        indent = true,
        controls = { buttonStyleDemoControl.controls },
    )

    val iconDemoControl = IconDemoControl(state = state.iconDemoState)

    val iconDemoControls = Control.ControlColumn(
        name = "Icon",
        indent = true,
        controls = { iconDemoControl.controls },
    )

    val controls = persistentListOf(
        enabledControl,
        buttonStyleDemoControls,
        iconDemoControls,
    )
}

@Preview
@Composable
private fun SkipButtonDemoPreview() {
    PaletteTheme {
        SkipButtonDemo()
    }
}
