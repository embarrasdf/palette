package com.embarrasdf.palette.components.core

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class CheckboxTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun checkbox(
        @TestParameter isChecked: Boolean,
        @TestParameter isEnabled: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    Checkbox(
                        isChecked = isChecked,
                        onCheckedChange = {},
                        style = PaletteTheme.component.core.checkbox,
                        enabled = isEnabled,
                    )
                }
            }
        }
    }
}
