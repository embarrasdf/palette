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
import com.embarrasdf.palette.modifiers.pixelate
import com.embarrasdf.palette.theme.PaletteTheme
import kotlinx.collections.immutable.persistentListOf

@Composable
fun PixelateDemo(
    modifier: Modifier = Modifier,
    state: PixelateDemoState = rememberPixelateDemoState(),
    control: PixelateDemoControl = rememberPixelateDemoControl(state),
) {
    ModifierDemo(
        demoModifier = Modifier.pixelate(
            subdivisions = { state.subdivisions },
        ),
        controls = control.controls,
        modifier = modifier,
    )
}

@Composable
fun rememberPixelateDemoState(): PixelateDemoState =
    rememberSaveable(saver = PixelateDemoStateSaver) { PixelateDemoState() }

@Stable
class PixelateDemoState(
    subdivisionsInitial: Int = 0,
) {
    var subdivisions by mutableStateOf(subdivisionsInitial)
        internal set
}

private const val SubdivisionsKey = "subdivisions"

val PixelateDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            SubdivisionsKey to value.subdivisions,
        )
    },
    restore = { map ->
        PixelateDemoState(
            subdivisionsInitial = map[SubdivisionsKey] as Int,
        )
    },
)

@Composable
fun rememberPixelateDemoControl(state: PixelateDemoState = rememberPixelateDemoState()): PixelateDemoControl =
    remember(state) { PixelateDemoControl(state) }

@Stable
class PixelateDemoControl(
    val state: PixelateDemoState,
) {
    val subdivisionsControl = Control.Slider(
        name = "Subdivisions",
        value = { state.subdivisions.toFloat() },
        onValueChange = { state.subdivisions = it.toInt() },
        valueRange = { 0f..100f },
    )

    val controls = persistentListOf<Control>(
        subdivisionsControl,
    )
}

@Preview
@Composable
private fun PixelateDemoPreview() {
    PaletteTheme {
        PixelateDemo()
    }
}
