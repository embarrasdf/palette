package com.embarrasdf.palette.components.demo.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveable
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.save

/**
 * [rememberSaveable] for demo state whose initial values come from the theme. When the theme changes what [init]
 * creates, including while the state was saved, edited values are kept and the others follow the new theme. As with
 * [rememberSaveable], the state starts again from [init] when any of [inputs] change, except across a save.
 */
@Composable
fun <T : Any> rememberThemedSaveable(
    vararg inputs: Any?,
    saver: Saver<T, Any>,
    init: () -> T,
): T {
    val initialValue = init()
    val savedInitialValue = with(saver) { SaveAnything.save(initialValue) }
    val themed = rememberSaveable(*inputs, saver = themedValueSaver(saver)) {
        ThemedValue(value = initialValue, savedInitialValue = savedInitialValue)
    }
    if (themed.savedInitialValue != savedInitialValue) {
        val savedValue = with(saver) { SaveAnything.save(themed.value) }
        val mergedValue = mergeEdits(
            edited = savedValue,
            oldInitial = themed.savedInitialValue,
            newInitial = savedInitialValue,
        )
        themed.value = mergedValue?.let(saver::restore) ?: initialValue
        themed.savedInitialValue = savedInitialValue
    }
    return themed.value
}

/** [savedInitialValue] is the saved form of the value [value] started from, to compare with later initial values. */
private class ThemedValue<T>(
    var value: T,
    var savedInitialValue: Any?,
)

private val SaveAnything = SaverScope { true }

/** The values of [edited] that differ from [oldInitial], and those of [newInitial] for the rest, all in saved form. */
private fun mergeEdits(
    edited: Any?,
    oldInitial: Any?,
    newInitial: Any?,
): Any? {
    if (edited == oldInitial) return newInitial
    val editedMap = edited.asSavedMap() ?: return edited
    val oldInitialMap = oldInitial.asSavedMap() ?: return edited
    val newInitialMap = newInitial.asSavedMap() ?: return edited
    return editedMap.flatMap { (key, value) ->
        val merged = if (key in oldInitialMap && key in newInitialMap) {
            mergeEdits(edited = value, oldInitial = oldInitialMap[key], newInitial = newInitialMap[key])
        } else {
            value
        }
        listOf(key, merged)
    }
}

/**
 * The map that [mapSaverSafe] saved as a list of alternating keys and values, or null for any other value. A color
 * counts as one value, because mixing the channels of two colors gives a third.
 */
private fun Any?.asSavedMap(): Map<String, Any?>? {
    val entries = (this as? List<*>)?.takeIf { it.size % 2 == 0 }?.chunked(2) ?: return null
    if (entries.any { (key) -> key !is String }) return null
    if (ColorSaver.restore(this) != null) return null
    return entries.associate { (key, value) -> key as String to value }
}

private const val ValueKey = "value"
private const val SavedInitialValueKey = "savedInitialValue"

private fun <T : Any> themedValueSaver(saver: Saver<T, Any>) = mapSaverSafe<ThemedValue<T>>(
    save = { themed ->
        mapOf(
            ValueKey to save(value = themed.value, saver = saver, scope = this),
            SavedInitialValueKey to themed.savedInitialValue,
        )
    },
    restore = { map ->
        ThemedValue(
            value = requireNotNull(saver.restore(requireNotNull(map[ValueKey]))),
            savedInitialValue = map[SavedInitialValueKey],
        )
    },
)
