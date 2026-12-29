package com.embarrasdf.palette.components.demo.layout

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.FloatingAction
import com.embarrasdf.palette.components.layout.FloatingActionStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun FloatingActionDemo(
    modifier: Modifier = Modifier,
    state: FloatingActionDemoState = rememberFloatingActionDemoState(),
    control: FloatingActionDemoControl = rememberFloatingActionDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        FloatingActionDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.FloatingActionDemo(
    modifier: Modifier = Modifier,
    state: FloatingActionDemoState = rememberFloatingActionDemoState(),
) {
    FloatingAction(
        style = FloatingActionStyle(spacing = state.spacing),
        modifier = modifier
            .align(Alignment.BottomCenter),
    ) {
        Button(
            onClick = {},
            style = PaletteTheme.component.core.button.secondary,
        ) {
            Text(text = "Action", style = PaletteTheme.component.core.text.labelLarge)
        }
    }
}

@Composable
fun rememberFloatingActionDemoState(
    styleInitial: FloatingActionStyle = PaletteTheme.component.layout.floatingAction,
): FloatingActionDemoState = rememberThemedSaveable(saver = FloatingActionDemoStateSaver) {
    FloatingActionDemoState(
        spacingInitial = styleInitial.spacing,
    )
}

@Stable
class FloatingActionDemoState(
    spacingInitial: Dp = 8.dp,
) {
    var spacing by mutableStateOf(spacingInitial)
        internal set
}

private const val SpacingKey = "spacing"

val FloatingActionDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            SpacingKey to value.spacing.value,
        )
    },
    restore = { map ->
        FloatingActionDemoState(
            spacingInitial = (map[SpacingKey] as Float).dp,
        )
    },
)

@Composable
fun rememberFloatingActionDemoControl(
    state: FloatingActionDemoState = rememberFloatingActionDemoState(),
): FloatingActionDemoControl = remember(state) { FloatingActionDemoControl(state) }

@Stable
class FloatingActionDemoControl(
    val state: FloatingActionDemoState,
) {
    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..64f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        styleControls,
    )
}

@Preview
@Composable
private fun FloatingActionDemoPreview() {
    PaletteTheme {
        FloatingActionDemo()
    }
}
