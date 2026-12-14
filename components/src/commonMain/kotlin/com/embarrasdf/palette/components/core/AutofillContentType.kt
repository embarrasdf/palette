package com.embarrasdf.palette.components.core

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics

/**
 * Declares [contentType] as the autofill semantics of a text field.
 *
 * On Android, this is read by the Autofill framework (and Credential Manager, via autofill).
 * It is a no-op if [contentType] is null.
 */
internal fun Modifier.autofillContentType(contentType: ContentType?): Modifier = if (contentType == null) {
    this
} else {
    this.semantics { this.contentType = contentType }
}

/**
 * Maps [contentType] to platform IME options for platforms that don't read the `contentType`
 * semantics property.
 *
 * iOS maps it to `UITextInputTraits.textContentType` so AutoFill can suggest usernames and
 * passwords. Other platforms return the receiver unchanged. If the receiver already has
 * `platformImeOptions` set, it is returned unchanged, so explicit options always take precedence.
 */
internal expect fun KeyboardOptions.withAutofillContentType(contentType: ContentType?): KeyboardOptions
