package com.embarrasdf.palette.components.demo.color

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.embarrasdf.palette.components.color.ColorDisplay
import com.embarrasdf.palette.components.color.ColorDisplayStyle
import com.embarrasdf.palette.components.core.BorderStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.core.BorderStyleDemoControl
import com.embarrasdf.palette.components.demo.core.BorderStyleDemoState
import com.embarrasdf.palette.components.demo.core.BorderStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.ShapeTypeDemoControl
import com.embarrasdf.palette.components.demo.core.ShapeTypeDemoState
import com.embarrasdf.palette.components.demo.core.ShapeTypeDemoStateSaver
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
fun ColorDisplayDemo(
    modifier: Modifier = Modifier,
    state: ColorDisplayDemoState = rememberColorDisplayDemoState(),
    control: ColorDisplayDemoControl = rememberColorDisplayDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ColorDisplayDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ColorDisplayDemo(
    modifier: Modifier = Modifier,
    state: ColorDisplayDemoState = rememberColorDisplayDemoState(),
) {
    ColorDisplay(
        color = state.color,
        style = state.colorDisplayStyleDemoState.colorDisplayStyle,
        modifier = modifier
            .align(Alignment.Center)
            .size(state.size),
    )
}

@Composable
fun rememberColorDisplayDemoState(
    styleInitial: ColorDisplayStyle = PaletteTheme.component.color.colorDisplay,
    colorInitial: Color = PaletteTheme.semantic.color.primary,
): ColorDisplayDemoState = rememberThemedSaveable(saver = ColorDisplayDemoStateSaver) {
    ColorDisplayDemoState(
        colorInitial = colorInitial,
        colorDisplayStyleDemoState = ColorDisplayStyleDemoState(styleInitial),
    )
}

@Stable
class ColorDisplayDemoState(
    colorInitial: Color = Color.Unspecified,
    sizeInitial: Dp = 128.dp,
    val colorDisplayStyleDemoState: ColorDisplayStyleDemoState = ColorDisplayStyleDemoState(),
) {
    var color by mutableStateOf(colorInitial)
        internal set
    var size by mutableStateOf(sizeInitial)
        internal set
}

private const val ColorKey = "color"
private const val SizeKey = "size"
private const val ColorDisplayStyleDemoStateKey = "colorDisplayStyleDemoState"

val ColorDisplayDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ColorKey to save(value = value.color, saver = ColorSaver, scope = this),
            SizeKey to value.size.value,
            ColorDisplayStyleDemoStateKey to save(
                value = value.colorDisplayStyleDemoState,
                saver = ColorDisplayStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ColorDisplayDemoState(
            colorInitial = map.requireRestore(key = ColorKey, saver = ColorSaver),
            sizeInitial = (map[SizeKey] as Float).dp,
            colorDisplayStyleDemoState = map.requireRestore(
                key = ColorDisplayStyleDemoStateKey,
                saver = ColorDisplayStyleDemoStateSaver,
            ),
        )
    },
)

/** The editable values of a [ColorDisplayStyle]. The border follows the display's shape. */
@Stable
class ColorDisplayStyleDemoState(
    val shapeTypeDemoState: ShapeTypeDemoState = ShapeTypeDemoState(),
    val borderStyleDemoState: BorderStyleDemoState = BorderStyleDemoState(),
) {
    val colorDisplayStyle: ColorDisplayStyle
        get() {
            val shape = shapeTypeDemoState.shape
            return ColorDisplayStyle(
                shape = shape,
                borderStyle = borderStyleDemoState.borderStyle(shape = shape),
            )
        }

    constructor(
        styleInitial: ColorDisplayStyle,
    ) : this(
        shapeTypeDemoState = ShapeTypeDemoState(shapeInitial = styleInitial.shape),
        borderStyleDemoState = BorderStyleDemoState(
            borderStyleInitial = styleInitial.borderStyle ?: BorderStyle(width = 1.dp),
        ),
    )
}

private const val ShapeTypeDemoStateKey = "shapeTypeDemoState"
private const val BorderStyleDemoStateKey = "borderStyleDemoState"

val ColorDisplayStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ShapeTypeDemoStateKey to save(
                value = value.shapeTypeDemoState,
                saver = ShapeTypeDemoStateSaver,
                scope = this,
            ),
            BorderStyleDemoStateKey to save(
                value = value.borderStyleDemoState,
                saver = BorderStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ColorDisplayStyleDemoState(
            shapeTypeDemoState = map.requireRestore(key = ShapeTypeDemoStateKey, saver = ShapeTypeDemoStateSaver),
            borderStyleDemoState = map.requireRestore(key = BorderStyleDemoStateKey, saver = BorderStyleDemoStateSaver),
        )
    },
)

@Composable
fun rememberColorDisplayDemoControl(
    state: ColorDisplayDemoState = rememberColorDisplayDemoState(),
): ColorDisplayDemoControl = remember(state) { ColorDisplayDemoControl(state) }

@Stable
class ColorDisplayDemoControl(
    val state: ColorDisplayDemoState,
) {
    val colorControl = Control.Color(
        name = "Color",
        color = { state.color },
        onColorChange = { state.color = it },
    )

    val sizeControl = Control.Slider(
        name = "Size",
        value = { state.size.value },
        onValueChange = { state.size = it.dp },
        valueRange = { 16f..256f },
    )

    val colorDisplayStyleDemoControl = ColorDisplayStyleDemoControl(state = state.colorDisplayStyleDemoState)

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { colorDisplayStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        colorControl,
        sizeControl,
        styleControls,
    )
}

@Stable
class ColorDisplayStyleDemoControl(
    val state: ColorDisplayStyleDemoState,
) {
    val shapeTypeDemoControl = ShapeTypeDemoControl(state = state.shapeTypeDemoState)

    val shapeTypeDemoControls = Control.ControlColumn(
        name = "Shape",
        indent = true,
        controls = { shapeTypeDemoControl.controls },
    )

    val borderStyleDemoControl = BorderStyleDemoControl(state = state.borderStyleDemoState)

    val borderStyleDemoControls = Control.ControlColumn(
        name = "Border",
        indent = true,
        controls = { borderStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        shapeTypeDemoControls,
        borderStyleDemoControls,
    )
}

@Preview
@Composable
private fun ColorDisplayDemoPreview() {
    PaletteTheme {
        ColorDisplayDemo()
    }
}
