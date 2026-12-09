package com.embarrasdf.palette.components.demo.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun EdgeLayoutDemo(
    modifier: Modifier = Modifier,
    state: EdgeLayoutDemoState = rememberEdgeLayoutDemoState(),
    control: EdgeLayoutDemoControl = rememberEdgeLayoutDemoControl(state = state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        EdgeLayoutDemo(
            state = state,
            control = control,
            modifier = Modifier
                .align(Alignment.Center),
        )
    }
}

@Composable
fun DemoScope.EdgeLayoutDemo(
    modifier: Modifier = Modifier,
    state: EdgeLayoutDemoState = rememberEdgeLayoutDemoState(),
    control: EdgeLayoutDemoControl = rememberEdgeLayoutDemoControl(state = state),
) {
    SideEffect(maxWidth) {
        control.onSizeChanged(maxWidth)
    }

    val textStyle = PaletteTheme.component.core.text.bodyMedium.copy(color = PaletteTheme.semantic.color.onSurface)
    val outline = PaletteTheme.semantic.color.outline
    val padding = PaletteTheme.semantic.dimension.spacing.small
    val slot: (Edge) -> (@Composable () -> Unit)? = { edge ->
        if (state.slot(edge).shown) {
            {
                Text(
                    text = edge.name,
                    style = textStyle,
                    modifier = Modifier
                        .border(width = 1.dp, color = outline)
                        .padding(padding),
                )
            }
        } else {
            null
        }
    }

    EdgeLayout(
        style = state.style,
        leading = slot(Edge.Leading),
        trailing = slot(Edge.Trailing),
        top = slot(Edge.Top),
        bottom = slot(Edge.Bottom),
        modifier = modifier
            .width(state.width)
            .border(width = 1.dp, color = outline),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(EdgeLayoutDemoContentSize)
                .border(width = 1.dp, color = PaletteTheme.semantic.color.primary),
        ) {
            Text(text = "Content", style = textStyle)
        }
    }
}

private val EdgeLayoutDemoContentSize = 96.dp

@Stable
class EdgeSlotDemoState(
    shownInitial: Boolean = true,
    alignmentInitial: EdgeAlignment = EdgeAlignment.Center,
    spacingInitial: Dp = 8.dp,
) {
    var shown by mutableStateOf(shownInitial)
        internal set
    var alignment by mutableStateOf(alignmentInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set

    val slotStyle: EdgeSlotStyle
        get() = EdgeSlotStyle(alignment = alignment, spacing = spacing)
}

@Composable
fun rememberEdgeLayoutDemoState(): EdgeLayoutDemoState = remember { EdgeLayoutDemoState() }

@Stable
class EdgeLayoutDemoState(
    maxWidthInitial: Dp = 0.dp,
    widthInitial: Dp = 320.dp,
) {
    val leading = EdgeSlotDemoState()
    val trailing = EdgeSlotDemoState()
    val top = EdgeSlotDemoState(alignmentInitial = EdgeAlignment.Start)
    val bottom = EdgeSlotDemoState(alignmentInitial = EdgeAlignment.Start)

    var maxWidth by mutableStateOf(maxWidthInitial)
        internal set
    var width by mutableStateOf(widthInitial)
        internal set

    val style: EdgeLayoutStyle
        get() = EdgeLayoutStyle(
            leading = leading.slotStyle,
            trailing = trailing.slotStyle,
            top = top.slotStyle,
            bottom = bottom.slotStyle,
        )

    fun slot(edge: Edge): EdgeSlotDemoState = when (edge) {
        Edge.Leading -> leading
        Edge.Trailing -> trailing
        Edge.Top -> top
        Edge.Bottom -> bottom
    }
}

@Composable
fun rememberEdgeLayoutDemoControl(state: EdgeLayoutDemoState = rememberEdgeLayoutDemoState()) =
    remember(state) { EdgeLayoutDemoControl(state) }

@Stable
class EdgeLayoutDemoControl(
    val state: EdgeLayoutDemoState,
) {
    val widthControl = Control.Slider(
        name = "Width",
        value = { state.width.value },
        onValueChange = { state.width = it.dp },
        valueRange = { 0f..state.maxWidth.value },
    )

    val slotControls = Edge.entries.map { edge ->
        val slot = state.slot(edge)
        Control.ControlColumn(
            name = edge.name,
            indent = true,
            expandedInitial = edge == Edge.Leading,
            controls = {
                persistentListOf(
                    Control.Toggle(
                        name = "Shown",
                        value = { slot.shown },
                        onValueChange = { slot.shown = it },
                    ),
                    enumControl(
                        name = "Alignment",
                        values = { EdgeAlignment.entries },
                        selectedValue = { slot.alignment },
                        onValueChange = { slot.alignment = it },
                    ),
                    Control.Slider(
                        name = "Spacing",
                        value = { slot.spacing.value },
                        onValueChange = { slot.spacing = it.dp },
                        valueRange = { 0f..MaxSpacing },
                    ),
                )
            },
        )
    }

    val controls = (listOf<Control>(widthControl) + slotControls).toPersistentList()

    fun onSizeChanged(width: Dp) {
        state.maxWidth = width
        if (state.width > width) {
            state.width = width
        }
    }

    private companion object {
        const val MaxSpacing = 32f
    }
}

@Preview
@Composable
private fun EdgeLayoutDemoPreview() {
    PaletteTheme {
        EdgeLayoutDemo()
    }
}
