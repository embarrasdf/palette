package com.embarrasdf.palette.components.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class CheckboxStyle(
    val toggleButtonStyle: ToggleButtonStyle = ToggleButtonStyle(),
    val textStyle: TextStyle = TextStyle(),
)

/** A [ToggleButton] with checkbox semantics that shows a checked or unchecked box glyph. */
@Composable
fun Checkbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: CheckboxStyle = CheckboxStyle(),
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    ToggleButton(
        value = isChecked,
        onValueChange = onCheckedChange,
        style = style.toggleButtonStyle,
        enabled = enabled,
        role = Role.Checkbox,
        interactionSource = interactionSource,
        modifier = modifier,
    ) { checked ->
        Text(
            text = if (checked) "☑︎" else "☐",
            style = style.textStyle,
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
