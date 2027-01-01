package com.embarrasdf.palette.components.demo.demo.control

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.control.ControlsStyle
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
fun ControlsDemo(
    modifier: Modifier = Modifier,
    state: ControlsDemoState = rememberControlsDemoState(),
    control: ControlsDemoControl = rememberControlsDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ControlsDemo(
            state = state,
            control = control,
        )
    }
}

@Composable
fun DemoScope.ControlsDemo(
    modifier: Modifier = Modifier,
    state: ControlsDemoState = rememberControlsDemoState(),
    control: ControlsDemoControl = rememberControlsDemoControl(state),
) {
    Controls(
        controls = control.sampleControls,
        style = PaletteTheme.component.demo.style.controlsStyle.copy(
            spacing = state.spacing,
            verticalContentPadding = state.verticalContentPadding,
            horizontalContentPadding = state.horizontalContentPadding,
            rowSpacing = state.rowSpacing,
            indent = state.indent,
        ),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

enum class ControlsDemoOption {
    First,
    Second,
    Third,
}

@Composable
fun rememberControlsDemoState(
    styleInitial: ControlsStyle = PaletteTheme.component.demo.style.controlsStyle,
    colorInitial: Color = PaletteTheme.semantic.color.primary,
): ControlsDemoState = rememberThemedSaveable(saver = ControlsDemoStateSaver) {
    ControlsDemoState(
        colorInitial = colorInitial,
        spacingInitial = styleInitial.spacing,
        verticalContentPaddingInitial = styleInitial.verticalContentPadding,
        horizontalContentPaddingInitial = styleInitial.horizontalContentPadding,
        rowSpacingInitial = styleInitial.rowSpacing,
        indentInitial = styleInitial.indent,
    )
}

@Stable
class ControlsDemoState(
    isOnInitial: Boolean = false,
    amountInitial: Float = 0.5f,
    optionInitial: ControlsDemoOption = ControlsDemoOption.First,
    colorInitial: Color = Color.Unspecified,
    charInitial: Char = 'A',
    clickCountInitial: Int = 0,
    itemsInitial: List<Float> = persistentListOf(0f, 1f),
    val text: TextFieldState = TextFieldState("Hello world"),
    enabledInitial: Boolean = true,
    spacingInitial: Dp = 16.dp,
    verticalContentPaddingInitial: Dp = 8.dp,
    horizontalContentPaddingInitial: Dp = 8.dp,
    rowSpacingInitial: Dp = 8.dp,
    indentInitial: Dp = 16.dp,
) {
    var isOn by mutableStateOf(isOnInitial)
        internal set
    var amount by mutableFloatStateOf(amountInitial)
        internal set
    var option by mutableStateOf(optionInitial)
        internal set
    var color by mutableStateOf(colorInitial)
        internal set
    var char by mutableStateOf(charInitial)
        internal set
    var clickCount by mutableIntStateOf(clickCountInitial)
        internal set
    var items by mutableStateOf(itemsInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set
    var verticalContentPadding by mutableStateOf(verticalContentPaddingInitial)
        internal set
    var horizontalContentPadding by mutableStateOf(horizontalContentPaddingInitial)
        internal set
    var rowSpacing by mutableStateOf(rowSpacingInitial)
        internal set
    var indent by mutableStateOf(indentInitial)
        internal set
}

private const val IsOnKey = "isOn"
private const val AmountKey = "amount"
private const val OptionKey = "option"
private const val ColorKey = "color"
private const val CharKey = "char"
private const val ClickCountKey = "clickCount"
private const val ItemsKey = "items"
private const val TextKey = "text"
private const val EnabledKey = "enabled"
private const val SpacingKey = "spacing"
private const val VerticalContentPaddingKey = "verticalContentPadding"
private const val HorizontalContentPaddingKey = "horizontalContentPadding"
private const val RowSpacingKey = "rowSpacing"
private const val IndentKey = "indent"

val ControlsDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            IsOnKey to value.isOn,
            AmountKey to value.amount,
            OptionKey to value.option,
            ColorKey to save(value = value.color, saver = ColorSaver, scope = this),
            CharKey to value.char.code,
            ClickCountKey to value.clickCount,
            ItemsKey to value.items.toFloatArray(),
            TextKey to save(value = value.text, saver = TextFieldState.Saver, scope = this),
            EnabledKey to value.enabled,
            SpacingKey to value.spacing.value,
            VerticalContentPaddingKey to value.verticalContentPadding.value,
            HorizontalContentPaddingKey to value.horizontalContentPadding.value,
            RowSpacingKey to value.rowSpacing.value,
            IndentKey to value.indent.value,
        )
    },
    restore = { map ->
        ControlsDemoState(
            isOnInitial = map[IsOnKey] as Boolean,
            amountInitial = map[AmountKey] as Float,
            optionInitial = map[OptionKey] as ControlsDemoOption,
            colorInitial = map.requireRestore(key = ColorKey, saver = ColorSaver),
            charInitial = (map[CharKey] as Int).toChar(),
            clickCountInitial = map[ClickCountKey] as Int,
            itemsInitial = (map[ItemsKey] as FloatArray).toList(),
            text = map.requireRestore(key = TextKey, saver = TextFieldState.Saver),
            enabledInitial = map[EnabledKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
            verticalContentPaddingInitial = (map[VerticalContentPaddingKey] as Float).dp,
            horizontalContentPaddingInitial = (map[HorizontalContentPaddingKey] as Float).dp,
            rowSpacingInitial = (map[RowSpacingKey] as Float).dp,
            indentInitial = (map[IndentKey] as Float).dp,
        )
    },
)

@Composable
fun rememberControlsDemoControl(state: ControlsDemoState = rememberControlsDemoState()): ControlsDemoControl =
    remember(state) { ControlsDemoControl(state) }

@Stable
class ControlsDemoControl(
    val state: ControlsDemoState,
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

    val verticalContentPaddingControl = Control.Slider(
        name = "Vertical content padding",
        value = { state.verticalContentPadding.value },
        onValueChange = { state.verticalContentPadding = it.dp },
        valueRange = { 0f..48f },
    )

    val horizontalContentPaddingControl = Control.Slider(
        name = "Horizontal content padding",
        value = { state.horizontalContentPadding.value },
        onValueChange = { state.horizontalContentPadding = it.dp },
        valueRange = { 0f..48f },
    )

    val rowSpacingControl = Control.Slider(
        name = "Row spacing",
        value = { state.rowSpacing.value },
        onValueChange = { state.rowSpacing = it.dp },
        valueRange = { 0f..48f },
    )

    val indentControl = Control.Slider(
        name = "Indent",
        value = { state.indent.value },
        onValueChange = { state.indent = it.dp },
        valueRange = { 0f..48f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
                verticalContentPaddingControl,
                horizontalContentPaddingControl,
                rowSpacingControl,
                indentControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        enabledControl,
        styleControls,
    )

    /** One of each kind of control, shown as the demo's content. */
    val sampleControls: PersistentList<Control> = persistentListOf(
        Control.Toggle(
            name = "Toggle",
            value = { state.isOn },
            onValueChange = { state.isOn = it },
        ),
        Control.Slider(
            name = "Slider",
            value = { state.amount },
            onValueChange = { state.amount = it },
        ),
        enumControl(
            name = "Dropdown",
            values = { ControlsDemoOption.entries },
            selectedValue = { state.option },
            onValueChange = { state.option = it },
        ),
        Control.Color(
            name = "Color",
            color = { state.color },
            onColorChange = { state.color = it },
        ),
        Control.TextField(
            name = "Text field",
            textFieldState = state.text,
            enabled = { state.enabled },
        ),
        Control.CharField(
            name = "Char field",
            value = { state.char },
            enabled = { state.enabled },
            onValueChange = { state.char = it },
        ),
        Control.ControlRow(
            controls = {
                persistentListOf(
                    Control.Button(
                        name = "Clicked ${state.clickCount} times",
                        onClick = { state.clickCount++ },
                        enabled = { state.enabled },
                    ),
                    Control.Button(
                        name = "Reset",
                        onClick = { state.clickCount = 0 },
                        enabled = { state.enabled },
                    ),
                )
            },
        ),
        Control.ControlColumn(
            name = "Column",
            controls = {
                persistentListOf(
                    Control.Toggle(
                        name = "Nested toggle",
                        value = { state.isOn },
                        onValueChange = { state.isOn = it },
                    ),
                )
            },
        ),
        Control.DynamicList(
            name = "Dynamic list",
            items = { state.items },
            onItemsChange = { state.items = it },
            newItemDefault = { 0.5f },
            createControl = { item, onChange ->
                Control.Slider(
                    name = "Item",
                    value = { item },
                    onValueChange = onChange,
                )
            },
        ),
    )
}

@Preview
@Composable
private fun ControlsDemoPreview() {
    PaletteTheme {
        ControlsDemo()
    }
}
