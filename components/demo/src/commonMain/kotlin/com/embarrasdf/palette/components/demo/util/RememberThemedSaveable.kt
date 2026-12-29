package com.embarrasdf.palette.components.demo.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.saveable.rememberSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.save

/**
 * [rememberSaveable] for demo state whose initial values come from the theme. When the theme changes what [init]
 * creates, including while the state was saved, the state starts again from [init] instead of keeping values from
 * the old theme. As with [rememberSaveable], it also starts again when any of [inputs] change, except across a save.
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
        themed.value = initialValue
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
