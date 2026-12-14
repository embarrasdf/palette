package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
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
class EdgeLayoutTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    /** Every slot, with the layout wider than its content so trailing sits at the far edge. */
    @Test
    fun edgeLayoutAllSlots(@TestParameter alignment: EdgeAlignment) {
        val slotStyle = EdgeSlotStyle(alignment = alignment, spacing = 8.dp)
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    EdgeLayout(
                        style = EdgeLayoutStyle(
                            leading = slotStyle,
                            trailing = slotStyle,
                            top = slotStyle,
                            bottom = slotStyle,
                        ),
                        leading = { Block(color = Color.Red, width = 24.dp, height = 24.dp) },
                        trailing = { Block(color = Color.Blue, width = 32.dp, height = 16.dp) },
                        top = { Block(color = Color.Green, width = 48.dp, height = 16.dp) },
                        bottom = { Block(color = Color.Magenta, width = 64.dp, height = 16.dp) },
                        modifier = Modifier.width(240.dp),
                    ) {
                        Block(color = Color.Black, width = 96.dp, height = 64.dp)
                    }
                }
            }
        }
    }

    /** A single placement, wrapping its content. */
    @Test
    fun edgeLayoutPlacement(@TestParameter edge: Edge) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    EdgeLayout(
                        placement = EdgePlacement(edge = edge, slotStyle = EdgeSlotStyle(spacing = 8.dp)),
                        edgeContent = { Block(color = Color.Red, width = 24.dp, height = 24.dp) },
                    ) {
                        Block(color = Color.Black, width = 96.dp, height = 64.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Block(
    color: Color,
    width: Dp,
    height: Dp,
) {
    Box(modifier = Modifier.size(width = width, height = height).border(width = 2.dp, color = color))
}
