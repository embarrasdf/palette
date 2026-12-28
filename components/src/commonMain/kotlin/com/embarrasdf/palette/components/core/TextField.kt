package com.embarrasdf.palette.components.core

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.then
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.formats.core.inputTransformation

data class TextFieldStyle(
    val textStyle: TextStyle = TextStyle(),
    val cursorBrush: Brush = SolidColor(Color.Unspecified),
    val decorationStyle: TextFieldDecorationStyle = TextFieldDecorationStyle(),
    val disabledContentAlpha: Float = 1f,
)

/**
 * A single or multi-line text field with palette styling, built on [BasicTextField].
 *
 * @param contentType The autofill semantics of this field, e.g. [ContentType.Username] or
 *   [ContentType.EmailAddress]. On Android this is read by the Autofill framework; on iOS it is mapped to
 *   `UITextContentType` (Username, NewUsername, Password, NewPassword, EmailAddress, SmsOtpCode) unless
 *   [keyboardOptions] already sets `platformImeOptions`. Desktop and web don't currently use it.
 * @param leading Content before the text, inside the decoration. See [TextFieldDecoration].
 * @param trailing Content after the text, inside the decoration.
 * @param top Content above the text, inside the decoration.
 * @param bottom Content below the text, inside the decoration.
 */
@Composable
fun TextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    style: TextFieldStyle = TextFieldStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    outputTransformation: OutputTransformation? = null,
    decorator: TextFieldDecorator? = null,
    scrollState: ScrollState = rememberScrollState(),
    contentType: ContentType? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    top: (@Composable () -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
) {
    val textStyle = style.textStyle
    val resolvedDecorator = textFieldDecorator(
        decorator = decorator,
        style = style.decorationStyle,
        leading = leading,
        trailing = trailing,
        top = top,
        bottom = bottom,
    )
    val color = textStyle.composeTextStyle.color

    val formatInputTransformation = textStyle.format.inputTransformation
    val combinedInputTransformation = when {
        inputTransformation != null -> inputTransformation.then(formatInputTransformation)
        else -> formatInputTransformation
    }

    BasicTextField(
        state = state,
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else style.disabledContentAlpha }
            .autofillContentType(contentType),
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = combinedInputTransformation,
        textStyle = textStyle.composeTextStyle.copy(color = color),
        keyboardOptions = keyboardOptions.withAutofillContentType(contentType),
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = style.cursorBrush,
        outputTransformation = outputTransformation,
        decorator = resolvedDecorator,
        scrollState = scrollState,
    )
}

object TextFieldDefaults {
    val CursorBrush: Brush = SolidColor(Color.Unspecified)

    /** A decorator that draws a [TextFieldDecoration] with [style] and the given edge content. */
    fun textFieldDecorator(
        style: TextFieldDecorationStyle = TextFieldDecorationStyle(),
        leading: (@Composable () -> Unit)? = null,
        trailing: (@Composable () -> Unit)? = null,
        top: (@Composable () -> Unit)? = null,
        bottom: (@Composable () -> Unit)? = null,
    ): TextFieldDecorator = TextFieldDecorator { innerTextField ->
        TextFieldDecoration(
            innerTextField = innerTextField,
            style = style,
            leading = leading,
            trailing = trailing,
            top = top,
            bottom = bottom,
        )
    }
}

/**
 * Resolves the decorator for [TextField] and [SecureTextField]: the default [TextFieldDecoration], or a custom
 * [decorator] with the edge content laid out inside it.
 *
 * Both always wrap the text in an [EdgeLayout], so edge content coming and going never moves the text in the
 * composition. If it moved, BasicTextField would recreate it, and its focus tracking would restart as
 * unfocused, hiding the cursor while the field is still focused.
 */
internal fun textFieldDecorator(
    decorator: TextFieldDecorator?,
    style: TextFieldDecorationStyle,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    top: (@Composable () -> Unit)?,
    bottom: (@Composable () -> Unit)?,
): TextFieldDecorator = if (decorator == null) {
    TextFieldDefaults.textFieldDecorator(
        style = style,
        leading = leading,
        trailing = trailing,
        top = top,
        bottom = bottom,
    )
} else {
    TextFieldDecorator { innerTextField ->
        decorator.Decoration {
            EdgeLayout(
                style = style.edgeLayoutStyle,
                leading = leading,
                trailing = trailing,
                top = top,
                bottom = bottom,
            ) {
                innerTextField()
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    Surface {
        TextField(
            state = rememberTextFieldState("text"),
        )
    }
}
