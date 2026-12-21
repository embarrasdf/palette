package com.embarrasdf.palette.components.core

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class RevealToggleTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun revealToggle(
        @TestParameter revealed: Boolean,
        @TestParameter isEnabled: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    RevealToggle(
                        revealed = revealed,
                        onRevealedChange = {},
                        style = PaletteTheme.component.core.revealToggle,
                        enabled = isEnabled,
                    )
                }
            }
        }
    }
}
