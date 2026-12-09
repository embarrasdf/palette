package com.embarrasdf.palette.components.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class ToggleStyle(
    /**
     * A button drawn behind the content. When set, its own indication and disabled alphas apply, and
     * [indication] and [disabledContentAlpha] are unused. When null, the toggle is just its content.
     */
    val container: ButtonStyle? = null,
    val indication: Indication? = null,
    val disabledContentAlpha: Float = 1f,
)

/**
 * A two-state control that shows [content] for its current [value].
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
    // The content moves between the bare and contained layouts without losing its state.
    val movableContent = remember(content) { movableContentOf<Boolean> { content(it) } }
    val container = style.container
    if (container == null) {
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
            movableContent(value)
        }
    } else {
        Button(
            onClick = { onValueChange(!value) },
            style = container,
            enabled = enabled,
            interactionSource = interactionSource ?: remember { MutableInteractionSource() },
            // Outer semantics take precedence over the Button role Button sets on itself.
            modifier = modifier.semantics(mergeDescendants = true) {
                this.role = role
                toggleableState = ToggleableState(value)
            },
        ) {
            movableContent(value)
        }
    }
}

@Preview
@Composable
private fun TogglePreview(@PreviewParameter(BoolPreviewParameterProvider::class) contained: Boolean) {
    Surface {
        var value by remember { mutableStateOf(false) }
        Toggle(
            value = value,
            onValueChange = { newValue -> value = newValue },
            style = ToggleStyle(container = if (contained) ButtonStyle() else null),
        ) { isOn ->
            Text(if (isOn) "On" else "Off")
        }
    }
}
