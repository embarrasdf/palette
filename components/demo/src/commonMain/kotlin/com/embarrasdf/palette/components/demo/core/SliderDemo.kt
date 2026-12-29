package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.RangeSlider
import com.embarrasdf.palette.components.core.RangeSliderStyle
import com.embarrasdf.palette.components.core.Slider
import com.embarrasdf.palette.components.core.SliderColors
import com.embarrasdf.palette.components.core.SliderSizes
import com.embarrasdf.palette.components.core.SliderStyle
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
import kotlinx.collections.immutable.toPersistentList
import kotlin.math.roundToInt

enum class SliderType {
    Continuous,
    Range,
}

enum class StepMode {
    Uniform,
    Custom,
}

@Composable
fun SliderDemo(
    modifier: Modifier = Modifier,
    state: SliderDemoState = rememberSliderDemoState(),
    control: SliderDemoControl = rememberSliderDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier.fillMaxSize(),
    ) {
        SliderDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.SliderDemo(
    modifier: Modifier = Modifier,
    state: SliderDemoState = rememberSliderDemoState(),
) {
    val sliderModifier = modifier
        .fillMaxWidth()
        .align(Alignment.Center)
        .padding(PaletteTheme.semantic.dimension.spacing.medium)

    when (state.sliderType) {
        SliderType.Continuous -> when (state.stepMode) {
            StepMode.Uniform -> Slider(
                style = state.sliderStyleDemoState.sliderStyle,
                value = state.value,
                onValueChange = { state.value = it },
                enabled = state.enabled,
                steps = state.steps,
                modifier = sliderModifier,
            )
            StepMode.Custom -> Slider(
                style = state.sliderStyleDemoState.sliderStyle,
                value = state.value,
                onValueChange = { state.value = it },
                enabled = state.enabled,
                snapValues = state.snapValues,
                modifier = sliderModifier,
            )
        }
        SliderType.Range -> when (state.stepMode) {
            StepMode.Uniform -> RangeSlider(
                style = state.rangeSliderStyleDemoState.rangeSliderStyle,
                value = state.rangeStart..state.rangeEnd,
                onValueChange = {
                    state.rangeStart = it.start
                    state.rangeEnd = it.endInclusive
                },
                enabled = state.enabled,
                steps = state.steps,
                modifier = sliderModifier,
            )
            StepMode.Custom -> RangeSlider(
                style = state.rangeSliderStyleDemoState.rangeSliderStyle,
                value = state.rangeStart..state.rangeEnd,
                onValueChange = {
                    state.rangeStart = it.start
                    state.rangeEnd = it.endInclusive
                },
                enabled = state.enabled,
                snapValues = state.snapValues,
                modifier = sliderModifier,
            )
        }
    }
}

@Composable
fun rememberSliderDemoState(
    sliderStyleInitial: SliderStyle = PaletteTheme.component.core.slider,
    rangeSliderStyleInitial: RangeSliderStyle = PaletteTheme.component.core.rangeSlider,
): SliderDemoState = rememberThemedSaveable(saver = SliderDemoStateSaver) {
    SliderDemoState(
        sliderStyleDemoState = SliderStyleDemoState(sliderStyleInitial),
        rangeSliderStyleDemoState = SliderStyleDemoState(rangeSliderStyleInitial),
    )
}

private val DefaultSnapValues = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)

@Stable
class SliderDemoState(
    sliderTypeInitial: SliderType = SliderType.Continuous,
    valueInitial: Float = 0.5f,
    rangeStartInitial: Float = 0.25f,
    rangeEndInitial: Float = 0.75f,
    stepsInitial: Int = 0,
    enabledInitial: Boolean = true,
    stepModeInitial: StepMode = StepMode.Uniform,
    snapValuesInitial: List<Float> = DefaultSnapValues,
    val sliderStyleDemoState: SliderStyleDemoState = SliderStyleDemoState(),
    val rangeSliderStyleDemoState: SliderStyleDemoState = SliderStyleDemoState(),
) {
    var sliderType by mutableStateOf(sliderTypeInitial)
        internal set
    var value by mutableFloatStateOf(valueInitial)
        internal set
    var rangeStart by mutableFloatStateOf(rangeStartInitial)
        internal set
    var rangeEnd by mutableFloatStateOf(rangeEndInitial)
        internal set
    var steps by mutableIntStateOf(stepsInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var stepMode by mutableStateOf(stepModeInitial)
        internal set
    var snapValues by mutableStateOf(snapValuesInitial)
        internal set
}

private const val SliderTypeKey = "sliderType"
private const val ValueKey = "value"
private const val RangeStartKey = "rangeStart"
private const val RangeEndKey = "rangeEnd"
private const val StepsKey = "steps"
private const val EnabledKey = "enabled"
private const val StepModeKey = "stepMode"
private const val SnapValuesKey = "snapValues"
private const val SliderStyleDemoStateKey = "sliderStyleDemoState"
private const val RangeSliderStyleDemoStateKey = "rangeSliderStyleDemoState"

val SliderDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            SliderTypeKey to value.sliderType.name,
            ValueKey to value.value,
            RangeStartKey to value.rangeStart,
            RangeEndKey to value.rangeEnd,
            StepsKey to value.steps,
            EnabledKey to value.enabled,
            StepModeKey to value.stepMode.name,
            SnapValuesKey to value.snapValues.joinToString(","),
            SliderStyleDemoStateKey to save(
                value = value.sliderStyleDemoState,
                saver = SliderStyleDemoStateSaver,
                scope = this,
            ),
            RangeSliderStyleDemoStateKey to save(
                value = value.rangeSliderStyleDemoState,
                saver = SliderStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        SliderDemoState(
            sliderTypeInitial = runCatching {
                SliderType.valueOf(map[SliderTypeKey] as String)
            }.getOrDefault(SliderType.Continuous),
            valueInitial = map[ValueKey] as Float,
            rangeStartInitial = map[RangeStartKey] as Float,
            rangeEndInitial = map[RangeEndKey] as Float,
            stepsInitial = map[StepsKey] as Int,
            enabledInitial = map[EnabledKey] as Boolean,
            stepModeInitial = runCatching {
                StepMode.valueOf(map[StepModeKey] as String)
            }.getOrDefault(StepMode.Uniform),
            snapValuesInitial = runCatching {
                (map[SnapValuesKey] as String)
                    .split(",")
                    .map { it.toFloat() }
            }.getOrDefault(DefaultSnapValues),
            sliderStyleDemoState = map.requireRestore(
                key = SliderStyleDemoStateKey,
                saver = SliderStyleDemoStateSaver,
            ),
            rangeSliderStyleDemoState = map.requireRestore(
                key = RangeSliderStyleDemoStateKey,
                saver = SliderStyleDemoStateSaver,
            ),
        )
    },
)

/** The editable values of a [SliderStyle] or [RangeSliderStyle], which have the same properties. */
@Stable
class SliderStyleDemoState(
    colorsInitial: SliderColors = SliderColors(),
    sizesInitial: SliderSizes = SliderSizes(),
    disabledContentAlphaInitial: Float = 1f,
) {
    var colors by mutableStateOf(colorsInitial)
        internal set
    var sizes by mutableStateOf(sizesInitial)
        internal set
    var disabledContentAlpha by mutableFloatStateOf(disabledContentAlphaInitial)
        internal set

    val sliderStyle: SliderStyle
        get() = SliderStyle(colors = colors, sizes = sizes, disabledContentAlpha = disabledContentAlpha)

    val rangeSliderStyle: RangeSliderStyle
        get() = RangeSliderStyle(colors = colors, sizes = sizes, disabledContentAlpha = disabledContentAlpha)

    constructor(
        styleInitial: SliderStyle,
    ) : this(
        colorsInitial = styleInitial.colors,
        sizesInitial = styleInitial.sizes,
        disabledContentAlphaInitial = styleInitial.disabledContentAlpha,
    )

    constructor(
        styleInitial: RangeSliderStyle,
    ) : this(
        colorsInitial = styleInitial.colors,
        sizesInitial = styleInitial.sizes,
        disabledContentAlphaInitial = styleInitial.disabledContentAlpha,
    )
}

private const val TrackColorKey = "trackColor"
private const val ThumbColorKey = "thumbColor"
private const val ThumbPointColorKey = "thumbPointColor"
private const val ThumbBackgroundColorKey = "thumbBackgroundColor"
private const val TrackHeightKey = "trackHeight"
private const val TickRadiusKey = "tickRadius"
private const val ThumbSizeKey = "thumbSize"
private const val ThumbBorderWidthKey = "thumbBorderWidth"
private const val ThumbPointSizeKey = "thumbPointSize"
private const val DisabledContentAlphaKey = "disabledContentAlpha"

val SliderStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TrackColorKey to save(value = value.colors.trackColor, saver = ColorSaver, scope = this),
            ThumbColorKey to save(value = value.colors.thumbColor, saver = ColorSaver, scope = this),
            ThumbPointColorKey to save(value = value.colors.thumbPointColor, saver = ColorSaver, scope = this),
            ThumbBackgroundColorKey to save(
                value = value.colors.thumbBackgroundColor,
                saver = ColorSaver,
                scope = this,
            ),
            TrackHeightKey to value.sizes.trackHeight.value,
            TickRadiusKey to value.sizes.tickRadius.value,
            ThumbSizeKey to value.sizes.thumbSize.value,
            ThumbBorderWidthKey to value.sizes.thumbBorderWidth.value,
            ThumbPointSizeKey to value.sizes.thumbPointSize.value,
            DisabledContentAlphaKey to value.disabledContentAlpha,
        )
    },
    restore = { map ->
        SliderStyleDemoState(
            colorsInitial = SliderColors(
                trackColor = map.requireRestore(key = TrackColorKey, saver = ColorSaver),
                thumbColor = map.requireRestore(key = ThumbColorKey, saver = ColorSaver),
                thumbPointColor = map.requireRestore(key = ThumbPointColorKey, saver = ColorSaver),
                thumbBackgroundColor = map.requireRestore(key = ThumbBackgroundColorKey, saver = ColorSaver),
            ),
            sizesInitial = SliderSizes(
                trackHeight = (map[TrackHeightKey] as Float).dp,
                tickRadius = (map[TickRadiusKey] as Float).dp,
                thumbSize = (map[ThumbSizeKey] as Float).dp,
                thumbBorderWidth = (map[ThumbBorderWidthKey] as Float).dp,
                thumbPointSize = (map[ThumbPointSizeKey] as Float).dp,
            ),
            disabledContentAlphaInitial = map[DisabledContentAlphaKey] as Float,
        )
    },
)

@Composable
fun rememberSliderDemoControl(state: SliderDemoState): SliderDemoControl = remember(state) { SliderDemoControl(state) }

@Stable
class SliderDemoControl(
    val state: SliderDemoState,
) {
    val typeControl = enumControl(
        name = "Type",
        values = { SliderType.entries },
        selectedValue = { state.sliderType },
        onValueChange = { state.sliderType = it },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val stepModeControl = enumControl(
        name = "Step Mode",
        values = { StepMode.entries },
        selectedValue = { state.stepMode },
        onValueChange = { state.stepMode = it },
    )

    val uniformStepsControl = Control.Slider(
        name = "Steps",
        value = { state.steps.toFloat() },
        onValueChange = { state.steps = it.roundToInt() },
        valueRange = { 0f..9f },
        stepIncrement = 1f,
    )

    val customStepsControl = Control.DynamicList(
        name = "Steps",
        items = { state.snapValues },
        onItemsChange = { state.snapValues = it },
        newItemDefault = { 0.5f },
        createControl = { item, onChange ->
            Control.Slider(
                name = "Value",
                value = { item },
                onValueChange = onChange,
            )
        },
        addButtonText = "Add Point",
    )

    val stepControl = Control.ControlColumn(
        name = "Steps",
        controls = {
            buildList {
                add(stepModeControl)
                when (state.stepMode) {
                    StepMode.Uniform -> add(uniformStepsControl)
                    StepMode.Custom -> add(customStepsControl)
                }
            }.toPersistentList()
        },
        indent = true,
    )

    val sliderStyleDemoControl = SliderStyleDemoControl(state = state.sliderStyleDemoState)

    val rangeSliderStyleDemoControl = SliderStyleDemoControl(state = state.rangeSliderStyleDemoState)

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            when (state.sliderType) {
                SliderType.Continuous -> sliderStyleDemoControl.controls
                SliderType.Range -> rangeSliderStyleDemoControl.controls
            }
        },
    )

    val controls
        get() = buildList {
            add(typeControl)
            add(enabledControl)
            add(styleControls)
            add(stepControl)
        }.toPersistentList()
}

/** Leave out [includeDisabledControls] when the slider can't be disabled. */
@Stable
class SliderStyleDemoControl(
    val state: SliderStyleDemoState,
    includeDisabledControls: Boolean = true,
) {
    val trackColorControl = Control.Color(
        name = "Track color",
        color = { state.colors.trackColor },
        onColorChange = { state.colors = state.colors.copy(trackColor = it) },
    )

    val thumbColorControl = Control.Color(
        name = "Thumb color",
        color = { state.colors.thumbColor },
        onColorChange = { state.colors = state.colors.copy(thumbColor = it) },
    )

    val thumbPointColorControl = Control.Color(
        name = "Thumb point color",
        color = { state.colors.thumbPointColor },
        onColorChange = { state.colors = state.colors.copy(thumbPointColor = it) },
    )

    val thumbBackgroundColorControl = Control.Color(
        name = "Thumb background color",
        color = { state.colors.thumbBackgroundColor },
        onColorChange = { state.colors = state.colors.copy(thumbBackgroundColor = it) },
    )

    val trackHeightControl = Control.Slider(
        name = "Track height",
        value = { state.sizes.trackHeight.value },
        onValueChange = { state.sizes = state.sizes.copy(trackHeight = it.dp) },
        valueRange = { 0f..16f },
    )

    val tickRadiusControl = Control.Slider(
        name = "Tick radius",
        value = { state.sizes.tickRadius.value },
        onValueChange = { state.sizes = state.sizes.copy(tickRadius = it.dp) },
        valueRange = { 0f..16f },
    )

    val thumbSizeControl = Control.Slider(
        name = "Thumb size",
        value = { state.sizes.thumbSize.value },
        onValueChange = { state.sizes = state.sizes.copy(thumbSize = it.dp) },
        valueRange = { 4f..64f },
    )

    val thumbBorderWidthControl = Control.Slider(
        name = "Thumb border width",
        value = { state.sizes.thumbBorderWidth.value },
        onValueChange = { state.sizes = state.sizes.copy(thumbBorderWidth = it.dp) },
        valueRange = { 0f..16f },
    )

    val thumbPointSizeControl = Control.Slider(
        name = "Thumb point size",
        value = { state.sizes.thumbPointSize.value },
        onValueChange = { state.sizes = state.sizes.copy(thumbPointSize = it.dp) },
        valueRange = { 0f..32f },
    )

    val disabledContentAlphaControl = Control.Slider(
        name = "Disabled content alpha",
        value = { state.disabledContentAlpha },
        onValueChange = { state.disabledContentAlpha = it },
    )

    val colorControls = Control.ControlColumn(
        name = "Colors",
        indent = true,
        controls = {
            persistentListOf(
                trackColorControl,
                thumbColorControl,
                thumbPointColorControl,
                thumbBackgroundColorControl,
            )
        },
    )

    val sizeControls = Control.ControlColumn(
        name = "Sizes",
        indent = true,
        controls = {
            persistentListOf(
                trackHeightControl,
                tickRadiusControl,
                thumbSizeControl,
                thumbBorderWidthControl,
                thumbPointSizeControl,
            )
        },
    )

    val controls: PersistentList<Control> = if (includeDisabledControls) {
        persistentListOf(colorControls, sizeControls, disabledContentAlphaControl)
    } else {
        persistentListOf(colorControls, sizeControls)
    }
}

@Preview
@Composable
private fun SliderDemoPreview() {
    PaletteTheme {
        SliderDemo()
    }
}
