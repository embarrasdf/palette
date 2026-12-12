package com.embarrasdf.palette.components.core

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class ToggleButtonTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun toggleButton(
        @TestParameter value: Boolean,
        @TestParameter isEnabled: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                val textStyle = PaletteTheme.component.core.text.headline
                Surface(style = PaletteTheme.component.core.surface.default) {
                    ToggleButton(
                        value = value,
                        onValueChange = {},
                        style = PaletteTheme.component.core.toggleButton,
                        enabled = isEnabled,
                    ) { isOn ->
                        Text(text = if (isOn) "On" else "Off", style = textStyle)
                    }
                }
            }
        }
    }
}
