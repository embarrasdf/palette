package com.embarrasdf.palette.components.demo.util

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.text.input.KeyboardType

private enum class KeyboardTypeEnum(
    val keyboardType: KeyboardType,
) {
    Unspecified(KeyboardType.Unspecified),
    Text(KeyboardType.Text),
    Ascii(KeyboardType.Ascii),
    Number(KeyboardType.Number),
    Phone(KeyboardType.Phone),
    Uri(KeyboardType.Uri),
    Email(KeyboardType.Email),
    Password(KeyboardType.Password),
    NumberPassword(KeyboardType.NumberPassword),
    Decimal(KeyboardType.Decimal),
}

private fun KeyboardType.toEnum() = KeyboardTypeEnum.entries
    .find { it.keyboardType == this } ?: KeyboardTypeEnum.Unspecified

val KeyboardTypeSaver = object : Saver<KeyboardType, Any> {
    override fun SaverScope.save(value: KeyboardType): Any? {
        return value.toEnum().name
    }

    override fun restore(value: Any): KeyboardType? {
        // Unknown names restore to null rather than throwing, like an absent value.
        return KeyboardTypeEnum.entries.find { it.name == value }?.keyboardType
    }
}
