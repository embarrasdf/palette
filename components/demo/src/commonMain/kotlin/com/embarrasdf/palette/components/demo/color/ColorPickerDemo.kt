package com.embarrasdf.palette.components.demo.color

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.color.ColorPicker
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ColorPickerDemo(
    modifier: Modifier = Modifier,
    state: ColorPickerDemoState = rememberColorPickerDemoState(),
    control: ColorPickerDemoControl = rememberColorPickerDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ColorPickerDemo(
            state = state,
            control = control,
        )
    }
}

@Composable
fun DemoScope.ColorPickerDemo(
    modifier: Modifier = Modifier,
    state: ColorPickerDemoState = rememberColorPickerDemoState(),
    control: ColorPickerDemoControl = rememberColorPickerDemoControl(state),
) {
    ColorPicker(
        style = PaletteTheme.component.color.colorPicker.copy(
            spacing = state.spacing,
        ),
        color = state.color,
        enabled = state.enabled,
        onColorChange = control::onColorChange,
        modifier = modifier
            .fillMaxWidth()
            .align(Alignment.Center)
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

@Composable
fun rememberColorPickerDemoState(
    colorInitial: Color = PaletteTheme.semantic.color.primary,
    spacingInitial: Dp = PaletteTheme.component.color.colorPicker.spacing,
): ColorPickerDemoState = rememberSaveable(
    saver = ColorPickerDemoStateSaver,
) {
    ColorPickerDemoState(
        colorInitial = colorInitial,
        spacingInitial = spacingInitial,
    )
}

@Stable
class ColorPickerDemoState(
    colorInitial: Color,
    enabledInitial: Boolean = true,
    spacingInitial: Dp = 16.dp,
) {
    var color by mutableStateOf(colorInitial)
        internal set

    var enabled by mutableStateOf(enabledInitial)
        internal set

    var spacing by mutableStateOf(spacingInitial)
        internal set
}

private const val ColorKey = "color"
private const val EnabledKey = "enabled"
private const val SpacingKey = "spacing"

val ColorPickerDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ColorKey to save(value = value.color, saver = ColorSaver, scope = this),
            EnabledKey to value.enabled,
            SpacingKey to value.spacing.value,
        )
    },
    restore = { map ->
        ColorPickerDemoState(
            colorInitial = map.requireRestore(key = ColorKey, saver = ColorSaver),
            enabledInitial = map[EnabledKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
        )
    },
)

@Composable
fun rememberColorPickerDemoControl(state: ColorPickerDemoState): ColorPickerDemoControl =
    remember(state) { ColorPickerDemoControl(state) }

@Stable
class ColorPickerDemoControl(
    val state: ColorPickerDemoState,
    includeEnabledControl: Boolean = true,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..48f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
            )
        },
    )

    val controls: PersistentList<Control> = if (includeEnabledControl) {
        persistentListOf(enabledControl, styleControls)
    } else {
        persistentListOf(styleControls)
    }

    fun onColorChange(color: Color) {
        state.color = color
    }
}

@Preview
@Composable
private fun ColorPickerDemoPreview() {
    PaletteTheme {
        ColorPickerDemo()
    }
}
