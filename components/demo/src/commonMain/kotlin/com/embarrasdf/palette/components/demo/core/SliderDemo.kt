package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.RangeSlider
import com.embarrasdf.palette.components.core.RangeSliderStyle
import com.embarrasdf.palette.components.core.Slider
import com.embarrasdf.palette.components.core.SliderColors
import com.embarrasdf.palette.components.core.SliderSizes
import com.embarrasdf.palette.components.core.SliderStyle
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.DemoControlsBuilder
import com.embarrasdf.palette.components.demo.state.DemoSavers
import com.embarrasdf.palette.components.demo.state.DemoState
import com.embarrasdf.palette.components.demo.state.demoStateSaver
import com.embarrasdf.palette.components.demo.state.rememberDemoState
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.demo

val SliderDemo = demo(
    name = "Slider",
    rememberState = { rememberSliderDemoState() },
    controls = { state ->
        dropdown(property = state::sliderType, name = "Type")
        toggle(state::enabled)
        group(name = "Style", expanded = true) {
            when (state.sliderType) {
                SliderType.Continuous -> sliderStyleDemoControls(state.sliderStyleDemoState)
                SliderType.Range -> sliderStyleDemoControls(state.rangeSliderStyleDemoState)
            }
        }
        group("Steps") {
            dropdown(state::stepMode)
            when (state.stepMode) {
                StepMode.Uniform -> slider(property = state::steps, range = 0..9, stepIncrement = 1)
                StepMode.Custom -> list(
                    property = state::snapValues,
                    newItem = { 0.5f },
                    name = "Steps",
                    addButtonText = "Add Point",
                ) { item, onChange ->
                    Control.Slider(name = "Value", value = { item }, onValueChange = onChange)
                }
            }
        }
    },
) { state, modifier ->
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

enum class SliderType {
    Continuous,
    Range,
}

enum class StepMode {
    Uniform,
    Custom,
}

@Composable
fun rememberSliderDemoState(
    sliderStyleInitial: SliderStyle = PaletteTheme.component.core.slider,
    rangeSliderStyleInitial: RangeSliderStyle = PaletteTheme.component.core.rangeSlider,
): SliderDemoState = rememberDemoState {
    SliderDemoState(
        sliderStyleInitial = sliderStyleInitial,
        rangeSliderStyleInitial = rangeSliderStyleInitial,
    )
}

@Stable
class SliderDemoState(
    sliderStyleInitial: SliderStyle = SliderStyle(),
    rangeSliderStyleInitial: RangeSliderStyle = RangeSliderStyle(),
) : DemoState() {
    var sliderType by saveable(SliderType.Continuous)
        internal set
    var value by saveable(0.5f)
        internal set
    var rangeStart by saveable(0.25f)
        internal set
    var rangeEnd by saveable(0.75f)
        internal set
    var steps by saveable(0)
        internal set
    var enabled by saveable(true)
        internal set
    var stepMode by saveable(StepMode.Uniform)
        internal set
    var snapValues by saveable(initial = listOf(0f, 0.25f, 0.5f, 0.75f, 1f), saver = DemoSavers.FloatList)
        internal set
    val sliderStyleDemoState by child(SliderStyleDemoState(sliderStyleInitial))
    val rangeSliderStyleDemoState by child(SliderStyleDemoState(rangeSliderStyleInitial))
}

/** The editable values of a [SliderStyle] or [RangeSliderStyle], which have the same properties. */
@Stable
class SliderStyleDemoState(
    colorsInitial: SliderColors = SliderColors(),
    sizesInitial: SliderSizes = SliderSizes(),
    disabledContentAlphaInitial: Float = 1f,
) : DemoState() {
    var trackColor by saveable(colorsInitial.trackColor)
        internal set
    var thumbColor by saveable(colorsInitial.thumbColor)
        internal set
    var thumbPointColor by saveable(colorsInitial.thumbPointColor)
        internal set
    var thumbBackgroundColor by saveable(colorsInitial.thumbBackgroundColor)
        internal set
    var trackHeight by saveable(sizesInitial.trackHeight)
        internal set
    var tickRadius by saveable(sizesInitial.tickRadius)
        internal set
    var thumbSize by saveable(sizesInitial.thumbSize)
        internal set
    var thumbBorderWidth by saveable(sizesInitial.thumbBorderWidth)
        internal set
    var thumbPointSize by saveable(sizesInitial.thumbPointSize)
        internal set
    var disabledContentAlpha by saveable(disabledContentAlphaInitial)
        internal set

    private val colors: SliderColors
        get() = SliderColors(
            trackColor = trackColor,
            thumbColor = thumbColor,
            thumbPointColor = thumbPointColor,
            thumbBackgroundColor = thumbBackgroundColor,
        )

    private val sizes: SliderSizes
        get() = SliderSizes(
            trackHeight = trackHeight,
            tickRadius = tickRadius,
            thumbSize = thumbSize,
            thumbBorderWidth = thumbBorderWidth,
            thumbPointSize = thumbPointSize,
        )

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

val SliderStyleDemoStateSaver = demoStateSaver { SliderStyleDemoState() }

/** Leave out [includeDisabledControls] when the slider can't be disabled. */
fun DemoControlsBuilder.sliderStyleDemoControls(
    state: SliderStyleDemoState,
    includeDisabledControls: Boolean = true,
) {
    group("Colors") {
        color(state::trackColor)
        color(state::thumbColor)
        color(state::thumbPointColor)
        color(state::thumbBackgroundColor)
    }
    group("Sizes") {
        slider(property = state::trackHeight, range = 0.dp..16.dp)
        slider(property = state::tickRadius, range = 0.dp..16.dp)
        slider(property = state::thumbSize, range = 4.dp..64.dp)
        slider(property = state::thumbBorderWidth, range = 0.dp..16.dp)
        slider(property = state::thumbPointSize, range = 0.dp..32.dp)
    }
    if (includeDisabledControls) slider(state::disabledContentAlpha)
}

@Preview
@Composable
private fun SliderDemoPreview() {
    PaletteTheme {
        SliderDemo()
    }
}
