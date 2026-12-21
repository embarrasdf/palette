package com.embarrasdf.palette.components.demo.core

import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.listControl
import com.embarrasdf.palette.theme.primitive.FontFamily
import com.embarrasdf.palette.theme.primitive.isSupported

/**
 * A dropdown of [values] (typically the families supported on the current platform). The selected
 * family is always included so an unsupported default (e.g. Monospace on web) can still be shown.
 */
inline fun <T : FontFamily> fontFamilyControl(
    crossinline values: () -> List<T>,
    crossinline selectedValue: () -> T,
    crossinline onValueChange: (T) -> Unit,
    name: String = "Font family",
): Control.Dropdown<T> = listControl(
    name = name,
    values = {
        val selected = selectedValue()
        val available = values()
        if (selected in available) available else available + selected
    },
    selectedValue = selectedValue,
    onValueChange = onValueChange,
    itemName = { it.name },
)

/** The generic families that render correctly on the current platform. */
val SupportedGenericFontFamilies: List<FontFamily.Generic>
    get() = FontFamily.generic.filter { it.isSupported }
