package com.embarrasdf.palette.components.util

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import com.embarrasdf.palette.formats.core.Capitalization
import com.embarrasdf.palette.formats.core.IntGrouping
import com.embarrasdf.palette.formats.core.NumberFormat
import com.embarrasdf.palette.formats.core.TextFormat
import com.embarrasdf.palette.formats.money.MoneyFormat
import kotlin.test.Test
import kotlin.test.assertEquals

class FormatSaversTest {

    @Test
    fun numberFormatSurvivesRestore() {
        listOf(
            NumberFormat(),
            NumberFormat(
                numDecimalValuesRange = 1..4,
                positiveSign = "+",
                negativeSign = "~",
                decimalSeparator = ',',
                intGrouping = IntGrouping.Uniform(numDigits = 4, separator = ' '),
            ),
            NumberFormat(intGrouping = IntGrouping.None),
        ).forEach { assertEquals(expected = it, actual = NumberFormatSaver.roundTrip(it)) }
    }

    @Test
    fun moneyFormatSurvivesRestore() {
        listOf(
            MoneyFormat(),
            MoneyFormat(currencySymbol = null, numberFormat = NumberFormat(intGrouping = IntGrouping.None)),
        ).forEach { assertEquals(expected = it, actual = MoneyFormatSaver.roundTrip(it)) }
    }

    @Test
    fun textFormatSurvivesRestore() {
        listOf(
            TextFormat(),
            TextFormat(
                capitalization = Capitalization.Alternating(capitalizeFirstChar = false),
                wordDelimiter = "_",
                replacements = mapOf("a" to "b", "c" to "d"),
            ),
        ).forEach { assertEquals(expected = it, actual = TextFormatSaver.roundTrip(it)) }
    }

    private fun <T> Saver<T, Any>.roundTrip(value: T): T? {
        val scope = SaverScope { true }
        val saved = with(this) { scope.save(value) }
        return restore(requireNotNull(saved))
    }
}
