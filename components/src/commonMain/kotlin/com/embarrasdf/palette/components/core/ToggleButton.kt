package com.embarrasdf.palette.components.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class ToggleButtonStyle(
    val buttonStyle: ButtonStyle = ButtonStyle(),
)

/**
 * A [Toggle] drawn as a [Button]: the button's container, padding, indication and disabled alphas, with toggle
 * semantics announced according to [role] in place of the button's.
 */
@Composable
fun ToggleButton(
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: ToggleButtonStyle = ToggleButtonStyle(),
    enabled: Boolean = true,
    role: Role = Role.Switch,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable (value: Boolean) -> Unit,
) {
    Button(
        onClick = { onValueChange(!value) },
        style = style.buttonStyle,
        enabled = enabled,
        interactionSource = interactionSource ?: remember { MutableInteractionSource() },
        // Outer semantics take precedence over the Button role Button sets on itself.
        modifier = modifier.semantics(mergeDescendants = true) {
            this.role = role
            toggleableState = ToggleableState(value)
        },
    ) {
        content(value)
    }
}

@Preview
@Composable
private fun ToggleButtonPreview(@PreviewParameter(BoolPreviewParameterProvider::class) valueInitial: Boolean) {
    Surface {
        var value by remember { mutableStateOf(valueInitial) }
        ToggleButton(
            value = value,
            onValueChange = { newValue -> value = newValue },
        ) { isOn ->
            Text(if (isOn) "On" else "Off")
        }
    }
}
