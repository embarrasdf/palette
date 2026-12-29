package com.embarrasdf.palette.components.core

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class SurfaceTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun clickableSurface(@TestParameter isEnabled: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    Surface(
                        onClick = {},
                        style = PaletteTheme.component.core.surface.container,
                        enabled = isEnabled,
                    ) {
                        Text(
                            text = "Surface",
                            style = PaletteTheme.component.core.text.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}
