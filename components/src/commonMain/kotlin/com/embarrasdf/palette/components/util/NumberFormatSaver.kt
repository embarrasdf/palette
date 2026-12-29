package com.embarrasdf.palette.components.util

import com.embarrasdf.palette.formats.core.IntGrouping
import com.embarrasdf.palette.formats.core.NumberFormat

private const val MinNumDecimalValuesKey = "minNumDecimalValues"
private const val MaxNumDecimalValuesKey = "maxNumDecimalValues"
private const val PositiveSignKey = "positiveSign"
private const val NegativeSignKey = "negativeSign"
private const val DecimalSeparatorKey = "decimalSeparator"
private const val GroupingNumDigitsKey = "groupingNumDigits"
private const val GroupingSeparatorKey = "groupingSeparator"

val NumberFormatSaver = mapSaverSafe(
    save = { value ->
        val uniformGrouping = value.intGrouping as? IntGrouping.Uniform
        mapOf(
            MinNumDecimalValuesKey to value.minNumDecimalValues,
            MaxNumDecimalValuesKey to value.maxNumDecimalValues,
            PositiveSignKey to value.positiveSign,
            NegativeSignKey to value.negativeSign,
            DecimalSeparatorKey to value.decimalSeparator.toString(),
            GroupingNumDigitsKey to uniformGrouping?.numDigits,
            GroupingSeparatorKey to uniformGrouping?.separator?.toString(),
        )
    },
    restore = { map ->
        val groupingNumDigits = map[GroupingNumDigitsKey] as Int?
        NumberFormat(
            numDecimalValuesRange = (map[MinNumDecimalValuesKey] as Int)..(map[MaxNumDecimalValuesKey] as Int),
            positiveSign = map[PositiveSignKey] as String?,
            negativeSign = map[NegativeSignKey] as String,
            decimalSeparator = (map[DecimalSeparatorKey] as String).single(),
            intGrouping = if (groupingNumDigits == null) {
                IntGrouping.None
            } else {
                IntGrouping.Uniform(
                    numDigits = groupingNumDigits,
                    separator = (map[GroupingSeparatorKey] as String).single(),
                )
            },
        )
    },
)
