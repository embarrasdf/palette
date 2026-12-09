package com.embarrasdf.palette.components.core

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.components.layout.EdgePlacement
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider
import com.embarrasdf.palette.formats.core.inputTransformation

data class SecureTextFieldStyle(
    val textFieldStyle: TextFieldStyle = TextFieldStyle(),
    val revealToggleStyle: RevealToggleStyle = RevealToggleStyle(),
    val revealTogglePlacement: EdgePlacement = EdgePlacement(
        edge = Edge.Trailing,
        slotStyle = EdgeSlotStyle(spacing = 8.dp),
    ),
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
 * @param onRevealedChange Called when the reveal toggle is clicked. When non-null, a [RevealToggle] is placed
 *   inside [decorator], on the edge given by [SecureTextFieldStyle.revealTogglePlacement]; when null, no toggle
 *   is shown.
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

    val revealToggle: (@Composable () -> Unit)? = onRevealedChange?.let {
        {
            RevealToggle(
                revealed = revealed,
                onRevealedChange = onRevealedChange,
                style = style.revealToggleStyle,
                enabled = enabled,
            )
        }
    }
    val placement = style.revealTogglePlacement
    // Both decorators always wrap innerTextField() in an EdgeLayout, so showing or hiding the toggle doesn't
    // move it in the composition. If it moved, BasicTextField would recreate it, and its focus tracking would
    // restart as unfocused, hiding the cursor while the field is still focused.
    val resolvedDecorator = if (decorator == null) {
        TextFieldDefaults.textFieldDecorator(
            borderStroke = textFieldStyle.borderStroke,
            padding = textFieldStyle.contentPadding,
            edgeLayoutStyle = EdgeLayoutStyle().withPlacement(placement),
            leading = revealToggle.takeIf { placement.edge == Edge.Leading },
            trailing = revealToggle.takeIf { placement.edge == Edge.Trailing },
            top = revealToggle.takeIf { placement.edge == Edge.Top },
            bottom = revealToggle.takeIf { placement.edge == Edge.Bottom },
        )
    } else {
        TextFieldDecorator { innerTextField ->
            decorator.Decoration {
                EdgeLayout(placement = placement, edgeContent = revealToggle) {
                    innerTextField()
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
