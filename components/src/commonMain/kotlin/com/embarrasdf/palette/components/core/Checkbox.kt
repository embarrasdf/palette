package com.embarrasdf.palette.components.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class CheckboxStyle(
    val toggleStyle: ToggleStyle = ToggleStyle(),
    val textStyle: TextStyle = TextStyle(),
    /** Space around the box glyph, inside the toggle's pressed indication. */
    val contentPadding: PaddingValues = PaddingValues(0.dp),
)

/** A [Toggle] with checkbox semantics that shows a checked or unchecked box glyph. */
@Composable
fun Checkbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: CheckboxStyle = CheckboxStyle(),
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    Toggle(
        value = isChecked,
        onValueChange = onCheckedChange,
        style = style.toggleStyle,
        enabled = enabled,
        role = Role.Checkbox,
        interactionSource = interactionSource,
        modifier = modifier,
    ) { checked ->
        Text(
            text = if (checked) "☑︎" else "☐",
            style = style.textStyle,
            modifier = Modifier.padding(style.contentPadding),
        )
    }
}

@Preview
@Composable
private fun Preview(@PreviewParameter(BoolPreviewParameterProvider::class) checkedInitial: Boolean) {
    Surface {
        var isChecked by remember { mutableStateOf(checkedInitial) }

        Checkbox(
            isChecked = isChecked,
            onCheckedChange = { checked -> isChecked = checked },
        )
    }
}
