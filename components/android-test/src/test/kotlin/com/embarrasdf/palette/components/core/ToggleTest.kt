package com.embarrasdf.palette.components.core

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class ToggleTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun toggle(
        @TestParameter value: Boolean,
        @TestParameter isEnabled: Boolean,
        @TestParameter contained: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                val style = PaletteTheme.component.core.toggle
                val textStyle = PaletteTheme.component.core.text.headline
                Surface(style = PaletteTheme.component.core.surface.default) {
                    Toggle(
                        value = value,
                        onValueChange = {},
                        style = style.copy(
                            container = if (contained) PaletteTheme.component.core.button.secondary else null,
                        ),
                        enabled = isEnabled,
                    ) { isOn ->
                        Text(text = if (isOn) "On" else "Off", style = textStyle)
                    }
                }
            }
        }
    }
}
