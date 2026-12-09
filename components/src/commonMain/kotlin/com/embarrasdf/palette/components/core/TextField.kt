package com.embarrasdf.palette.components.core

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.formats.core.inputTransformation

data class TextFieldStyle(
    val textStyle: TextStyle = TextStyle(),
    val cursorBrush: Brush = SolidColor(Color.Unspecified),
    val borderStroke: BorderStroke = BorderStroke(width = 1.dp, color = Color.Unspecified),
    val contentPadding: PaddingValues = PaddingValues(8.dp),
    val disabledContentAlpha: Float = 1f,
)

/**
 * A single or multi-line text field with palette styling, built on [BasicTextField].
 *
 * @param contentType The autofill semantics of this field, e.g. [ContentType.Username] or
 *   [ContentType.EmailAddress]. On Android this is read by the Autofill framework; on iOS it is mapped to
 *   `UITextContentType` (Username, NewUsername, Password, NewPassword, EmailAddress, SmsOtpCode) unless
 *   [keyboardOptions] already sets `platformImeOptions`. Desktop and web don't currently use it.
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
) {
    val textStyle = style.textStyle
    val resolvedDecorator = decorator
        ?: TextFieldDefaults.textFieldDecorator(borderStroke = style.borderStroke, padding = style.contentPadding)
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

    val BorderStroke: BorderStroke = BorderStroke(
        width = 1.dp,
        color = Color.Unspecified,
    )

    val Padding = PaddingValues(8.dp)

    /**
     * The default palette decoration: a border and padding around the text, with optional content on each edge
     * of the text inside the border, laid out by [EdgeLayout] with [edgeLayoutStyle].
     *
     * The text fills the field's width, so with a fixed width, [trailing] content sits at the far edge. For
     * content outside the border, such as a label above the field, wrap the text field in an [EdgeLayout].
     */
    @Composable
    fun textFieldDecorator(
        borderStroke: BorderStroke = BorderStroke,
        padding: PaddingValues = Padding,
        edgeLayoutStyle: EdgeLayoutStyle = EdgeLayoutStyle(),
        leading: (@Composable () -> Unit)? = null,
        trailing: (@Composable () -> Unit)? = null,
        top: (@Composable () -> Unit)? = null,
        bottom: (@Composable () -> Unit)? = null,
    ): TextFieldDecorator = TextFieldDecorator { innerTextField ->
        Box(
            modifier = Modifier
                .border(borderStroke)
                .padding(padding),
            propagateMinConstraints = true,
        ) {
            EdgeLayout(
                style = edgeLayoutStyle,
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
