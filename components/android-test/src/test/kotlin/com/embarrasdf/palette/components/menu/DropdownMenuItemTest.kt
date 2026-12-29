package com.embarrasdf.palette.components.menu

import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class DropdownMenuItemTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun dropdownMenuItem(@TestParameter isEnabled: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    DropdownMenuItem(
                        text = { Text(text = "Item", style = PaletteTheme.component.core.text.bodyMedium) },
                        onClick = {},
                        style = PaletteTheme.component.menu.dropdownMenuItem,
                        enabled = isEnabled,
                    )
                }
            }
        }
    }
}
