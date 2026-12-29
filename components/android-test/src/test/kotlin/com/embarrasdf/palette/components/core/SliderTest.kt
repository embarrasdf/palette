package com.embarrasdf.palette.components.core

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class SliderTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun slider(@TestParameter isEnabled: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    Slider(
                        value = 0.5f,
                        onValueChange = {},
                        style = PaletteTheme.component.core.slider,
                        enabled = isEnabled,
                    )
                }
            }
        }
    }

    @Test
    fun rangeSlider(@TestParameter isEnabled: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    RangeSlider(
                        value = 0.25f..0.75f,
                        onValueChange = {},
                        style = PaletteTheme.component.core.rangeSlider,
                        enabled = isEnabled,
                    )
                }
            }
        }
    }
}
