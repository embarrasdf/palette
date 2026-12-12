package com.embarrasdf.palette.components.core

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle

data class TextFieldDecorationStyle(
    val borderStroke: BorderStroke = BorderStroke(width = 1.dp, color = Color.Unspecified),
    val contentPadding: PaddingValues = PaddingValues(8.dp),
    /** How [TextFieldDecoration]'s edge content is placed around the text. */
    val edgeLayoutStyle: EdgeLayoutStyle = EdgeLayoutStyle(),
)

/**
 * The decoration palette draws around a text field's text: a border and padding, with optional content on each
 * edge of the text inside the border, laid out by [EdgeLayout].
 *
 * The text fills the field's width, so with a fixed width, [trailing] content sits at the far edge. For content
 * outside the border, such as a label above the field, wrap the text field in an [EdgeLayout] instead.
 *
 * @param innerTextField The text field's text, as passed to a `TextFieldDecorator`.
 */
@Composable
fun TextFieldDecoration(
    innerTextField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    style: TextFieldDecorationStyle = TextFieldDecorationStyle(),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    top: (@Composable () -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .border(style.borderStroke)
            .padding(style.contentPadding),
        propagateMinConstraints = true,
    ) {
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

@Preview
@Composable
private fun TextFieldDecorationPreview() {
    Surface {
        TextFieldDecoration(
            innerTextField = { Text("Text") },
            style = TextFieldDecorationStyle(borderStroke = BorderStroke(width = 1.dp, color = Color.Gray)),
            leading = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    style = IconStyle(size = Sizing.Fixed(16.dp)),
                )
            },
        )
    }
}
