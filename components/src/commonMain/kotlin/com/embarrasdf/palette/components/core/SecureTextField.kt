package com.embarrasdf.palette.components.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.SecureTextFieldHidePasswordContentDescription
import com.embarrasdf.palette.components.SecureTextFieldShowPasswordContentDescription
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider
import com.embarrasdf.palette.formats.core.inputTransformation

data class SecureTextFieldStyle(
    val textFieldStyle: TextFieldStyle = TextFieldStyle(),
    val revealToggleIconStyle: IconStyle = IconStyle(size = Sizing.Fixed(16.dp)),
    val revealToggleIndication: Indication? = null,
    val revealToggleSpacing: Dp = 8.dp,
)

/**
 * A single-line text field for passwords and other secrets, with palette styling, built on
 * [BasicSecureTextField]. Its parameters mirror [TextField] where they apply, so the two can be swapped.
 *
 * Like [BasicSecureTextField], it disables cut and copy and is always single line.
 *
 * @param textObfuscationMode How the text is obscured while it isn't revealed.
 *   [TextObfuscationMode.System] follows the platform's "show passwords" setting.
 * @param textObfuscationCharacter The character used to obscure text.
 * @param revealed Whether the text is shown in plain text ([TextObfuscationMode.Visible]) instead of
 *   being obscured with [textObfuscationMode].
 * @param onRevealedChange Called when the reveal toggle is clicked. When non-null, a show/hide toggle is placed
 *   after the text, inside [decorator]; when null, no toggle is shown.
 * @param contentType The autofill semantics of this field. Defaults to [ContentType.Password]; use
 *   [ContentType.NewPassword] for sign-up and password-change screens. See [TextField] for per-platform behavior.
 */
@Composable
fun SecureTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    style: SecureTextFieldStyle = SecureTextFieldStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    keyboardOptions: KeyboardOptions = SecureTextFieldDefaults.KeyboardOptions,
    onKeyboardAction: KeyboardActionHandler? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    decorator: TextFieldDecorator? = null,
    scrollState: ScrollState = rememberScrollState(),
    textObfuscationMode: TextObfuscationMode = TextObfuscationMode.System,
    textObfuscationCharacter: Char = SecureTextFieldDefaults.ObfuscationCharacter,
    revealed: Boolean = false,
    onRevealedChange: ((Boolean) -> Unit)? = null,
    contentType: ContentType = ContentType.Password,
) {
    val textFieldStyle = style.textFieldStyle
    val textStyle = textFieldStyle.textStyle

    val formatInputTransformation = textStyle.format.inputTransformation
    val combinedInputTransformation = when {
        inputTransformation != null -> inputTransformation.then(formatInputTransformation)
        else -> formatInputTransformation
    }

    val baseDecorator = decorator ?: TextFieldDefaults.textFieldDecorator(
        borderStroke = textFieldStyle.borderStroke,
        padding = textFieldStyle.contentPadding,
    )
    // Keep the same structure whether or not the toggle is shown. If innerTextField() moved in the
    // composition, BasicTextField would recreate it, and its focus tracking would restart as unfocused,
    // hiding the cursor while the field is still focused.
    val resolvedDecorator = TextFieldDecorator { innerTextField ->
        baseDecorator.Decoration {
            Row(
                horizontalArrangement = Arrangement.spacedBy(style.revealToggleSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = if (onRevealedChange != null) Modifier.weight(1f) else Modifier) {
                    innerTextField()
                }
                if (onRevealedChange != null) {
                    RevealToggle(
                        revealed = revealed,
                        onRevealedChange = onRevealedChange,
                        enabled = enabled,
                        iconStyle = style.revealToggleIconStyle,
                        indication = style.revealToggleIndication,
                    )
                }
            }
        }
    }

    BasicSecureTextField(
        state = state,
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else textFieldStyle.disabledContentAlpha }
            .autofillContentType(contentType),
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = combinedInputTransformation,
        textStyle = textStyle.composeTextStyle,
        keyboardOptions = keyboardOptions.withAutofillContentType(contentType),
        onKeyboardAction = onKeyboardAction,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = textFieldStyle.cursorBrush,
        decorator = resolvedDecorator,
        textObfuscationMode = if (revealed) TextObfuscationMode.Visible else textObfuscationMode,
        textObfuscationCharacter = textObfuscationCharacter,
        scrollState = scrollState,
    )
}

@Composable
private fun RevealToggle(
    revealed: Boolean,
    onRevealedChange: (Boolean) -> Unit,
    enabled: Boolean,
    iconStyle: IconStyle,
    indication: Indication?,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
        contentDescription = if (revealed) {
            SecureTextFieldHidePasswordContentDescription
        } else {
            SecureTextFieldShowPasswordContentDescription
        },
        style = iconStyle,
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = indication,
                enabled = enabled,
                role = Role.Button,
                onClick = { onRevealedChange(!revealed) },
            ),
    )
}

object SecureTextFieldDefaults {
    /** Matches [BasicSecureTextField]'s defaults: a password keyboard with auto-correct disabled. */
    val KeyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Password,
        autoCorrectEnabled = false,
    )

    const val ObfuscationCharacter: Char = '•'
}

@Preview
@Composable
private fun SecureTextFieldPreview(@PreviewParameter(BoolPreviewParameterProvider::class) revealed: Boolean) {
    Surface {
        SecureTextField(
            state = rememberTextFieldState("password"),
            revealed = revealed,
            onRevealedChange = {},
        )
    }
}
