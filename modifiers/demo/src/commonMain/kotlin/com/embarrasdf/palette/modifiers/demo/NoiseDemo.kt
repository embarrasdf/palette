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
import com.embarrasdf.palette.modifiers.NoiseColorMode
import com.embarrasdf.palette.modifiers.noise
import com.embarrasdf.palette.theme.PaletteTheme
import kotlinx.collections.immutable.persistentListOf

@Composable
fun NoiseDemo(
    modifier: Modifier = Modifier,
    state: NoiseDemoState = rememberNoiseDemoState(),
    control: NoiseDemoControl = rememberNoiseDemoControl(state),
) {
    ModifierDemo(
        demoModifier = Modifier.noise(
            amount = { state.amount },
            colorMode = state.colorMode,
        ),
        controls = control.controls,
        modifier = modifier,
    )
}

@Composable
fun rememberNoiseDemoState(): NoiseDemoState = rememberSaveable(saver = NoiseDemoStateSaver) { NoiseDemoState() }

@Stable
class NoiseDemoState(
    amountInitial: Float = 0f,
    colorModeInitial: NoiseColorMode = NoiseColorMode.Monochrome,
) {
    var amount by mutableStateOf(amountInitial)
        internal set
    var colorMode by mutableStateOf(colorModeInitial)
        internal set
}

private const val AmountKey = "amount"
private const val ColorModeKey = "colorMode"

val NoiseDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            AmountKey to value.amount,
            ColorModeKey to value.colorMode.name,
        )
    },
    restore = { map ->
        NoiseDemoState(
            amountInitial = map[AmountKey] as Float,
            colorModeInitial = NoiseColorMode.valueOf(map[ColorModeKey] as String),
        )
    },
)

@Composable
fun rememberNoiseDemoControl(state: NoiseDemoState = rememberNoiseDemoState()): NoiseDemoControl =
    remember(state) { NoiseDemoControl(state) }

@Stable
class NoiseDemoControl(
    val state: NoiseDemoState,
) {
    val amountControl = Control.Slider(
        name = "Amount",
        value = { state.amount },
        onValueChange = { state.amount = it },
        valueRange = { 0f..1f },
    )

    val colorModeControl = enumControl(
        name = "Color mode",
        values = { NoiseColorMode.entries },
        selectedValue = { state.colorMode },
        onValueChange = { state.colorMode = it },
    )

    val controls = persistentListOf<Control>(
        amountControl,
        colorModeControl,
    )
}

@Preview
@Composable
private fun NoiseDemoPreview() {
    PaletteTheme {
        NoiseDemo()
    }
}
