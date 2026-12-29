package com.embarrasdf.palette.components.util

import com.embarrasdf.palette.formats.money.MoneyFormat

private const val CurrencySymbolKey = "currencySymbol"
private const val NumberFormatKey = "numberFormat"

val MoneyFormatSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            CurrencySymbolKey to value.currencySymbol,
            NumberFormatKey to save(value = value.numberFormat, saver = NumberFormatSaver, scope = this),
        )
    },
    restore = { map ->
        MoneyFormat(
            currencySymbol = map[CurrencySymbolKey] as String?,
            numberFormat = map.requireRestore(key = NumberFormatKey, saver = NumberFormatSaver),
        )
    },
)
