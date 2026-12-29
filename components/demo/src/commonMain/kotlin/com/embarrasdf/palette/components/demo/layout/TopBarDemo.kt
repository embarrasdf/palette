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
import com.embarrasdf.palette.components.layout.TopBar
import com.embarrasdf.palette.components.layout.TopBarStyle
import com.embarrasdf.palette.components.navigation.BackNavigationButton
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun TopBarDemo(
    modifier: Modifier = Modifier,
    state: TopBarDemoState = rememberTopBarDemoState(),
    control: TopBarDemoControl = rememberTopBarDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        TopBarDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.TopBarDemo(
    modifier: Modifier = Modifier,
    state: TopBarDemoState = rememberTopBarDemoState(),
) {
    TopBar(
        style = TopBarStyle(spacing = state.spacing, minHeight = state.minHeight),
        navButton = if (state.navButton) ({ TopBarDemoNavButton() }) else null,
        actions = if (state.actions) ({ TopBarDemoAction() }) else null,
        title = if (state.title) ({ TopBarDemoTitle() }) else null,
        modifier = modifier
            .align(Alignment.TopCenter),
    )
}

@Composable
private fun TopBarDemoNavButton() {
    BackNavigationButton(
        onClick = {},
        style = PaletteTheme.component.navigation.backNavigationButton,
    )
}

@Composable
private fun TopBarDemoAction() {
    Button(
        onClick = {},
        style = PaletteTheme.component.core.button.secondary,
    ) {
        Text(text = "Action", style = PaletteTheme.component.core.text.labelLarge)
    }
}

@Composable
private fun TopBarDemoTitle() {
    Text(text = "Title", style = PaletteTheme.component.core.text.titleLarge)
}

@Composable
fun rememberTopBarDemoState(styleInitial: TopBarStyle = PaletteTheme.component.layout.topBar): TopBarDemoState =
    rememberThemedSaveable(saver = TopBarDemoStateSaver) {
        TopBarDemoState(
            spacingInitial = styleInitial.spacing,
            minHeightInitial = styleInitial.minHeight,
        )
    }

@Stable
class TopBarDemoState(
    titleInitial: Boolean = true,
    navButtonInitial: Boolean = true,
    actionsInitial: Boolean = true,
    spacingInitial: Dp = 8.dp,
    minHeightInitial: Dp = 48.dp,
) {
    var title by mutableStateOf(titleInitial)
        internal set
    var navButton by mutableStateOf(navButtonInitial)
        internal set
    var actions by mutableStateOf(actionsInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set
    var minHeight by mutableStateOf(minHeightInitial)
        internal set
}

private const val TitleKey = "title"
private const val NavButtonKey = "navButton"
private const val ActionsKey = "actions"
private const val SpacingKey = "spacing"
private const val MinHeightKey = "minHeight"

val TopBarDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TitleKey to value.title,
            NavButtonKey to value.navButton,
            ActionsKey to value.actions,
            SpacingKey to value.spacing.value,
            MinHeightKey to value.minHeight.value,
        )
    },
    restore = { map ->
        TopBarDemoState(
            titleInitial = map[TitleKey] as Boolean,
            navButtonInitial = map[NavButtonKey] as Boolean,
            actionsInitial = map[ActionsKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
            minHeightInitial = (map[MinHeightKey] as Float).dp,
        )
    },
)

@Composable
fun rememberTopBarDemoControl(state: TopBarDemoState = rememberTopBarDemoState()): TopBarDemoControl =
    remember(state) { TopBarDemoControl(state) }

@Stable
class TopBarDemoControl(
    val state: TopBarDemoState,
) {
    val titleControl = Control.Toggle(
        name = "Title",
        value = { state.title },
        onValueChange = { state.title = it },
    )

    val navButtonControl = Control.Toggle(
        name = "Nav button",
        value = { state.navButton },
        onValueChange = { state.navButton = it },
    )

    val actionsControl = Control.Toggle(
        name = "Actions",
        value = { state.actions },
        onValueChange = { state.actions = it },
    )

    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..48f },
    )

    val minHeightControl = Control.Slider(
        name = "Min height",
        value = { state.minHeight.value },
        onValueChange = { state.minHeight = it.dp },
        valueRange = { 0f..128f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
                minHeightControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        titleControl,
        navButtonControl,
        actionsControl,
        styleControls,
    )
}

@Preview
@Composable
private fun TopBarDemoPreview() {
    PaletteTheme {
        TopBarDemo()
    }
}
