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
import com.embarrasdf.palette.components.core.ToggleButton
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.core.demoContentColor
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleButtonStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleButtonStyleTokenSet
import com.embarrasdf.palette.theme.component.core.resolve
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import com.embarrasdf.palette.theme.semantic.color.toColor
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun ToggleButtonStyleScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberToggleButtonStyleScreenState(themeState = themeController)
    val control = rememberToggleButtonStyleScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Toggle button style",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        DemoList(
            items = ToggleButtonStyleToken.entries,
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { token ->
            var value by remember { mutableStateOf(false) }
            ToggleButton(
                value = value,
                onValueChange = { value = it },
                style = token.resolve(),
            ) { isOn ->
                Text(
                    text = if (isOn) "${token.name}: on" else "${token.name}: off",
                    style = PaletteTheme.component.core.text.headline.copy(
                        color = state.tokenSet(token).button.demoContentColor.toColor(),
                    ),
                )
            }
        }
    }
}

@Composable
fun rememberToggleButtonStyleScreenState(themeState: ThemeState): ToggleButtonStyleScreenState =
    remember(themeState) { ToggleButtonStyleScreenState(themeState = themeState) }

@Stable
class ToggleButtonStyleScreenState(
    val themeState: ThemeState,
) {
    fun tokenSet(token: ToggleButtonStyleToken): ToggleButtonStyleTokenSet =
        themeState.component.toggleButton.getValue(token)
}

@Composable
fun rememberToggleButtonStyleScreenControl(
    state: ToggleButtonStyleScreenState,
    themeController: ThemeController,
): ToggleButtonStyleScreenControl = remember(state, themeController) {
    ToggleButtonStyleScreenControl(state = state, themeController = themeController)
}

@Stable
class ToggleButtonStyleScreenControl(
    val state: ToggleButtonStyleScreenState,
    val themeController: ThemeController,
) {
    val controls: PersistentList<Control> = ToggleButtonStyleToken.entries.map { token ->
        fun setTokenSet(value: ToggleButtonStyleTokenSet) {
            themeController.updateComponent { it.copy(toggleButton = it.toggleButton + (token to value)) }
        }
        Control.ControlColumn(
            name = token.name,
            expandedInitial = true,
            controls = {
                persistentListOf(
                    enumControl(
                        name = "Button style",
                        values = { ButtonStyleToken.entries },
                        selectedValue = { state.tokenSet(token).button },
                        onValueChange = { setTokenSet(state.tokenSet(token).copy(button = it)) },
                    ),
                )
            },
        )
    }.toPersistentList()
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        ToggleButtonStyleScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}
