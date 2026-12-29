package com.embarrasdf.palette.modifiers.demo

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.ComponentDemoType
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.OffsetSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.modifiers.warp
import com.embarrasdf.palette.theme.PaletteTheme
import kotlinx.collections.immutable.persistentListOf

@Composable
fun WarpDemo(
    modifier: Modifier = Modifier,
    state: WarpDemoState = rememberWarpDemoState(),
    control: WarpDemoControl = rememberWarpDemoControl(state),
) {
    ModifierDemo(
        demoModifier = Modifier
            .warp(
                offset = { state.pointerOffset },
                radius = { state.radius },
                amount = { state.amount },
            )
            .pointerInput(control) {
                detectTapGestures(
                    onPress = { control.onPointerMoved(it) },
                    onTap = { control.onPointerMoved(it) },
                )
            }
            .pointerInput(control) {
                detectDragGestures { change, _ ->
                    change.consume()
                    control.onPointerMoved(change.position)
                }
            }
            .onSizeChanged { control.onSizeChanged(it) },
        controls = control.controls,
        state = rememberModifierDemoState(componentDemoTypeInitial = ComponentDemoType.Grid),
        modifier = modifier,
    )
}

@Composable
fun rememberWarpDemoState(): WarpDemoState = rememberSaveable(saver = WarpDemoStateSaver) { WarpDemoState() }

@Stable
class WarpDemoState(
    radiusInitial: Dp = 320.dp,
    amountInitial: Float = .2f,
    pointerOffsetInitial: Offset = Offset.Zero,
) {
    var radius by mutableStateOf(radiusInitial)
        internal set
    var amount by mutableStateOf(amountInitial)
        internal set
    var pointerOffset by mutableStateOf(pointerOffsetInitial)
        internal set
}

private const val RadiusKey = "radius"
private const val AmountKey = "amount"
private const val PointerOffsetKey = "pointerOffset"

val WarpDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            RadiusKey to value.radius.value,
            AmountKey to value.amount,
            PointerOffsetKey to save(value = value.pointerOffset, saver = OffsetSaver, scope = this),
        )
    },
    restore = { map ->
        WarpDemoState(
            radiusInitial = (map[RadiusKey] as Float).dp,
            amountInitial = map[AmountKey] as Float,
            pointerOffsetInitial = map.requireRestore(key = PointerOffsetKey, saver = OffsetSaver),
        )
    },
)

@Composable
fun rememberWarpDemoControl(state: WarpDemoState = rememberWarpDemoState()): WarpDemoControl =
    remember(state) { WarpDemoControl(state) }

@Stable
class WarpDemoControl(
    val state: WarpDemoState,
) {
    val amountControl = Control.Slider(
        name = "Amount",
        value = { state.amount },
        onValueChange = { state.amount = it },
        valueRange = { -5f..5f },
    )

    val radiusControl = Control.Slider(
        name = "Radius",
        value = { state.radius.value },
        onValueChange = { state.radius = it.dp },
        valueRange = { 0f..1000f },
    )

    val controls = persistentListOf<Control>(
        amountControl,
        radiusControl,
    )

    fun onSizeChanged(size: IntSize) {
        state.pointerOffset = Offset(x = size.width / 2f, y = size.height / 2f)
    }

    fun onPointerMoved(position: Offset) {
        state.pointerOffset = position
    }
}

@Preview
@Composable
private fun WarpDemoPreview() {
    PaletteTheme {
        WarpDemo()
    }
}
