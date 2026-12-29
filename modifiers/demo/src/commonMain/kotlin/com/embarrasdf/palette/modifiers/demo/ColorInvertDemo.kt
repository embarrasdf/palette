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
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.modifiers.colorInvert
import com.embarrasdf.palette.theme.PaletteTheme
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ColorInvertDemo(
    modifier: Modifier = Modifier,
    state: ColorInvertDemoState = rememberColorInvertDemoState(),
    control: ColorInvertDemoControl = rememberColorInvertDemoControl(state),
) {
    ModifierDemo(
        demoModifier = Modifier.colorInvert(
            amount = { state.amount },
        ),
        controls = control.controls,
        modifier = modifier,
    )
}

@Composable
fun rememberColorInvertDemoState(): ColorInvertDemoState =
    rememberSaveable(saver = ColorInvertDemoStateSaver) { ColorInvertDemoState() }

@Stable
class ColorInvertDemoState(
    amountInitial: Float = 0f,
) {
    var amount by mutableStateOf(amountInitial)
        internal set
}

private const val AmountKey = "amount"

val ColorInvertDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            AmountKey to value.amount,
        )
    },
    restore = { map ->
        ColorInvertDemoState(
            amountInitial = map[AmountKey] as Float,
        )
    },
)

@Composable
fun rememberColorInvertDemoControl(
    state: ColorInvertDemoState = rememberColorInvertDemoState(),
): ColorInvertDemoControl = remember(state) { ColorInvertDemoControl(state) }

@Stable
class ColorInvertDemoControl(
    val state: ColorInvertDemoState,
) {
    val amountControl = Control.Slider(
        name = "Amount",
        value = { state.amount },
        onValueChange = { state.amount = it },
        valueRange = { 0f..1f },
    )

    val controls = persistentListOf<Control>(
        amountControl,
    )
}

@Preview
@Composable
private fun ColorInvertDemoPreview() {
    PaletteTheme {
        ColorInvertDemo()
    }
}
