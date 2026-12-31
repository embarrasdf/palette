package com.embarrasdf.palette.components.demo.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldState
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
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.BoxWithLabel
import com.embarrasdf.palette.components.layout.BoxWithLabelStyle
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun BoxWithLabelDemo(
    modifier: Modifier = Modifier,
    state: BoxWithLabelDemoState = rememberBoxWithLabelDemoState(),
    control: BoxWithLabelDemoControl = rememberBoxWithLabelDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        BoxWithLabelDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.BoxWithLabelDemo(
    modifier: Modifier = Modifier,
    state: BoxWithLabelDemoState = rememberBoxWithLabelDemoState(),
) {
    BoxWithLabel(
        label = state.label.text.toString(),
        style = BoxWithLabelStyle(
            labelPlacement = state.labelPlacementState.placement,
            labelPadding = state.labelPadding,
            labelStyle = state.labelStyleDemoState.textStyle,
            borderColor = state.borderColor,
            borderWidth = state.borderWidth,
        ),
        modifier = modifier
            .align(Alignment.Center),
    ) {
        Text(text = "Content", style = PaletteTheme.component.core.text.bodyMedium)
    }
}

@Composable
fun rememberBoxWithLabelDemoState(
    styleInitial: BoxWithLabelStyle = PaletteTheme.component.layout.boxWithLabel,
): BoxWithLabelDemoState = rememberThemedSaveable(saver = BoxWithLabelDemoStateSaver) {
    BoxWithLabelDemoState(
        labelPaddingInitial = styleInitial.labelPadding,
        borderWidthInitial = styleInitial.borderWidth,
        borderColorInitial = styleInitial.borderColor,
        labelPlacementState = EdgePlacementDemoState(styleInitial.labelPlacement),
        labelStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.labelStyle),
    )
}

@Stable
class BoxWithLabelDemoState(
    val label: TextFieldState = TextFieldState("Label"),
    labelPaddingInitial: PaddingValues = PaddingValues(),
    borderWidthInitial: Dp = 1.dp,
    borderColorInitial: Color = Color.Unspecified,
    val labelPlacementState: EdgePlacementDemoState = EdgePlacementDemoState(edgeInitial = Edge.Top),
    val labelStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
) {
    var labelPadding by mutableStateOf(labelPaddingInitial)
        internal set
    var borderWidth by mutableStateOf(borderWidthInitial)
        internal set
    var borderColor by mutableStateOf(borderColorInitial)
        internal set
}

private const val LabelKey = "label"
private const val LabelPaddingKey = "labelPadding"
private const val BorderWidthKey = "borderWidth"
private const val BorderColorKey = "borderColor"
private const val LabelPlacementStateKey = "labelPlacementState"
private const val LabelStyleDemoStateKey = "labelStyleDemoState"

val BoxWithLabelDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            LabelKey to save(value = value.label, saver = TextFieldState.Saver, scope = this),
            LabelPaddingKey to save(value = value.labelPadding, saver = PaddingValuesSaver, scope = this),
            BorderWidthKey to value.borderWidth.value,
            BorderColorKey to save(value = value.borderColor, saver = ColorSaver, scope = this),
            LabelPlacementStateKey to save(
                value = value.labelPlacementState,
                saver = EdgePlacementDemoStateSaver,
                scope = this,
            ),
            LabelStyleDemoStateKey to save(
                value = value.labelStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        BoxWithLabelDemoState(
            label = map.requireRestore(key = LabelKey, saver = TextFieldState.Saver),
            labelPaddingInitial = map.requireRestore(key = LabelPaddingKey, saver = PaddingValuesSaver),
            borderWidthInitial = (map[BorderWidthKey] as Float).dp,
            borderColorInitial = map.requireRestore(key = BorderColorKey, saver = ColorSaver),
            labelPlacementState = map.requireRestore(key = LabelPlacementStateKey, saver = EdgePlacementDemoStateSaver),
            labelStyleDemoState = map.requireRestore(key = LabelStyleDemoStateKey, saver = TextStyleDemoStateSaver),
        )
    },
)

@Composable
fun rememberBoxWithLabelDemoControl(
    state: BoxWithLabelDemoState = rememberBoxWithLabelDemoState(),
): BoxWithLabelDemoControl = remember(state) { BoxWithLabelDemoControl(state) }

@Stable
class BoxWithLabelDemoControl(
    val state: BoxWithLabelDemoState,
) {
    val labelControl = Control.TextField(
        name = "Label",
        textFieldState = state.label,
    )

    val labelPaddingControl = paddingValuesControls(
        name = "Label padding",
        value = { state.labelPadding },
        onValueChange = { state.labelPadding = it },
    )

    val borderWidthControl = Control.Slider(
        name = "Border width",
        value = { state.borderWidth.value },
        onValueChange = { state.borderWidth = it.dp },
        valueRange = { 0f..16f },
    )

    val borderColorControl = Control.Color(
        name = "Border color",
        color = { state.borderColor },
        onColorChange = { state.borderColor = it },
    )

    val labelPlacementDemoControl = EdgePlacementDemoControl(state.labelPlacementState)

    val labelPlacementControls = Control.ControlColumn(
        name = "Label placement",
        indent = true,
        expandedInitial = true,
        controls = { labelPlacementDemoControl.controls },
    )

    val labelStyleDemoControl = TextStyleDemoControl(state = state.labelStyleDemoState)

    val labelStyleDemoControls = Control.ControlColumn(
        name = "Label style",
        indent = true,
        controls = { labelStyleDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                labelPaddingControl,
                borderWidthControl,
                borderColorControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        labelControl,
        styleControls,
        labelPlacementControls,
        labelStyleDemoControls,
    )
}

@Preview
@Composable
private fun BoxWithLabelDemoPreview() {
    PaletteTheme {
        BoxWithLabelDemo()
    }
}
