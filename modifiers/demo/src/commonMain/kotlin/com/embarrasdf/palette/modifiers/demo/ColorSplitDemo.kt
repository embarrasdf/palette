package com.embarrasdf.palette.modifiers.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.modifiers.ColorSplitMode
import com.embarrasdf.palette.modifiers.colorSplit
import com.embarrasdf.palette.theme.PaletteTheme
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ColorSplitDemo(
    modifier: Modifier = Modifier,
    state: ColorSplitDemoState = rememberColorSplitDemoState(),
    control: ColorSplitDemoControl = rememberColorSplitDemoControl(state),
) {
    ModifierDemo(
        demoModifier = Modifier.colorSplit(
            xAmount = { state.xAmount },
            yAmount = { state.yAmount },
            colorMode = { state.colorMode },
        ),
        controls = control.controls,
        modifier = modifier,
    )
}

@Composable
fun rememberColorSplitDemoState(): ColorSplitDemoState =
    rememberSaveable(saver = ColorSplitDemoStateSaver) { ColorSplitDemoState() }

@Stable
class ColorSplitDemoState(
    xAmountInitial: Float = 0f,
    yAmountInitial: Float = 0f,
    colorModeInitial: ColorSplitMode = ColorSplitMode.RGB,
) {
    var xAmount by mutableStateOf(xAmountInitial)
        internal set
    var yAmount by mutableStateOf(yAmountInitial)
        internal set
    var colorMode by mutableStateOf(colorModeInitial)
        internal set
}

private const val XAmountKey = "xAmount"
private const val YAmountKey = "yAmount"
private const val ColorModeKey = "colorMode"

val ColorSplitDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            XAmountKey to value.xAmount,
            YAmountKey to value.yAmount,
            ColorModeKey to value.colorMode.name,
        )
    },
    restore = { map ->
        ColorSplitDemoState(
            xAmountInitial = map[XAmountKey] as Float,
            yAmountInitial = map[YAmountKey] as Float,
            colorModeInitial = ColorSplitMode.valueOf(map[ColorModeKey] as String),
        )
    },
)

@Composable
fun rememberColorSplitDemoControl(state: ColorSplitDemoState = rememberColorSplitDemoState()): ColorSplitDemoControl =
    remember(state) { ColorSplitDemoControl(state) }

@Stable
class ColorSplitDemoControl(
    val state: ColorSplitDemoState,
) {
    val colorModeControl = enumControl(
        name = "Color mode",
        values = { ColorSplitMode.entries },
        selectedValue = { state.colorMode },
        onValueChange = { state.colorMode = it },
    )

    val xAmountControl = Control.Slider(
        name = "X Amount",
        value = { state.xAmount },
        onValueChange = { state.xAmount = it },
        valueRange = { -1f..1f },
    )

    val yAmountControl = Control.Slider(
        name = "Y Amount",
        value = { state.yAmount },
        onValueChange = { state.yAmount = it },
        valueRange = { -1f..1f },
    )

    val controls = persistentListOf<Control>(
        colorModeControl,
        xAmountControl,
        yAmountControl,
    )
}

@Preview
@Composable
private fun ColorSplitDemoPreview() {
    PaletteTheme {
        ColorSplitDemo()
    }
}
