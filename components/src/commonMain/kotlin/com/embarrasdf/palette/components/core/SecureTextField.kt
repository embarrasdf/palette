package com.embarrasdf.palette.components.core

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
 *   is shown. That edge uses the placement's slot style, and any edge content passed for the same edge sits
 *   beside the toggle, with the toggle outermost.
 * @param contentType The autofill semantics of this field. Defaults to [ContentType.Password]; use
 *   [ContentType.NewPassword] for sign-up and password-change screens. See [TextField] for per-platform behavior.
 * @param leading Content before the text, inside the decoration. See [TextFieldDecoration].
 * @param trailing Content after the text, inside the decoration.
 * @param top Content above the text, inside the decoration.
 * @param bottom Content below the text, inside the decoration.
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
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    top: (@Composable () -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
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
    val decorationStyle = textFieldStyle.decorationStyle
    fun edgeContent(
        edge: Edge,
        content: (@Composable () -> Unit)?,
    ): (@Composable () -> Unit)? = if (edge == placement.edge) {
        withRevealToggle(edge = edge, content = content, revealToggle = revealToggle, placement = placement)
    } else {
        content
    }
    val resolvedDecorator = textFieldDecorator(
        decorator = decorator,
        style = decorationStyle.copy(edgeLayoutStyle = decorationStyle.edgeLayoutStyle.withPlacement(placement)),
        leading = edgeContent(edge = Edge.Leading, content = leading),
        trailing = edgeContent(edge = Edge.Trailing, content = trailing),
        top = edgeContent(edge = Edge.Top, content = top),
        bottom = edgeContent(edge = Edge.Bottom, content = bottom),
    )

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

/**
 * Combines [content] and [revealToggle] for the toggle's edge, with the toggle outermost. Both always sit in the
 * same Row, so the toggle coming and going doesn't move [content] in the composition.
 */
private fun withRevealToggle(
    edge: Edge,
    content: (@Composable () -> Unit)?,
    revealToggle: (@Composable () -> Unit)?,
    placement: EdgePlacement,
): (@Composable () -> Unit)? {
    if (content == null && revealToggle == null) return null
    return {
        Row(
            horizontalArrangement = Arrangement.spacedBy(placement.slotStyle.spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (edge == Edge.Leading) revealToggle?.invoke()
            content?.invoke()
            if (edge != Edge.Leading) revealToggle?.invoke()
        }
    }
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
