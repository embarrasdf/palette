package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.Checkbox
import com.embarrasdf.palette.components.core.CheckboxStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun CheckboxDemo(
    modifier: Modifier = Modifier,
    state: CheckboxDemoState = rememberCheckboxDemoState(),
    control: CheckboxDemoControl = rememberCheckboxDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        CheckboxDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.CheckboxDemo(
    modifier: Modifier = Modifier,
    state: CheckboxDemoState = rememberCheckboxDemoState(),
) {
    val style = PaletteTheme.component.core.checkbox
    val toggleState = state.toggleDemoState
    Checkbox(
        isChecked = toggleState.value,
        onCheckedChange = { toggleState.value = it },
        style = style.copy(
            toggleStyle = toggleState.toggleStyle(style.toggleStyle),
            textStyle = state.textStyleDemoState.textStyle,
            contentPadding = state.contentPadding,
        ),
        enabled = toggleState.enabled,
        modifier = modifier
            .align(Alignment.Center),
    )
}

@Composable
fun rememberCheckboxDemoState(styleInitial: CheckboxStyle = PaletteTheme.component.core.checkbox): CheckboxDemoState =
    rememberThemedSaveable(saver = CheckboxDemoStateSaver) {
        CheckboxDemoState(
            contentPaddingInitial = styleInitial.contentPadding,
            toggleDemoState = ToggleDemoState(styleInitial = styleInitial.toggleStyle),
            textStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.textStyle),
        )
    }

@Stable
class CheckboxDemoState(
    contentPaddingInitial: PaddingValues = PaddingValues(),
    val toggleDemoState: ToggleDemoState = ToggleDemoState(),
    val textStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
) {
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val ContentPaddingKey = "contentPadding"
private const val ToggleDemoStateKey = "toggleDemoState"
private const val TextStyleDemoStateKey = "textStyleDemoState"

val CheckboxDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            ToggleDemoStateKey to save(
                value = value.toggleDemoState,
                saver = ToggleDemoStateSaver,
                scope = this,
            ),
            TextStyleDemoStateKey to save(
                value = value.textStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        CheckboxDemoState(
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            toggleDemoState = map.requireRestore(key = ToggleDemoStateKey, saver = ToggleDemoStateSaver),
            textStyleDemoState = map.requireRestore(key = TextStyleDemoStateKey, saver = TextStyleDemoStateSaver),
        )
    },
)

@Composable
fun rememberCheckboxDemoControl(state: CheckboxDemoState = rememberCheckboxDemoState()): CheckboxDemoControl =
    remember(state) { CheckboxDemoControl(state) }

@Stable
class CheckboxDemoControl(
    val state: CheckboxDemoState,
) {
    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val toggleDemoControl = ToggleDemoControl(state = state.toggleDemoState, valueName = "Checked")

    val toggleDemoControls = Control.ControlColumn(
        name = "Toggle",
        indent = true,
        expandedInitial = true,
        controls = { toggleDemoControl.controls },
    )

    val textStyleDemoControl = TextStyleDemoControl(state = state.textStyleDemoState)

    val textStyleDemoControls = Control.ControlColumn(
        name = "Text style",
        indent = true,
        controls = { textStyleDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        styleControls,
        toggleDemoControls,
        textStyleDemoControls,
    )
}

@Preview
@Composable
private fun CheckboxDemoPreview() {
    PaletteTheme {
        CheckboxDemo()
    }
}
