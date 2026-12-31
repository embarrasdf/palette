package com.embarrasdf.palette.components.demo.control

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class ColorControlTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    /** The narrow width is that of a demo's side panel on a large screen. */
    @Test
    fun colorControl(
        @TestParameter("252", "380") width: Int,
        @TestParameter isOpaque: Boolean,
    ) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(
                    style = PaletteTheme.component.core.surface.default,
                    modifier = Modifier.width(width.dp),
                ) {
                    ColorControl(
                        control = Control.Color(
                            name = "Border Color",
                            color = { if (isOpaque) Color.Gray else Color.Gray.copy(alpha = 0.5f) },
                            onColorChange = {},
                        ),
                        style = PaletteTheme.component.demo.style.controlsStyle.color,
                    )
                }
            }
        }
    }
}
