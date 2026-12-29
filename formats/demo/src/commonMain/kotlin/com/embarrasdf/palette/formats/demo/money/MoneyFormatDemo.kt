package com.embarrasdf.palette.formats.demo.money

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.util.MoneyFormatSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.formats.demo.core.NumberFormatDemoControl
import com.embarrasdf.palette.formats.demo.core.NumberFormatDemoState
import com.embarrasdf.palette.formats.demo.core.NumberFormatDemoStateSaver
import com.embarrasdf.palette.formats.money.MoneyFormat
import com.embarrasdf.palette.formats.money.format
import com.embarrasdf.palette.formats.money.update
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun MoneyFormatDemo(
    modifier: Modifier = Modifier,
    state: MoneyFormatDemoState = rememberMoneyFormatDemoState(),
    control: MoneyFormatDemoControl = rememberMoneyFormatDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        MoneyFormatDemo(
            state = state,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
fun DemoScope.MoneyFormatDemo(
    modifier: Modifier = Modifier,
    state: MoneyFormatDemoState = rememberMoneyFormatDemoState(),
) {
    Text(
        text = state.text,
        style = PaletteTheme.component.core.text.headline,
        modifier = modifier.align(Alignment.Center),
    )
}

@Composable
fun rememberMoneyFormatDemoState(moneyFormatInitial: MoneyFormat = MoneyFormat()): MoneyFormatDemoState {
    return rememberSaveable(
        moneyFormatInitial,
        saver = MoneyFormatDemoStateSaver,
    ) {
        MoneyFormatDemoState(
            moneyFormatInitial = moneyFormatInitial,
        )
    }
}

@Stable
class MoneyFormatDemoState(
    moneyFormatInitial: MoneyFormat = MoneyFormat(),
    val demoTextFieldState: TextFieldState = TextFieldState("12345678.90"),
    val currencySymbolTextFieldState: TextFieldState = TextFieldState(
        initialText = moneyFormatInitial.currencySymbol.orEmpty(),
    ),
    val numberFormatDemoState: NumberFormatDemoState = NumberFormatDemoState(
        numberFormatInitial = moneyFormatInitial.numberFormat,
        demoTextFieldState = demoTextFieldState,
    ),
) {
    var moneyFormat by mutableStateOf(moneyFormatInitial)
        internal set

    val text by derivedStateOf {
        moneyFormat.format(demoTextFieldState.text.toString())
    }
}

private const val MoneyFormatKey = "moneyFormat"
private const val CurrencySymbolTextFieldStateKey = "currencySymbolTextFieldState"
private const val NumberFormatDemoStateKey = "numberFormatDemoState"

val MoneyFormatDemoStateSaver = mapSaverSafe(
    save = { state ->
        mapOf(
            MoneyFormatKey to save(value = state.moneyFormat, saver = MoneyFormatSaver, scope = this),
            CurrencySymbolTextFieldStateKey to save(
                value = state.currencySymbolTextFieldState,
                saver = TextFieldState.Saver,
                scope = this,
            ),
            NumberFormatDemoStateKey to save(
                value = state.numberFormatDemoState,
                saver = NumberFormatDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        val numberFormatDemoState: NumberFormatDemoState = map.requireRestore(
            key = NumberFormatDemoStateKey,
            saver = NumberFormatDemoStateSaver,
        )

        MoneyFormatDemoState(
            moneyFormatInitial = map.requireRestore(key = MoneyFormatKey, saver = MoneyFormatSaver),
            demoTextFieldState = numberFormatDemoState.demoTextFieldState,
            currencySymbolTextFieldState = map.requireRestore(
                key = CurrencySymbolTextFieldStateKey,
                saver = TextFieldState.Saver,
            ),
            numberFormatDemoState = numberFormatDemoState,
        )
    },
)

@Composable
fun rememberMoneyFormatDemoControl(
    state: MoneyFormatDemoState,
    updateState: (MoneyFormat) -> Unit = { state.moneyFormat = it },
): MoneyFormatDemoControl {
    return remember(state, state.moneyFormat) {
        MoneyFormatDemoControl(
            state = state,
            onValueChange = updateState,
        )
    }
}

@Stable
class MoneyFormatDemoControl(
    val state: MoneyFormatDemoState,
    val onValueChange: (MoneyFormat) -> Unit,
) {
    val demoTextFieldControl = Control.TextField(
        name = "Number",
        includeLabel = false,
        textFieldState = state.demoTextFieldState,
        keyboardOptions = {
            KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
            )
        },
    )

    val currencySymbolControl = Control.TextField(
        name = "Currency symbol",
        textFieldState = state.currencySymbolTextFieldState,
        onValueChange = { newValue ->
            val newState = state.moneyFormat.update(
                currencySymbol = newValue,
            )
            onValueChange(newState)
        },
    )

    val numberFormatDemoControl = NumberFormatDemoControl(
        state = state.numberFormatDemoState,
        onValueChange = { newValue ->
            state.numberFormatDemoState.numberFormat = newValue
            val newState = state.moneyFormat.update(
                numberFormat = newValue,
            )
            onValueChange(newState)
        },
        includeTextFieldControl = false,
    )
    val numberFormatControls = Control.ControlColumn(
        name = "Number format",
        controls = { numberFormatDemoControl.controls },
        expandedInitial = true,
        indent = true,
    )

    val controls: PersistentList<Control> = persistentListOf(
        demoTextFieldControl,
        currencySymbolControl,
        numberFormatControls,
    )
}

@Preview
@Composable
private fun MoneyFormatDemoPreview() {
    PaletteTheme {
        MoneyFormatDemo()
    }
}
