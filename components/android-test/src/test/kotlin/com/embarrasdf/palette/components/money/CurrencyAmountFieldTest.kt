package com.embarrasdf.palette.components.money

import androidx.compose.foundation.text.input.rememberTextFieldState
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.formats.money.MoneyFormat
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class CurrencyAmountFieldTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun currencyAmountField(@TestParameter isEnabled: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                Surface(style = PaletteTheme.component.core.surface.default) {
                    CurrencyAmountField(
                        moneyFormat = MoneyFormat(),
                        textFieldState = rememberTextFieldState(initialText = "12"),
                        style = PaletteTheme.component.money.currencyAmountField,
                        enabled = isEnabled,
                    )
                }
            }
        }
    }
}
