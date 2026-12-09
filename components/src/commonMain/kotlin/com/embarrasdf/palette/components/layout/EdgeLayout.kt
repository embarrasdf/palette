package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.Text
import kotlin.math.roundToInt

/** An edge of [EdgeLayout]'s content. [Leading] and [Trailing] follow the layout direction. */
enum class Edge {
    Leading,
    Trailing,
    Top,
    Bottom,
}

/**
 * Where edge content sits along its edge. For [Edge.Leading] and [Edge.Trailing], [Start] is the top;
 * for [Edge.Top] and [Edge.Bottom], [Start] is the layout direction's start.
 */
enum class EdgeAlignment {
    Start,
    Center,
    End,
}

/** How content in one of [EdgeLayout]'s edge slots is placed. */
data class EdgeSlotStyle(
    val alignment: EdgeAlignment = EdgeAlignment.Center,
    /** The gap between the edge content and the main content. */
    val spacing: Dp = 0.dp,
)

/** Places a single piece of content on one [edge] of another. */
data class EdgePlacement(
    val edge: Edge = Edge.Trailing,
    val slotStyle: EdgeSlotStyle = EdgeSlotStyle(),
)

data class EdgeLayoutStyle(
    val leading: EdgeSlotStyle = EdgeSlotStyle(),
    val trailing: EdgeSlotStyle = EdgeSlotStyle(),
    val top: EdgeSlotStyle = EdgeSlotStyle(alignment = EdgeAlignment.Start),
    val bottom: EdgeSlotStyle = EdgeSlotStyle(alignment = EdgeAlignment.Start),
) {
    /** Returns a copy with [placement]'s slot style applied to its edge. */
    fun withPlacement(placement: EdgePlacement): EdgeLayoutStyle = when (placement.edge) {
        Edge.Leading -> copy(leading = placement.slotStyle)
        Edge.Trailing -> copy(trailing = placement.slotStyle)
        Edge.Top -> copy(top = placement.slotStyle)
        Edge.Bottom -> copy(bottom = placement.slotStyle)
    }
}

/**
 * Lays out [content] with optional content on each of its edges.
 *
 * [leading] and [trailing] sit beside [content], and [top] and [bottom] span the full width above and below it.
 * [content] fills whatever minimum size the layout is given, after the edge content and spacing, so with a fixed
 * width the trailing content sits at the far edge; otherwise everything wraps its content.
 *
 * Adding or removing edge content never moves [content] in the composition, so its state (focus, text field
 * internals) is kept. Each slot should emit a single layout node; wrap several in a `Row` or `Column`.
 */
@Composable
fun EdgeLayout(
    modifier: Modifier = Modifier,
    style: EdgeLayoutStyle = EdgeLayoutStyle(),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    top: (@Composable () -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val measurePolicy = remember(style) { edgeLayoutMeasurePolicy(style) }
    Layout(
        content = {
            // Content is always emitted first so edge slots coming and going don't move it.
            Box(modifier = Modifier.layoutId(EdgeLayoutSlot.Content), propagateMinConstraints = true) {
                content()
            }
            if (leading != null) {
                Box(modifier = Modifier.layoutId(EdgeLayoutSlot.Leading)) { leading() }
            }
            if (trailing != null) {
                Box(modifier = Modifier.layoutId(EdgeLayoutSlot.Trailing)) { trailing() }
            }
            if (top != null) {
                Box(modifier = Modifier.layoutId(EdgeLayoutSlot.Top)) { top() }
            }
            if (bottom != null) {
                Box(modifier = Modifier.layoutId(EdgeLayoutSlot.Bottom)) { bottom() }
            }
        },
        measurePolicy = measurePolicy,
        modifier = modifier,
    )
}

/** Lays out [content] with [edgeContent], if any, on the edge given by [placement]. */
@Composable
fun EdgeLayout(
    placement: EdgePlacement,
    edgeContent: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    EdgeLayout(
        style = EdgeLayoutStyle().withPlacement(placement),
        leading = edgeContent.takeIf { placement.edge == Edge.Leading },
        trailing = edgeContent.takeIf { placement.edge == Edge.Trailing },
        top = edgeContent.takeIf { placement.edge == Edge.Top },
        bottom = edgeContent.takeIf { placement.edge == Edge.Bottom },
        content = content,
        modifier = modifier,
    )
}

private enum class EdgeLayoutSlot {
    Content,
    Leading,
    Trailing,
    Top,
    Bottom,
}

private fun edgeLayoutMeasurePolicy(style: EdgeLayoutStyle) = MeasurePolicy { measurables, constraints ->
    fun measurable(slot: EdgeLayoutSlot) = measurables.firstOrNull { it.layoutId == slot }

    val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
    val leading = measurable(EdgeLayoutSlot.Leading)?.measure(looseConstraints)
    val trailing = measurable(EdgeLayoutSlot.Trailing)?.measure(looseConstraints)
    val top = measurable(EdgeLayoutSlot.Top)?.measure(looseConstraints)
    val bottom = measurable(EdgeLayoutSlot.Bottom)?.measure(looseConstraints)

    val leadingSpace = leading?.let { it.width + style.leading.spacing.roundToPx() } ?: 0
    val trailingSpace = trailing?.let { it.width + style.trailing.spacing.roundToPx() } ?: 0
    val topSpace = top?.let { it.height + style.top.spacing.roundToPx() } ?: 0
    val bottomSpace = bottom?.let { it.height + style.bottom.spacing.roundToPx() } ?: 0
    val horizontalSpace = leadingSpace + trailingSpace
    val verticalSpace = topSpace + bottomSpace

    val content = measurables.first { it.layoutId == EdgeLayoutSlot.Content }
        .measure(constraints.offset(horizontal = -horizontalSpace, vertical = -verticalSpace))

    val rowWidth = horizontalSpace + content.width
    val width = maxOf(rowWidth, top?.width ?: 0, bottom?.width ?: 0)
        .coerceIn(constraints.minWidth, constraints.maxWidth)
    val rowContentHeight = maxOf(content.height, leading?.height ?: 0, trailing?.height ?: 0)
    val height = (verticalSpace + rowContentHeight).coerceIn(constraints.minHeight, constraints.maxHeight)
    val rowHeight = (height - verticalSpace).coerceAtLeast(0)

    layout(width, height) {
        content.placeRelative(
            x = leadingSpace,
            y =
            topSpace + EdgeAlignment.Center.offset(space = rowHeight, size = content.height),
        )
        leading?.placeRelative(
            x = 0,
            y = topSpace + style.leading.alignment.offset(space = rowHeight, size = leading.height),
        )
        trailing?.placeRelative(
            x = width - trailing.width,
            y = topSpace + style.trailing.alignment.offset(space = rowHeight, size = trailing.height),
        )
        top?.placeRelative(x = style.top.alignment.offset(space = width, size = top.width), y = 0)
        bottom?.placeRelative(
            x = style.bottom.alignment.offset(space = width, size = bottom.width),
            y = height - bottom.height,
        )
    }
}

// Rounds the way Compose's Alignment.CenterVertically / CenterHorizontally do, so centering matches Row and Column.
private fun EdgeAlignment.offset(
    space: Int,
    size: Int,
): Int = when (this) {
    EdgeAlignment.Start -> 0
    EdgeAlignment.Center -> ((space - size) / 2f).roundToInt()
    EdgeAlignment.End -> space - size
}

@Preview
@Composable
private fun EdgeLayoutPreview() {
    Surface {
        EdgeLayout(
            style = EdgeLayoutStyle(
                leading = EdgeSlotStyle(spacing = 8.dp),
                trailing = EdgeSlotStyle(alignment = EdgeAlignment.End, spacing = 8.dp),
                top = EdgeSlotStyle(spacing = 4.dp),
                bottom = EdgeSlotStyle(alignment = EdgeAlignment.End, spacing = 4.dp),
            ),
            leading = { Text("Leading") },
            trailing = { Text("Trailing") },
            top = { Text("Top") },
            bottom = { Text("Bottom") },
            modifier = Modifier.padding(8.dp),
        ) {
            Box(modifier = Modifier.size(96.dp).border(width = 1.dp, color = Color.Gray))
        }
    }
}
