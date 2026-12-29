package com.embarrasdf.palette.components.core

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.PlatformImeOptions
import platform.UIKit.UITextContentTypeEmailAddress
import platform.UIKit.UITextContentTypeNewPassword
import platform.UIKit.UITextContentTypeOneTimeCode
import platform.UIKit.UITextContentTypePassword
import platform.UIKit.UITextContentTypeUsername

// Compose iOS doesn't read the `contentType` semantics property, so AutoFill only sees the
// `textContentType` derived from `KeyboardType` (Password, Email, Phone). Map the autofill
// content types relevant to sign-in explicitly.
@OptIn(ExperimentalComposeUiApi::class)
internal actual fun KeyboardOptions.withAutofillContentType(contentType: ContentType?): KeyboardOptions {
    if (contentType == null || platformImeOptions != null) return this
    val uiTextContentType = contentType.toUITextContentType() ?: return this
    return copy(
        platformImeOptions = PlatformImeOptions {
            textContentType(uiTextContentType)
        },
    )
}

private fun ContentType.toUITextContentType(): String? = when (this) {
    ContentType.Username, ContentType.NewUsername -> UITextContentTypeUsername
    ContentType.Password -> UITextContentTypePassword
    ContentType.NewPassword -> UITextContentTypeNewPassword
    ContentType.EmailAddress -> UITextContentTypeEmailAddress
    ContentType.SmsOtpCode -> UITextContentTypeOneTimeCode
    else -> null
}
