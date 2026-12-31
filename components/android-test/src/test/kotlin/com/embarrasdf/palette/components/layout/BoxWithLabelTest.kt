package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
class BoxWithLabelTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    /** The themed style. The content keeps its own size when the layout is wider than it. */
    @Test
    fun boxWithLabel(@TestParameter fixedWidth: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    BoxWithLabel(
                        label = "Label",
                        style = PaletteTheme.component.layout.boxWithLabel,
                        modifier = if (fixedWidth) Modifier.width(240.dp) else Modifier,
                    ) {
                        Box(modifier = Modifier.size(width = 96.dp, height = 64.dp).border(2.dp, Color.Black))
                    }
                }
            }
        }
    }

    /** The label on each edge. */
    @Test
    fun boxWithLabelPlacement(@TestParameter edge: Edge) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    val style = PaletteTheme.component.layout.boxWithLabel
                    BoxWithLabel(
                        label = "Label",
                        style = style.copy(labelPlacement = style.labelPlacement.copy(edge = edge)),
                    ) {
                        Box(modifier = Modifier.size(width = 96.dp, height = 64.dp).border(2.dp, Color.Black))
                    }
                }
            }
        }
    }
}
