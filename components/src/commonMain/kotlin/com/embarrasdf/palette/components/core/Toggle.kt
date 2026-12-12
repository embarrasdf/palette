package com.embarrasdf.palette.components.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.indication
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
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

data class ToggleStyle(
    val indication: Indication? = null,
    val disabledContentAlpha: Float = 1f,
    /**
     * The smallest size the toggle responds to touches and is reported to accessibility services at. When the
     * content is smaller, the touch target extends evenly beyond it without changing the toggle's layout size,
     * so it can sit inline, for example in a text field.
     */
    val minTouchTargetSize: Dp = 0.dp,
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
    // The touch target can be larger than the content, but the indication draws on the content alone, so the two
    // share an interaction source.
    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val touchTargetMeasurePolicy = remember(style.minTouchTargetSize) {
        touchTargetMeasurePolicy(style.minTouchTargetSize)
    }
    Layout(
        content = {
            Box(
                modifier = Modifier.indication(
                    interactionSource = resolvedInteractionSource,
                    indication = style.indication,
                ),
            ) {
                content(value)
            }
        },
        measurePolicy = touchTargetMeasurePolicy,
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else style.disabledContentAlpha }
            .layoutAtContentSize()
            .toggleable(
                value = value,
                interactionSource = resolvedInteractionSource,
                indication = null,
                enabled = enabled,
                role = role,
                onValueChange = onValueChange,
            ),
    )
}

// Where the content sits within the touch target, so layoutAtContentSize can report the content's size.
private val ContentLeft = VerticalAlignmentLine(::min)
private val ContentRight = VerticalAlignmentLine(::max)
private val ContentTop = HorizontalAlignmentLine(::min)
private val ContentBottom = HorizontalAlignmentLine(::max)

/** Sizes the touch target to at least [minSize] and centers the content in it. */
private fun touchTargetMeasurePolicy(minSize: Dp) = MeasurePolicy { measurables, constraints ->
    val content = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
    val minSizePx = minSize.roundToPx()
    val width = max(content.width, minSizePx).coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = max(content.height, minSizePx).coerceIn(constraints.minHeight, constraints.maxHeight)
    val x = (width - content.width) / 2
    val y = (height - content.height) / 2
    layout(
        width = width,
        height = height,
        alignmentLines = mapOf(
            ContentLeft to x,
            ContentRight to x + content.width,
            ContentTop to y,
            ContentBottom to y + content.height,
        ),
    ) {
        content.place(x, y)
    }
}

/**
 * Reports the content's size as this layout's size, placing the larger touch target around it. Hit testing and
 * semantics use the touch target's bounds, which extend beyond the reported size.
 */
private fun Modifier.layoutAtContentSize() = layout { measurable, constraints ->
    val touchTarget = measurable.measure(constraints)
    fun position(
        line: AlignmentLine,
        fallback: Int,
    ) = touchTarget[line].takeIf { it != AlignmentLine.Unspecified }
        ?: fallback
    val left = position(line = ContentLeft, fallback = 0)
    val right = position(line = ContentRight, fallback = touchTarget.width)
    val top = position(line = ContentTop, fallback = 0)
    val bottom = position(line = ContentBottom, fallback = touchTarget.height)
    val width = (right - left).coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = (bottom - top).coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(width, height) {
        touchTarget.place(
            x = -left + (width - (right - left)) / 2,
            y = -top + (height - (bottom - top)) / 2,
        )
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
            style = ToggleStyle(minTouchTargetSize = 48.dp),
        ) { isOn ->
            Text(if (isOn) "On" else "Off")
        }
    }
}
