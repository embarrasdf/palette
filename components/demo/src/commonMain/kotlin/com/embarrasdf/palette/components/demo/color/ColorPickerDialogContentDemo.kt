package com.embarrasdf.palette.components.demo.color

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import com.embarrasdf.palette.components.color.ColorPickerDialogContent
import com.embarrasdf.palette.components.color.ColorPickerDialogContentStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.layout.dialog.ConfirmCancelButtonRowDemoControl
import com.embarrasdf.palette.components.demo.layout.dialog.ConfirmCancelButtonRowDemoState
import com.embarrasdf.palette.components.demo.layout.dialog.ConfirmCancelButtonRowDemoStateSaver
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ColorPickerDialogContentDemo(
    modifier: Modifier = Modifier,
    state: ColorPickerDialogContentDemoState = rememberColorPickerDialogContentDemoState(),
    control: ColorPickerDialogContentDemoControl = rememberColorPickerDialogContentDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ColorPickerDialogContentDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ColorPickerDialogContentDemo(
    modifier: Modifier = Modifier,
    state: ColorPickerDialogContentDemoState = rememberColorPickerDialogContentDemoState(),
) {
    val style = PaletteTheme.component.color.colorPickerDialogContent
    val pickerState = state.colorPickerDemoState
    ColorPickerDialogContent(
        color = pickerState.color,
        onColorChange = { pickerState.color = it },
        onConfirm = {},
        onDismissRequest = {},
        style = style.copy(
            colorPickerStyle = style.colorPickerStyle.copy(spacing = pickerState.spacing),
            confirmCancelButtonRowStyle = style.confirmCancelButtonRowStyle.copy(
                spacing = state.confirmCancelButtonRowDemoState.spacing,
            ),
            spacing = state.spacing,
            padding = state.padding,
            buttonRowSpacing = state.buttonRowSpacing,
        ),
        modifier = modifier
            .align(Alignment.Center),
    )
}

@Composable
fun rememberColorPickerDialogContentDemoState(
    styleInitial: ColorPickerDialogContentStyle = PaletteTheme.component.color.colorPickerDialogContent,
    colorInitial: Color = PaletteTheme.semantic.color.primary,
): ColorPickerDialogContentDemoState = rememberSaveable(saver = ColorPickerDialogContentDemoStateSaver) {
    ColorPickerDialogContentDemoState(
        spacingInitial = styleInitial.spacing,
        paddingInitial = styleInitial.padding,
        buttonRowSpacingInitial = styleInitial.buttonRowSpacing,
        colorPickerDemoState = ColorPickerDemoState(
            colorInitial = colorInitial,
            spacingInitial = styleInitial.colorPickerStyle.spacing,
        ),
        confirmCancelButtonRowDemoState = ConfirmCancelButtonRowDemoState(
            spacingInitial = styleInitial.confirmCancelButtonRowStyle.spacing,
        ),
    )
}

@Stable
class ColorPickerDialogContentDemoState(
    spacingInitial: Dp = 16.dp,
    paddingInitial: PaddingValues = PaddingValues(),
    buttonRowSpacingInitial: Dp = 24.dp,
    val colorPickerDemoState: ColorPickerDemoState = ColorPickerDemoState(colorInitial = Color.Red),
    val confirmCancelButtonRowDemoState: ConfirmCancelButtonRowDemoState = ConfirmCancelButtonRowDemoState(),
) {
    var spacing by mutableStateOf(spacingInitial)
        internal set
    var padding by mutableStateOf(paddingInitial)
        internal set
    var buttonRowSpacing by mutableStateOf(buttonRowSpacingInitial)
        internal set
}

private const val SpacingKey = "spacing"
private const val PaddingKey = "padding"
private const val ButtonRowSpacingKey = "buttonRowSpacing"
private const val ColorPickerDemoStateKey = "colorPickerDemoState"
private const val ConfirmCancelButtonRowDemoStateKey = "confirmCancelButtonRowDemoState"

val ColorPickerDialogContentDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            SpacingKey to value.spacing.value,
            PaddingKey to save(value = value.padding, saver = PaddingValuesSaver, scope = this),
            ButtonRowSpacingKey to value.buttonRowSpacing.value,
            ColorPickerDemoStateKey to save(
                value = value.colorPickerDemoState,
                saver = ColorPickerDemoStateSaver,
                scope = this,
            ),
            ConfirmCancelButtonRowDemoStateKey to save(
                value = value.confirmCancelButtonRowDemoState,
                saver = ConfirmCancelButtonRowDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ColorPickerDialogContentDemoState(
            spacingInitial = (map[SpacingKey] as Float).dp,
            paddingInitial = map.requireRestore(key = PaddingKey, saver = PaddingValuesSaver),
            buttonRowSpacingInitial = (map[ButtonRowSpacingKey] as Float).dp,
            colorPickerDemoState = map.requireRestore(key = ColorPickerDemoStateKey, saver = ColorPickerDemoStateSaver),
            confirmCancelButtonRowDemoState = map.requireRestore(
                key = ConfirmCancelButtonRowDemoStateKey,
                saver = ConfirmCancelButtonRowDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberColorPickerDialogContentDemoControl(
    state: ColorPickerDialogContentDemoState = rememberColorPickerDialogContentDemoState(),
): ColorPickerDialogContentDemoControl = remember(state) { ColorPickerDialogContentDemoControl(state) }

@Stable
class ColorPickerDialogContentDemoControl(
    val state: ColorPickerDialogContentDemoState,
) {
    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..48f },
    )

    val paddingControl = paddingValuesControls(
        name = "Padding",
        value = { state.padding },
        onValueChange = { state.padding = it },
    )

    val buttonRowSpacingControl = Control.Slider(
        name = "Button row spacing",
        value = { state.buttonRowSpacing.value },
        onValueChange = { state.buttonRowSpacing = it.dp },
        valueRange = { 0f..48f },
    )

    val colorPickerDemoControl =
        ColorPickerDemoControl(state = state.colorPickerDemoState, includeEnabledControl = false)

    val colorPickerDemoControls = Control.ControlColumn(
        name = "Color picker",
        indent = true,
        controls = { colorPickerDemoControl.controls },
    )

    val confirmCancelButtonRowDemoControl =
        ConfirmCancelButtonRowDemoControl(
            state = state.confirmCancelButtonRowDemoState,
            includeEnabledControl = false,
            includeCancelControl = false,
        )

    val confirmCancelButtonRowDemoControls = Control.ControlColumn(
        name = "Button row",
        indent = true,
        controls = { confirmCancelButtonRowDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
                paddingControl,
                buttonRowSpacingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        styleControls,
        colorPickerDemoControls,
        confirmCancelButtonRowDemoControls,
    )
}

@Preview
@Composable
private fun ColorPickerDialogContentDemoPreview() {
    PaletteTheme {
        ColorPickerDialogContentDemo()
    }
}
