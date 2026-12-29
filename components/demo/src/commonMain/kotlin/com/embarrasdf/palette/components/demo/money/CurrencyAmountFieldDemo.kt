package com.embarrasdf.palette.components.demo.money

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.TextFieldStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextFieldStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextFieldStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.money.CurrencyAmountField
import com.embarrasdf.palette.components.money.CurrencyAmountFieldStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.formats.money.MoneyFormat
import com.embarrasdf.palette.formats.money.format
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.components.layout.BoxWithLabel
import kotlinx.collections.immutable.persistentListOf

@Composable
fun CurrencyAmountFieldDemo(
    modifier: Modifier = Modifier,
    moneyFormat: MoneyFormat = PaletteTheme.semantic.format.moneyFormats.default,
    state: CurrencyAmountFieldDemoState = rememberCurrencyAmountFieldDemoState(),
    control: CurrencyAmountFieldDemoControl = rememberCurrencyAmountFieldDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        CurrencyAmountFieldDemo(
            moneyFormat = moneyFormat,
            state = state,
        )
    }
}

@Composable
fun DemoScope.CurrencyAmountFieldDemo(
    modifier: Modifier = Modifier,
    moneyFormat: MoneyFormat = PaletteTheme.semantic.format.moneyFormats.default,
    state: CurrencyAmountFieldDemoState = rememberCurrencyAmountFieldDemoState(),
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(
            space = PaletteTheme.semantic.dimension.spacing.medium,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .height(IntrinsicSize.Max)
            .width(IntrinsicSize.Max)
            .align(Alignment.Center),
    ) {
        BoxWithLabel(
            label = "Raw",
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Text(
                text = state.text,
                style = PaletteTheme.component.core.text.headline,
            )
        }
        BoxWithLabel(
            label = "Formatted",
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Text(
                text = moneyFormat.format(state.text),
                style = PaletteTheme.component.core.text.headline,
            )
        }
        CurrencyAmountField(
            style = CurrencyAmountFieldStyle(
                textFieldStyle = state.textFieldStyleDemoState.textFieldStyle,
                placeholderStyle = state.placeholderStyleDemoState.textStyle,
                padding = state.padding,
                spacing = state.spacing,
            ),
            moneyFormat = moneyFormat,
            textFieldState = state.textFieldState,
            enabled = state.enabled,
        )
    }
}

@Composable
fun rememberCurrencyAmountFieldDemoState(
    initialText: String = "",
    styleInitial: CurrencyAmountFieldStyle = PaletteTheme.component.money.currencyAmountField,
): CurrencyAmountFieldDemoState = rememberThemedSaveable(saver = CurrencyAmountFieldDemoStateSaver) {
    CurrencyAmountFieldDemoState(
        textFieldState = TextFieldState(initialText = initialText),
        paddingInitial = styleInitial.padding,
        spacingInitial = styleInitial.spacing,
        textFieldStyleDemoState = TextFieldStyleDemoState(styleInitial = styleInitial.textFieldStyle),
        placeholderStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.placeholderStyle),
    )
}

@Stable
class CurrencyAmountFieldDemoState(
    val textFieldState: TextFieldState = TextFieldState(),
    enabledInitial: Boolean = true,
    paddingInitial: PaddingValues = PaddingValues(),
    spacingInitial: Dp = 8.dp,
    val textFieldStyleDemoState: TextFieldStyleDemoState = TextFieldStyleDemoState(),
    val placeholderStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
) {
    val text: String
        get() = textFieldState.text.toString()

    var enabled by mutableStateOf(enabledInitial)
        internal set
    var padding by mutableStateOf(paddingInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set
}

private const val TextFieldStateKey = "textFieldState"
private const val EnabledKey = "enabled"
private const val PaddingKey = "padding"
private const val SpacingKey = "spacing"
private const val TextFieldStyleDemoStateKey = "textFieldStyleDemoState"
private const val PlaceholderStyleDemoStateKey = "placeholderStyleDemoState"

val CurrencyAmountFieldDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TextFieldStateKey to save(value = value.textFieldState, saver = TextFieldState.Saver, scope = this),
            EnabledKey to value.enabled,
            PaddingKey to save(value = value.padding, saver = PaddingValuesSaver, scope = this),
            SpacingKey to value.spacing.value,
            TextFieldStyleDemoStateKey to save(
                value = value.textFieldStyleDemoState,
                saver = TextFieldStyleDemoStateSaver,
                scope = this,
            ),
            PlaceholderStyleDemoStateKey to save(
                value = value.placeholderStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        CurrencyAmountFieldDemoState(
            textFieldState = map.requireRestore(key = TextFieldStateKey, saver = TextFieldState.Saver),
            enabledInitial = map[EnabledKey] as Boolean,
            paddingInitial = map.requireRestore(key = PaddingKey, saver = PaddingValuesSaver),
            spacingInitial = (map[SpacingKey] as Float).dp,
            textFieldStyleDemoState = map.requireRestore(
                key = TextFieldStyleDemoStateKey,
                saver = TextFieldStyleDemoStateSaver,
            ),
            placeholderStyleDemoState = map.requireRestore(
                key = PlaceholderStyleDemoStateKey,
                saver = TextStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberCurrencyAmountFieldDemoControl(
    state: CurrencyAmountFieldDemoState = rememberCurrencyAmountFieldDemoState(),
): CurrencyAmountFieldDemoControl = remember(state) { CurrencyAmountFieldDemoControl(state) }

@Stable
class CurrencyAmountFieldDemoControl(
    val state: CurrencyAmountFieldDemoState,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val paddingControl = paddingValuesControls(
        name = "Padding",
        value = { state.padding },
        onValueChange = { state.padding = it },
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
                paddingControl,
                spacingControl,
            )
        },
    )

    val textFieldStyleDemoControl = TextFieldStyleDemoControl(
        state = state.textFieldStyleDemoState,
        includeDecorationControls = false,
    )

    val textFieldStyleDemoControls = Control.ControlColumn(
        name = "Text field",
        indent = true,
        controls = { textFieldStyleDemoControl.controls },
    )

    val placeholderStyleDemoControl = TextStyleDemoControl(state = state.placeholderStyleDemoState)

    val placeholderStyleDemoControls = Control.ControlColumn(
        name = "Placeholder style",
        indent = true,
        controls = { placeholderStyleDemoControl.controls },
    )

    val controls = persistentListOf(
        enabledControl,
        styleControls,
        textFieldStyleDemoControls,
        placeholderStyleDemoControls,
    )
}

@Preview
@Composable
private fun CurrencyAmountFieldDemoPreview() {
    PaletteTheme {
        CurrencyAmountFieldDemo(
            state = rememberCurrencyAmountFieldDemoState(initialText = "123.45"),
        )
    }
}
