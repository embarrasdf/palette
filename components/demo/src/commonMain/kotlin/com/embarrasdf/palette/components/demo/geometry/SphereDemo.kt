package com.embarrasdf.palette.components.demo.geometry

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.geometry.GridSphereStyle
import com.embarrasdf.palette.components.geometry.Sphere
import com.embarrasdf.palette.components.geometry.SphereStyle
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.ViewingAngle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.math.roundToInt

@Composable
fun SphereDemo(
    modifier: Modifier = Modifier,
    state: SphereDemoState = rememberSphereDemoState(),
    control: SphereDemoControl = rememberSphereDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier.fillMaxSize(),
    ) {
        SphereDemo(
            state = state,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize(),
        )
    }
}

@Composable
fun DemoScope.SphereDemo(
    modifier: Modifier = Modifier,
    state: SphereDemoState = rememberSphereDemoState(),
) {
    Sphere(
        style = state.style,
        precisionDegree = state.precisionDegree,
        viewingAngle = state.viewingAngle,
        modifier = modifier
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val (dx, dy) = dragAmount
                    state.viewingAngle = state.viewingAngle.copy(
                        rotationY = (state.viewingAngle.rotationY + dx / 10f) % 360f,
                        rotationX = (state.viewingAngle.rotationX - dy / 10f) % 360f,
                    )
                }
            },
    )
}

@Composable
fun rememberSphereDemoState(
    strokeColor: Color = PaletteTheme.semantic.color.primary,
    outlineStrokeColor: Color = strokeColor,
) = rememberThemedSaveable(saver = SphereDemoStateSaver) {
    SphereDemoState(
        strokeColorInitial = strokeColor,
        outlineStrokeColorInitial = outlineStrokeColor,
    )
}

@Stable
class SphereDemoState(
    strokeColorInitial: Color,
    outlineStrokeColorInitial: Color = strokeColorInitial,
    faceColorInitial: Color = strokeColorInitial.copy(alpha = 0.3f),
    fillInitial: Boolean = false,
    outlineInitial: Boolean = true,
    viewingAngleInitial: ViewingAngle = ViewingAngle(),
    numLatitudeLinesInitial: Int = 12,
    numLongitudeLinesInitial: Int = 12,
    strokeWidthInitial: Dp = 2.dp,
    outlineStrokeWidthInitial: Dp = 2.dp,
    precisionDegreeInitial: Int = 1,
) {
    var strokeColor by mutableStateOf(strokeColorInitial)
        internal set
    var outlineStrokeColor by mutableStateOf(outlineStrokeColorInitial)
        internal set
    var faceColor by mutableStateOf(faceColorInitial)
        internal set
    var fill by mutableStateOf(fillInitial)
        internal set
    var outline by mutableStateOf(outlineInitial)
        internal set
    var viewingAngle by mutableStateOf(viewingAngleInitial)
        internal set
    var numLatitudeLines by mutableStateOf(numLatitudeLinesInitial)
        internal set
    var numLongitudeLines by mutableStateOf(numLongitudeLinesInitial)
        internal set
    var strokeWidth by mutableStateOf(strokeWidthInitial)
        internal set
    var outlineStrokeWidth by mutableStateOf(outlineStrokeWidthInitial)
        internal set
    var precisionDegree by mutableStateOf(precisionDegreeInitial)
        internal set

    val style
        get() = SphereStyle.Grid(
            numLatitudeLines = numLatitudeLines,
            numLongitudeLines = numLongitudeLines,
            gridSphereStyle = GridSphereStyle(
                strokeWidth = strokeWidth,
                strokeColor = strokeColor,
                outlineStrokeColor = if (outline) outlineStrokeColor else null,
                outlineStrokeWidth = outlineStrokeWidth,
                faceColor = if (fill) faceColor else null,
            ),
        )
}

private const val StrokeColorKey = "strokeColor"
private const val OutlineStrokeColorKey = "outlineStrokeColor"
private const val FaceColorKey = "faceColor"
private const val FillKey = "fill"
private const val OutlineKey = "outline"
private const val RotationXKey = "rotationX"
private const val RotationYKey = "rotationY"
private const val RotationZKey = "rotationZ"
private const val NumLatitudeLinesKey = "numLatitudeLines"
private const val NumLongitudeLinesKey = "numLongitudeLines"
private const val StrokeWidthKey = "strokeWidth"
private const val OutlineStrokeWidthKey = "outlineStrokeWidth"
private const val PrecisionDegreeKey = "precisionDegree"

val SphereDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            StrokeColorKey to save(value = value.strokeColor, saver = ColorSaver, scope = this),
            OutlineStrokeColorKey to save(value = value.outlineStrokeColor, saver = ColorSaver, scope = this),
            FaceColorKey to save(value = value.faceColor, saver = ColorSaver, scope = this),
            FillKey to value.fill,
            OutlineKey to value.outline,
            RotationXKey to value.viewingAngle.rotationX,
            RotationYKey to value.viewingAngle.rotationY,
            RotationZKey to value.viewingAngle.rotationZ,
            NumLatitudeLinesKey to value.numLatitudeLines,
            NumLongitudeLinesKey to value.numLongitudeLines,
            StrokeWidthKey to value.strokeWidth.value,
            OutlineStrokeWidthKey to value.outlineStrokeWidth.value,
            PrecisionDegreeKey to value.precisionDegree,
        )
    },
    restore = { map ->
        SphereDemoState(
            strokeColorInitial = map.requireRestore(key = StrokeColorKey, saver = ColorSaver),
            outlineStrokeColorInitial = map.requireRestore(key = OutlineStrokeColorKey, saver = ColorSaver),
            faceColorInitial = map.requireRestore(key = FaceColorKey, saver = ColorSaver),
            fillInitial = map[FillKey] as Boolean,
            outlineInitial = map[OutlineKey] as Boolean,
            viewingAngleInitial = ViewingAngle(
                rotationX = map[RotationXKey] as Float,
                rotationY = map[RotationYKey] as Float,
                rotationZ = map[RotationZKey] as Float,
            ),
            numLatitudeLinesInitial = map[NumLatitudeLinesKey] as Int,
            numLongitudeLinesInitial = map[NumLongitudeLinesKey] as Int,
            strokeWidthInitial = (map[StrokeWidthKey] as Float).dp,
            outlineStrokeWidthInitial = (map[OutlineStrokeWidthKey] as Float).dp,
            precisionDegreeInitial = map[PrecisionDegreeKey] as Int,
        )
    },
)

@Composable
fun rememberSphereDemoControl(state: SphereDemoState = rememberSphereDemoState()) =
    remember(state) { SphereDemoControl(state) }

@Stable
class SphereDemoControl(
    val state: SphereDemoState,
) {
    val fillControl = Control.Toggle(
        name = "Fill",
        value = { state.fill },
        onValueChange = { state.fill = it },
    )

    val faceColorControl = Control.Color(
        name = "Face color",
        color = { state.faceColor },
        onColorChange = { state.faceColor = it },
    )

    val xRotationControl = Control.Slider(
        name = "X axis rotation",
        value = { state.viewingAngle.rotationX },
        valueRange = { -180f..180f },
        onValueChange = { state.viewingAngle = state.viewingAngle.copy(rotationX = it) },
    )
    val yRotationControl = Control.Slider(
        name = "Y axis rotation",
        value = { state.viewingAngle.rotationY },
        valueRange = { -180f..180f },
        onValueChange = { state.viewingAngle = state.viewingAngle.copy(rotationY = it) },
    )
    val zRotationControl = Control.Slider(
        name = "Z axis rotation",
        value = { state.viewingAngle.rotationZ },
        valueRange = { -180f..180f },
        onValueChange = { state.viewingAngle = state.viewingAngle.copy(rotationZ = it) },
    )

    val numLatitudeLinesControl = Control.Slider(
        name = "Latitude lines",
        value = { state.numLatitudeLines.toFloat() },
        valueRange = { 1f..100f },
        onValueChange = { state.numLatitudeLines = it.roundToInt() },
    )

    val numLongitudeLinesControl = Control.Slider(
        name = "Longitude lines",
        value = { state.numLongitudeLines.toFloat() },
        valueRange = { 1f..100f },
        onValueChange = { state.numLongitudeLines = it.roundToInt() },
    )

    val strokeColorControl = Control.Color(
        name = "Stroke color",
        color = { state.strokeColor },
        onColorChange = { state.strokeColor = it },
    )

    val strokeWidthControl = Control.Slider(
        name = "Stroke width",
        value = { state.strokeWidth.value },
        valueRange = { 1f..100f },
        onValueChange = { state.strokeWidth = it.dp },
    )

    val outlineControl = Control.Toggle(
        name = "Outline",
        value = { state.outline },
        onValueChange = { state.outline = it },
    )

    val outlineStrokeColorControl = Control.Color(
        name = "Outline stroke color",
        color = { state.outlineStrokeColor },
        onColorChange = { state.outlineStrokeColor = it },
    )

    val outlineStrokeWidthControl = Control.Slider(
        name = "Outline stroke width",
        value = { state.outlineStrokeWidth.value },
        valueRange = { 1f..100f },
        onValueChange = { state.outlineStrokeWidth = it.dp },
    )

    val precisionDegreeControl = Control.Slider(
        name = "Precision degrees",
        value = { state.precisionDegree.toFloat() },
        valueRange = { 1f..100f },
        onValueChange = { state.precisionDegree = it.roundToInt() },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            buildList<Control> {
                add(numLatitudeLinesControl)
                add(numLongitudeLinesControl)
                add(strokeColorControl)
                add(strokeWidthControl)
                add(outlineControl)
                if (state.outline) {
                    add(outlineStrokeColorControl)
                    add(outlineStrokeWidthControl)
                }
                add(fillControl)
                if (state.fill) {
                    add(faceColorControl)
                }
            }.toPersistentList()
        },
    )

    val controls = persistentListOf(
        styleControls,
        xRotationControl,
        yRotationControl,
        zRotationControl,
        precisionDegreeControl,
    )
}

@Preview
@Composable
private fun SphereDemoPreview() {
    PaletteTheme {
        SphereDemo()
    }
}
