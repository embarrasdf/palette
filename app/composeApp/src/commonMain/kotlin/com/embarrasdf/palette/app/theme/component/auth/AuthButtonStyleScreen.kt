package com.embarrasdf.palette.app.theme.component.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.auth.AuthButton
import com.embarrasdf.palette.components.auth.AuthState
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleToken
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleTokenSet
import com.embarrasdf.palette.theme.component.auth.resolve
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.component.core.TextStyleToken
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

@Composable
fun AuthButtonStyleScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberAuthButtonStyleScreenState(themeState = themeController)
    val control = rememberAuthButtonStyleScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Auth button style",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        DemoList(
            items = AuthButtonStyleToken.entries,
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { token ->
            Column(
                verticalArrangement = Arrangement.spacedBy(PaletteTheme.semantic.dimension.spacing.small),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = token.name, style = PaletteTheme.component.core.text.labelMedium)
                AuthButton(
                    authState = AuthState.LoggedOut,
                    onLogInClick = {},
                    onLogOutClick = {},
                    style = token.resolve(),
                )
            }
        }
    }
}

@Composable
fun rememberAuthButtonStyleScreenState(themeState: ThemeState): AuthButtonStyleScreenState =
    remember(themeState) { AuthButtonStyleScreenState(themeState = themeState) }

@Stable
class AuthButtonStyleScreenState(
    val themeState: ThemeState,
) {
    fun tokenSet(token: AuthButtonStyleToken): AuthButtonStyleTokenSet = themeState.component.authButton.getValue(token)
}

@Composable
fun rememberAuthButtonStyleScreenControl(
    state: AuthButtonStyleScreenState,
    themeController: ThemeController,
): AuthButtonStyleScreenControl = remember(state, themeController) {
    AuthButtonStyleScreenControl(state = state, themeController = themeController)
}

@Stable
class AuthButtonStyleScreenControl(
    val state: AuthButtonStyleScreenState,
    val themeController: ThemeController,
) {
    val controls: PersistentList<Control> = AuthButtonStyleToken.entries.map { token ->
        fun setTokenSet(value: AuthButtonStyleTokenSet) {
            themeController.updateComponent { it.copy(authButton = it.authButton + (token to value)) }
        }
        Control.ControlColumn(
            name = token.name,
            expandedInitial = true,
            controls = {
                buildList<Control> {
                    add(
                        enumControl(
                            name = "Button style",
                            values = { ButtonStyleToken.entries },
                            selectedValue = { state.tokenSet(token).button },
                            onValueChange = { setTokenSet(state.tokenSet(token).copy(button = it)) },
                        ),
                    )
                    add(
                        enumControl(
                            name = "Text style",
                            values = { TextStyleToken.entries },
                            selectedValue = { state.tokenSet(token).textStyle },
                            onValueChange = { setTokenSet(state.tokenSet(token).copy(textStyle = it)) },
                        ),
                    )
                    add(
                        Control.Toggle(
                            name = "Override text color",
                            value = { state.tokenSet(token).textColor != null },
                            onValueChange = { isOverridden ->
                                val defaultColor = token.default.textColor ?: ColorToken.OnSurface
                                val textColor = defaultColor.takeIf { isOverridden }
                                setTokenSet(state.tokenSet(token).copy(textColor = textColor))
                            },
                        ),
                    )
                    state.tokenSet(token).textColor?.let { textColor ->
                        add(
                            enumControl(
                                name = "Text color",
                                values = { ColorToken.entries },
                                selectedValue = { state.tokenSet(token).textColor ?: textColor },
                                onValueChange = { setTokenSet(state.tokenSet(token).copy(textColor = it)) },
                            ),
                        )
                    }
                }.toPersistentList()
            },
        )
    }.toPersistentList()
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        AuthButtonStyleScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}
