package com.embarrasdf.palette.app.theme.component.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.Toggle
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleStyleTokenSet
import com.embarrasdf.palette.theme.component.core.resolve
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

@Composable
fun ToggleStyleScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberToggleStyleScreenState(themeState = themeController)
    val control = rememberToggleStyleScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Toggle style",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        DemoList(
            items = ToggleStyleToken.entries,
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { token ->
            var value by remember { mutableStateOf(false) }
            Toggle(
                value = value,
                onValueChange = { value = it },
                style = token.resolve(),
            ) { isOn ->
                Text(
                    text = if (isOn) "${token.name}: on" else "${token.name}: off",
                    style = PaletteTheme.component.core.text.headline,
                )
            }
        }
    }
}

@Composable
fun rememberToggleStyleScreenState(themeState: ThemeState): ToggleStyleScreenState =
    remember(themeState) { ToggleStyleScreenState(themeState = themeState) }

@Stable
class ToggleStyleScreenState(
    val themeState: ThemeState,
) {
    fun tokenSet(token: ToggleStyleToken): ToggleStyleTokenSet = themeState.component.toggle.getValue(token)
}

@Composable
fun rememberToggleStyleScreenControl(
    state: ToggleStyleScreenState,
    themeController: ThemeController,
): ToggleStyleScreenControl = remember(state, themeController) {
    ToggleStyleScreenControl(state = state, themeController = themeController)
}

@Stable
class ToggleStyleScreenControl(
    val state: ToggleStyleScreenState,
    val themeController: ThemeController,
) {
    val controls: PersistentList<Control> = ToggleStyleToken.entries.map { token ->
        fun setTokenSet(value: ToggleStyleTokenSet) {
            themeController.updateComponent { it.copy(toggle = it.toggle + (token to value)) }
        }
        val containerToggleControl = Control.Toggle(
            name = "Container",
            value = { state.tokenSet(token).container != null },
            onValueChange = { hasContainer ->
                setTokenSet(
                    state.tokenSet(token).copy(container = if (hasContainer) ButtonStyleToken.Secondary else null),
                )
            },
        )
        val containerControl = enumControl(
            name = "Container style",
            values = { ButtonStyleToken.entries },
            selectedValue = { state.tokenSet(token).container ?: ButtonStyleToken.Secondary },
            onValueChange = { setTokenSet(state.tokenSet(token).copy(container = it)) },
        )
        Control.ControlColumn(
            name = token.name,
            expandedInitial = true,
            controls = {
                buildList {
                    add(containerToggleControl)
                    if (state.tokenSet(token).container != null) add(containerControl)
                }.toPersistentList()
            },
        )
    }.toPersistentList()
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        ToggleStyleScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}
