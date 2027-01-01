package com.embarrasdf.palette.components.demo.geometry

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.state.DemoState
import com.embarrasdf.palette.components.demo.state.demoStateSaver
import com.embarrasdf.palette.components.demo.state.rememberDemoState
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.demo

val CircleDemo = demo(
    name = "Circle",
    rememberState = { rememberCircleDemoState() },
    controls = { state ->
        color(state::color)
        dropdown(state::drawStyle)
        if (state.drawStyle == CircleDrawStyle.Stroke) {
            slider(property = state::strokeWidth, range = 1.dp..100.dp)
        }
    },
) { state, modifier ->
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(PaletteTheme.semantic.color.surface),
    ) {
        drawCircle(
            color = state.color,
            style = when (state.drawStyle) {
                CircleDrawStyle.Fill -> Fill
                CircleDrawStyle.Stroke -> Stroke(width = state.strokeWidth.toPx())
            },
            radius = size.minDimension / 4f,
        )
    }
}

enum class CircleDrawStyle {
    Fill,
    Stroke,
}

@Composable
fun rememberCircleDemoState(color: Color = PaletteTheme.semantic.color.primary): CircleDemoState =
    rememberDemoState { CircleDemoState(colorInitial = color) }

@Stable
class CircleDemoState(
    colorInitial: Color = Color.Unspecified,
) : DemoState() {
    var color by saveable(colorInitial)
        internal set
    var drawStyle by saveable(CircleDrawStyle.Fill)
        internal set
    var strokeWidth by saveable(2.dp)
        internal set
}

val CircleDemoStateSaver = demoStateSaver { CircleDemoState() }

@Preview
@Composable
private fun Preview() {
    CircleDemo()
}
