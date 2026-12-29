package com.embarrasdf.palette.components.util

import com.embarrasdf.palette.formats.core.Capitalization
import com.embarrasdf.palette.formats.core.TextFormat

private const val CapitalizationKey = "capitalization"
private const val CapitalizeFirstCharKey = "capitalizeFirstChar"
private const val WordDelimiterKey = "wordDelimiter"
private const val ReplacedKey = "replaced"
private const val ReplacementsKey = "replacements"

val TextFormatSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            CapitalizationKey to Capitalization.toKey(value.capitalization).name,
            CapitalizeFirstCharKey to (value.capitalization as? Capitalization.Alternating)?.capitalizeFirstChar,
            WordDelimiterKey to value.wordDelimiter,
            ReplacedKey to value.replacements.keys.toList(),
            ReplacementsKey to value.replacements.values.toList(),
        )
    },
    restore = { map ->
        val replaced = (map[ReplacedKey] as List<*>).map { it as String }
        val replacements = (map[ReplacementsKey] as List<*>).map { it as String }
        TextFormat(
            capitalization = Capitalization.fromKey(
                key = Capitalization.Key.valueOf(map[CapitalizationKey] as String),
                capitalizeFirstChar = map[CapitalizeFirstCharKey] as Boolean? ?: true,
            ),
            wordDelimiter = map[WordDelimiterKey] as String,
            replacements = replaced.zip(replacements).toMap(),
        )
    },
)
