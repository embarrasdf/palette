package com.embarrasdf.palette.components.demo.color

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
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
import com.embarrasdf.palette.components.color.ColorPicker
import com.embarrasdf.palette.components.color.ColorPickerControlsStyle
import com.embarrasdf.palette.components.color.ColorPickerStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.buildDemoControls
import com.embarrasdf.palette.components.demo.core.SliderStyleDemoState
import com.embarrasdf.palette.components.demo.core.SliderStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.sliderStyleDemoControls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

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
        style = state.colorPickerStyle,
        color = state.color,
        enabled = state.enabled,
        onColorChange = control::onColorChange,
        modifier = modifier
            .fillMaxWidth()
            .align(Alignment.Center)
            .navigationBarsPadding()
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

@Composable
fun rememberColorPickerDemoState(
    colorInitial: Color = PaletteTheme.semantic.color.primary,
    styleInitial: ColorPickerStyle = PaletteTheme.component.color.colorPicker,
): ColorPickerDemoState = rememberThemedSaveable(saver = ColorPickerDemoStateSaver) {
    ColorPickerDemoState(
        colorInitial = colorInitial,
        styleInitial = styleInitial,
    )
}

@Stable
class ColorPickerDemoState(
    colorInitial: Color,
    enabledInitial: Boolean = true,
    spacingInitial: Dp = 16.dp,
    controlsSpacingInitial: Dp = 8.dp,
    val colorDisplayStyleDemoState: ColorDisplayStyleDemoState = ColorDisplayStyleDemoState(),
    val labelStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
    val sliderStyleDemoState: SliderStyleDemoState = SliderStyleDemoState(),
) {
    var color by mutableStateOf(colorInitial)
        internal set

    var enabled by mutableStateOf(enabledInitial)
        internal set

    var spacing by mutableStateOf(spacingInitial)
        internal set

    var controlsSpacing by mutableStateOf(controlsSpacingInitial)
        internal set

    val colorPickerStyle: ColorPickerStyle
        get() = ColorPickerStyle(
            spacing = spacing,
            colorDisplayStyle = colorDisplayStyleDemoState.colorDisplayStyle,
            controlsStyle = ColorPickerControlsStyle(
                labelStyle = labelStyleDemoState.textStyle,
                sliderStyle = sliderStyleDemoState.sliderStyle,
                spacing = controlsSpacing,
            ),
        )

    constructor(
        colorInitial: Color,
        styleInitial: ColorPickerStyle,
    ) : this(
        colorInitial = colorInitial,
        spacingInitial = styleInitial.spacing,
        controlsSpacingInitial = styleInitial.controlsStyle.spacing,
        colorDisplayStyleDemoState = ColorDisplayStyleDemoState(styleInitial.colorDisplayStyle),
        labelStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.controlsStyle.labelStyle),
        sliderStyleDemoState = SliderStyleDemoState(styleInitial.controlsStyle.sliderStyle),
    )
}

private const val ColorKey = "color"
private const val EnabledKey = "enabled"
private const val SpacingKey = "spacing"
private const val ControlsSpacingKey = "controlsSpacing"
private const val ColorDisplayStyleDemoStateKey = "colorDisplayStyleDemoState"
private const val LabelStyleDemoStateKey = "labelStyleDemoState"
private const val SliderStyleDemoStateKey = "sliderStyleDemoState"

val ColorPickerDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ColorKey to save(value = value.color, saver = ColorSaver, scope = this),
            EnabledKey to value.enabled,
            SpacingKey to value.spacing.value,
            ControlsSpacingKey to value.controlsSpacing.value,
            ColorDisplayStyleDemoStateKey to save(
                value = value.colorDisplayStyleDemoState,
                saver = ColorDisplayStyleDemoStateSaver,
                scope = this,
            ),
            LabelStyleDemoStateKey to save(
                value = value.labelStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
            SliderStyleDemoStateKey to save(
                value = value.sliderStyleDemoState,
                saver = SliderStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ColorPickerDemoState(
            colorInitial = map.requireRestore(key = ColorKey, saver = ColorSaver),
            enabledInitial = map[EnabledKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
            controlsSpacingInitial = (map[ControlsSpacingKey] as Float).dp,
            colorDisplayStyleDemoState = map.requireRestore(
                key = ColorDisplayStyleDemoStateKey,
                saver = ColorDisplayStyleDemoStateSaver,
            ),
            labelStyleDemoState = map.requireRestore(
                key = LabelStyleDemoStateKey,
                saver = TextStyleDemoStateSaver,
            ),
            sliderStyleDemoState = map.requireRestore(
                key = SliderStyleDemoStateKey,
                saver = SliderStyleDemoStateSaver,
            ),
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

    val controlsSpacingControl = Control.Slider(
        name = "Controls spacing",
        value = { state.controlsSpacing.value },
        onValueChange = { state.controlsSpacing = it.dp },
        valueRange = { 0f..48f },
    )

    val colorDisplayStyleDemoControl = ColorDisplayStyleDemoControl(state = state.colorDisplayStyleDemoState)

    val colorDisplayStyleDemoControls = Control.ControlColumn(
        name = "Color display",
        indent = true,
        controls = { colorDisplayStyleDemoControl.controls },
    )

    val labelStyleDemoControl = TextStyleDemoControl(state = state.labelStyleDemoState)

    val labelStyleDemoControls = Control.ControlColumn(
        name = "Label style",
        indent = true,
        controls = { labelStyleDemoControl.controls },
    )

    val sliderStyleDemoControls = Control.ControlColumn(
        name = "Slider",
        indent = true,
        controls = {
            buildDemoControls {
                sliderStyleDemoControls(
                    state = state.sliderStyleDemoState,
                    includeDisabledControls = includeEnabledControl,
                )
            }
        },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
                controlsSpacingControl,
            )
        },
    )

    val controls: PersistentList<Control> = buildList {
        if (includeEnabledControl) add(enabledControl)
        add(styleControls)
        add(colorDisplayStyleDemoControls)
        add(labelStyleDemoControls)
        add(sliderStyleDemoControls)
    }.toPersistentList()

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
