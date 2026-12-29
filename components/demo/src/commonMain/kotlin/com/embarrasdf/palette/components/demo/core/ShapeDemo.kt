package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Shape
import com.embarrasdf.palette.components.core.ShapeType
import com.embarrasdf.palette.components.core.toComposeShape
import com.embarrasdf.palette.components.core.toShape
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

fun defaultShapeDemoSize(type: ShapeType): DpSize = when (type) {
    ShapeType.Rectangle -> DpSize(width = 176.dp, height = 112.dp)
    ShapeType.Circle -> DpSize(width = 128.dp, height = 128.dp)
    ShapeType.Triangle -> DpSize(width = 128.dp, height = 128.dp)
    ShapeType.Diamond -> DpSize(width = 128.dp, height = 128.dp)
}

@Composable
fun ShapeDemo(
    shape: Shape,
    modifier: Modifier = Modifier,
    color: Color = PaletteTheme.semantic.color.onSurface,
    state: ShapeDemoState = rememberShapeDemoState(shape),
    control: ShapeDemoControl = rememberShapeDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier,
    ) {
        ShapeDemo(
            shape = shape,
            color = color,
            state = state,
        )
    }
}

@Composable
fun DemoScope.ShapeDemo(
    shape: Shape,
    modifier: Modifier = Modifier,
    color: Color = PaletteTheme.semantic.color.onSurface,
    state: ShapeDemoState = rememberShapeDemoState(shape),
) {
    Box(
        modifier = modifier
            .align(Alignment.Center)
            .size(width = state.width, height = state.height)
            .background(
                color = color,
                shape = shape.toComposeShape(),
            ),
    )
}

@Composable
fun rememberShapeDemoState(shape: Shape): ShapeDemoState {
    val defaultSize = defaultShapeDemoSize(shape.type)
    return rememberSaveable(
        shape.type,
        saver = ShapeDemoStateSaver,
    ) {
        ShapeDemoState(
            widthInitial = defaultSize.width,
            heightInitial = defaultSize.height,
        )
    }
}

@Stable
class ShapeDemoState(
    widthInitial: Dp,
    heightInitial: Dp,
) {
    var width by mutableStateOf(widthInitial)
        internal set

    var height by mutableStateOf(heightInitial)
        internal set
}

private const val WidthKey = "width"
private const val HeightKey = "height"

val ShapeDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            WidthKey to value.width.value,
            HeightKey to value.height.value,
        )
    },
    restore = { map ->
        ShapeDemoState(
            widthInitial = (map[WidthKey] as Float).dp,
            heightInitial = (map[HeightKey] as Float).dp,
        )
    },
)

/** The editable values of a [Shape]: its type and, for a rectangle, its corner radius. */
@Stable
class ShapeTypeDemoState(
    shapeInitial: Shape = Shape.Rectangle(),
    cornerRadiusInitial: Dp = shapeInitial.cornerRadius,
) {
    var type by mutableStateOf(shapeInitial.type)
        internal set
    var cornerRadius by mutableStateOf(cornerRadiusInitial)
        internal set

    val shape: Shape get() = type.toShape(cornerRadius = cornerRadius)
}

private const val TypeKey = "type"
private const val CornerRadiusKey = "cornerRadius"

val ShapeTypeDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TypeKey to value.type,
            CornerRadiusKey to value.cornerRadius.value,
        )
    },
    restore = { map ->
        val cornerRadius = (map[CornerRadiusKey] as Float).dp
        ShapeTypeDemoState(
            shapeInitial = (map[TypeKey] as ShapeType).toShape(cornerRadius = cornerRadius),
            cornerRadiusInitial = cornerRadius,
        )
    },
)

@Composable
fun rememberShapeDemoControl(state: ShapeDemoState): ShapeDemoControl {
    return remember(state) { ShapeDemoControl(state) }
}

@Stable
class ShapeDemoControl(
    val state: ShapeDemoState,
) {
    val widthControl = Control.Slider(
        name = "Width",
        value = { state.width.value },
        onValueChange = { state.width = it.dp },
        valueRange = { 16f..256f },
        stepIncrement = 8f,
    )

    val heightControl = Control.Slider(
        name = "Height",
        value = { state.height.value },
        onValueChange = { state.height = it.dp },
        valueRange = { 16f..256f },
        stepIncrement = 8f,
    )

    val controls = persistentListOf<Control>(
        Control.ControlColumn(
            name = "Size",
            controls = { persistentListOf(widthControl, heightControl) },
        ),
    )
}

@Stable
class ShapeTypeDemoControl(
    val state: ShapeTypeDemoState,
) {
    val typeControl = enumControl(
        name = "Type",
        values = { ShapeType.entries },
        selectedValue = { state.type },
        onValueChange = { state.type = it },
    )

    val cornerRadiusControl = Control.Slider(
        name = "Corner radius",
        value = { state.cornerRadius.value },
        onValueChange = { state.cornerRadius = it.dp },
        valueRange = { 0f..64f },
    )

    val controls = persistentListOf<Control>(
        Control.ControlColumn(
            indent = false,
            controls = {
                // Only a rectangle has a corner radius.
                when (state.type) {
                    ShapeType.Rectangle -> persistentListOf(typeControl, cornerRadiusControl)
                    ShapeType.Circle, ShapeType.Triangle, ShapeType.Diamond -> persistentListOf(typeControl)
                }
            },
        ),
    )
}

@Preview
@Composable
private fun ShapeDemoPreview() {
    PaletteTheme {
        ShapeDemo(shape = Shape.Circle)
    }
}
