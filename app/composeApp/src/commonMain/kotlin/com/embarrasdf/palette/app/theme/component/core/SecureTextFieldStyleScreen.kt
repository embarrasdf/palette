package com.embarrasdf.palette.app.theme.component.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.core.SecureTextField
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.SecureTextFieldStyleToken
import com.embarrasdf.palette.theme.component.core.SecureTextFieldStyleTokenSet
import com.embarrasdf.palette.theme.component.core.TextFieldStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleStyleToken
import com.embarrasdf.palette.theme.component.core.resolve
import com.embarrasdf.palette.theme.component.layout.EdgePlacementTokenSet
import com.embarrasdf.palette.theme.component.layout.withEdge
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import com.embarrasdf.palette.theme.semantic.layout.InlineSlotToken
import com.embarrasdf.palette.theme.semantic.layout.StackedSlotToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun SecureTextFieldStyleScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberSecureTextFieldStyleScreenState(themeState = themeController)
    val control = rememberSecureTextFieldStyleScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Secure text field style",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        DemoList(
            items = SecureTextFieldStyleToken.entries,
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { token ->
            var revealed by remember { mutableStateOf(false) }
            SecureTextField(
                state = rememberTextFieldState(initialText = token.name),
                style = token.resolve(),
                revealed = revealed,
                onRevealedChange = { revealed = it },
                modifier = Modifier.width(DemoWidth),
            )
        }
    }
}

private val DemoWidth = 240.dp

@Composable
fun rememberSecureTextFieldStyleScreenState(themeState: ThemeState): SecureTextFieldStyleScreenState =
    remember(themeState) { SecureTextFieldStyleScreenState(themeState = themeState) }

@Stable
class SecureTextFieldStyleScreenState(
    val themeState: ThemeState,
) {
    fun tokenSet(token: SecureTextFieldStyleToken): SecureTextFieldStyleTokenSet =
        themeState.component.secureTextField.getValue(token)
}

@Composable
fun rememberSecureTextFieldStyleScreenControl(
    state: SecureTextFieldStyleScreenState,
    themeController: ThemeController,
): SecureTextFieldStyleScreenControl = remember(state, themeController) {
    SecureTextFieldStyleScreenControl(state = state, themeController = themeController)
}

@Stable
class SecureTextFieldStyleScreenControl(
    val state: SecureTextFieldStyleScreenState,
    val themeController: ThemeController,
) {
    val controls: PersistentList<Control> = SecureTextFieldStyleToken.entries.map { token ->
        fun placement(): EdgePlacementTokenSet = state.tokenSet(token).revealTogglePlacement
        fun setPlacement(value: EdgePlacementTokenSet) {
            themeController.updateComponent {
                it.copy(
                    secureTextField = it.secureTextField +
                        (token to state.tokenSet(token).copy(revealTogglePlacement = value)),
                )
            }
        }
        Control.ControlColumn(
            name = token.name,
            expandedInitial = true,
            controls = {
                persistentListOf(
                    enumControl(
                        name = "Text field",
                        values = { TextFieldStyleToken.entries },
                        selectedValue = { state.tokenSet(token).textField },
                        onValueChange = { textField ->
                            themeController.updateComponent {
                                it.copy(
                                    secureTextField = it.secureTextField +
                                        (token to state.tokenSet(token).copy(textField = textField)),
                                )
                            }
                        },
                    ),
                    enumControl(
                        name = "Reveal toggle",
                        values = { ToggleStyleToken.entries },
                        selectedValue = { state.tokenSet(token).revealToggle },
                        onValueChange = { revealToggle ->
                            themeController.updateComponent {
                                it.copy(
                                    secureTextField = it.secureTextField +
                                        (token to state.tokenSet(token).copy(revealToggle = revealToggle)),
                                )
                            }
                        },
                    ),
                    Control.CharField(
                        name = "Obfuscation character",
                        value = { state.tokenSet(token).obfuscationCharacter },
                        onValueChange = { obfuscationCharacter ->
                            themeController.updateComponent {
                                it.copy(
                                    secureTextField = it.secureTextField +
                                        (
                                            token to
                                                state.tokenSet(token).copy(obfuscationCharacter = obfuscationCharacter)
                                            ),
                                )
                            }
                        },
                    ),
                    enumControl(
                        name = "Reveal toggle edge",
                        values = { Edge.entries },
                        selectedValue = { placement().edge },
                        onValueChange = { setPlacement(placement().withEdge(it)) },
                    ),
                    // The slot tokens on offer are the ones for the edge's axis.
                    when (val current = placement()) {
                        is EdgePlacementTokenSet.Inline -> enumControl(
                            name = "Reveal toggle slot",
                            values = { InlineSlotToken.entries },
                            selectedValue = { current.slot },
                            onValueChange = { setPlacement(current.copy(slot = it)) },
                        )
                        is EdgePlacementTokenSet.Stacked -> enumControl(
                            name = "Reveal toggle slot",
                            values = { StackedSlotToken.entries },
                            selectedValue = { current.slot },
                            onValueChange = { setPlacement(current.copy(slot = it)) },
                        )
                    },
                )
            },
        )
    }.toPersistentList()
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        SecureTextFieldStyleScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}
