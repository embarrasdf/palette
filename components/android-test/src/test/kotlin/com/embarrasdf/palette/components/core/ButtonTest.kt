package com.embarrasdf.palette.components.core

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class ButtonTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun button(
        @TestParameter style: ButtonStyleToken,
        @TestParameter isEnabled: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    Button(
                        onClick = {},
                        style = PaletteTheme.component.core.button[style],
                        enabled = isEnabled,
                    ) {
                        Text(
                            text = "Button",
                            style = PaletteTheme.component.core.text.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
