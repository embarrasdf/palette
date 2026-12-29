package com.embarrasdf.palette.components.core

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class SecureTextFieldTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun secureTextField(
        @TestParameter revealed: Boolean,
        @TestParameter revealToggle: Boolean,
        @TestParameter isEnabled: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    SecureTextField(
                        state = rememberTextFieldState(initialText = "hunter2"),
                        style = PaletteTheme.component.core.secureTextField,
                        textObfuscationMode = TextObfuscationMode.Hidden,
                        revealed = revealed,
                        enabled = isEnabled,
                        onRevealedChange = if (revealToggle) {
                            {}
                        } else {
                            null
                        },
                        modifier = Modifier.width(200.dp),
                    )
                }
            }
        }
    }

    @Test
    fun secureTextFieldRevealTogglePlacement(@TestParameter edge: Edge) {
        paparazzi.snapshot {
            PaletteTheme {
                val style = PaletteTheme.component.core.secureTextField
                Surface(style = PaletteTheme.component.core.surface.default) {
                    SecureTextField(
                        state = rememberTextFieldState(initialText = "hunter2"),
                        style = style.copy(
                            revealTogglePlacement = style.revealTogglePlacement.copy(edge = edge),
                        ),
                        textObfuscationMode = TextObfuscationMode.Hidden,
                        onRevealedChange = {},
                        modifier = Modifier.width(200.dp),
                    )
                }
            }
        }
    }

    @Test
    fun secureTextFieldObfuscationCharacter() {
        paparazzi.snapshot {
            PaletteTheme {
                val style = PaletteTheme.component.core.secureTextField
                Surface(style = PaletteTheme.component.core.surface.default) {
                    SecureTextField(
                        state = rememberTextFieldState(initialText = "hunter2"),
                        style = style.copy(obfuscationCharacter = '*'),
                        textObfuscationMode = TextObfuscationMode.Hidden,
                        modifier = Modifier.width(200.dp),
                    )
                }
            }
        }
    }
}
