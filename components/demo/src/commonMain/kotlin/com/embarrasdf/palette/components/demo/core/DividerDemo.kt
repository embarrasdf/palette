package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.HorizontalDivider
import com.embarrasdf.palette.components.core.HorizontalDividerStyle
import com.embarrasdf.palette.components.core.VerticalDivider
import com.embarrasdf.palette.components.core.VerticalDividerStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun DividerDemo(
    modifier: Modifier = Modifier,
    state: DividerDemoState = rememberDividerDemoState(),
    control: DividerDemoControl = rememberDividerDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        DividerDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.DividerDemo(
    modifier: Modifier = Modifier,
    state: DividerDemoState = rememberDividerDemoState(),
) {
    val dividerModifier = modifier
        .align(Alignment.Center)
        .padding(PaletteTheme.semantic.dimension.spacing.medium)
    when (state.orientation) {
        DividerOrientation.Horizontal -> HorizontalDivider(
            style = HorizontalDividerStyle(thickness = state.thickness, color = state.color),
            modifier = dividerModifier,
        )
        DividerOrientation.Vertical -> VerticalDivider(
            style = VerticalDividerStyle(thickness = state.thickness, color = state.color),
            modifier = dividerModifier,
        )
    }
}

enum class DividerOrientation {
    Horizontal,
    Vertical,
}

@Composable
fun rememberDividerDemoState(
    styleInitial: HorizontalDividerStyle = PaletteTheme.component.core.horizontalDivider,
): DividerDemoState = rememberThemedSaveable(saver = DividerDemoStateSaver) {
    DividerDemoState(
        thicknessInitial = styleInitial.thickness,
        colorInitial = styleInitial.color,
    )
}

@Stable
class DividerDemoState(
    orientationInitial: DividerOrientation = DividerOrientation.Horizontal,
    thicknessInitial: Dp = 1.dp,
    colorInitial: Color = Color.Unspecified,
) {
    var orientation by mutableStateOf(orientationInitial)
        internal set
    var thickness by mutableStateOf(thicknessInitial)
        internal set
    var color by mutableStateOf(colorInitial)
        internal set
}

private const val OrientationKey = "orientation"
private const val ThicknessKey = "thickness"
private const val ColorKey = "color"

val DividerDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            OrientationKey to value.orientation,
            ThicknessKey to value.thickness.value,
            ColorKey to save(value = value.color, saver = ColorSaver, scope = this),
        )
    },
    restore = { map ->
        DividerDemoState(
            orientationInitial = map[OrientationKey] as DividerOrientation,
            thicknessInitial = (map[ThicknessKey] as Float).dp,
            colorInitial = map.requireRestore(key = ColorKey, saver = ColorSaver),
        )
    },
)

@Composable
fun rememberDividerDemoControl(state: DividerDemoState = rememberDividerDemoState()): DividerDemoControl =
    remember(state) { DividerDemoControl(state) }

@Stable
class DividerDemoControl(
    val state: DividerDemoState,
) {
    val orientationControl = enumControl(
        name = "Orientation",
        values = { DividerOrientation.entries },
        selectedValue = { state.orientation },
        onValueChange = { state.orientation = it },
    )

    val thicknessControl = Control.Slider(
        name = "Thickness",
        value = { state.thickness.value },
        onValueChange = { state.thickness = it.dp },
        valueRange = { 0f..32f },
    )

    val colorControl = Control.Color(
        name = "Color",
        color = { state.color },
        onColorChange = { state.color = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                thicknessControl,
                colorControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        orientationControl,
        styleControls,
    )
}

@Preview
@Composable
private fun DividerDemoPreview() {
    PaletteTheme {
        DividerDemo()
    }
}
