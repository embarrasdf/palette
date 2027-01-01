package com.embarrasdf.palette.modifiers.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.demo.control.rememberDemoControls
import com.embarrasdf.palette.components.demo.state.DemoState
import com.embarrasdf.palette.components.demo.state.rememberDemoState
import com.embarrasdf.palette.modifiers.pixelate
import com.embarrasdf.palette.theme.PaletteTheme

@Composable
fun PixelateDemo(
    modifier: Modifier = Modifier,
    state: PixelateDemoState = rememberDemoState { PixelateDemoState() },
) {
    ModifierDemo(
        demoModifier = Modifier.pixelate(
            subdivisions = { state.subdivisions },
        ),
        controls = rememberDemoControls {
            slider(property = state::subdivisions, range = 0..100)
        },
        modifier = modifier,
    )
}

@Stable
class PixelateDemoState : DemoState() {
    var subdivisions by saveable(0)
        internal set
}

@Preview
@Composable
private fun PixelateDemoPreview() {
    PaletteTheme {
        PixelateDemo()
    }
}
