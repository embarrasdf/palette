package com.embarrasdf.palette.components.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview

data class ToggleStyle(
    val indication: Indication? = null,
    val disabledContentAlpha: Float = 1f,
)

/**
 * A two-state control that shows [content] for its current [value], with no container of its own. For a toggle
 * drawn as a button, use [ToggleButton].
 *
 * It reports its on/off state to accessibility services, announced according to [role] (for example "checked"
 * for [Role.Checkbox], "on" for [Role.Switch]). Give the content a fixed label that doesn't change with
 * [value], such as "Show password"; the state is announced separately.
 */
@Composable
fun Toggle(
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: ToggleStyle = ToggleStyle(),
    enabled: Boolean = true,
    role: Role = Role.Switch,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable (value: Boolean) -> Unit,
) {
    Box(
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else style.disabledContentAlpha }
            .toggleable(
                value = value,
                interactionSource = interactionSource,
                indication = style.indication,
                enabled = enabled,
                role = role,
                onValueChange = onValueChange,
            ),
    ) {
        content(value)
    }
}

@Preview
@Composable
private fun TogglePreview() {
    Surface {
        var value by remember { mutableStateOf(false) }
        Toggle(
            value = value,
            onValueChange = { newValue -> value = newValue },
        ) { isOn ->
            Text(if (isOn) "On" else "Off")
        }
    }
}
