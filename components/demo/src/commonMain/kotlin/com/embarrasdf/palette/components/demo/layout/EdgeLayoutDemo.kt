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
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.components.layout.EdgePlacement
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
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
        if (state.edgeContentState.isShown(edge)) {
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
        style = state.edgeLayoutStyleDemoState.edgeLayoutStyle,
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

@Composable
fun rememberEdgeLayoutDemoState(
    styleInitial: EdgeLayoutStyle = PaletteTheme.component.layout.edgeLayout,
): EdgeLayoutDemoState = rememberThemedSaveable(saver = EdgeLayoutDemoStateSaver) {
    EdgeLayoutDemoState(edgeLayoutStyleDemoState = EdgeLayoutStyleDemoState(styleInitial = styleInitial))
}

@Stable
class EdgeLayoutDemoState(
    maxWidthInitial: Dp = 0.dp,
    widthInitial: Dp = 320.dp,
    val edgeContentState: EdgeContentDemoState = EdgeContentDemoState(),
    val edgeLayoutStyleDemoState: EdgeLayoutStyleDemoState = EdgeLayoutStyleDemoState(),
) {
    var maxWidth by mutableStateOf(maxWidthInitial)
        internal set
    var width by mutableStateOf(widthInitial)
        internal set
}

private const val MaxWidthKey = "maxWidth"
private const val WidthKey = "width"
private const val EdgeContentStateKey = "edgeContentState"
private const val EdgeLayoutStyleDemoStateKey = "edgeLayoutStyleDemoState"

val EdgeLayoutDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            MaxWidthKey to value.maxWidth.value,
            WidthKey to value.width.value,
            EdgeContentStateKey to save(
                value = value.edgeContentState,
                saver = EdgeContentDemoStateSaver,
                scope = this,
            ),
            EdgeLayoutStyleDemoStateKey to save(
                value = value.edgeLayoutStyleDemoState,
                saver = EdgeLayoutStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        EdgeLayoutDemoState(
            maxWidthInitial = (map[MaxWidthKey] as Float).dp,
            widthInitial = (map[WidthKey] as Float).dp,
            edgeContentState = map.requireRestore(key = EdgeContentStateKey, saver = EdgeContentDemoStateSaver),
            edgeLayoutStyleDemoState = map.requireRestore(
                key = EdgeLayoutStyleDemoStateKey,
                saver = EdgeLayoutStyleDemoStateSaver,
            ),
        )
    },
)

/** The slot style of each edge of an [EdgeLayoutStyle]. Reusable by demos of components that lay out edge content. */
@Stable
class EdgeLayoutStyleDemoState(
    val leading: EdgeSlotDemoState = EdgeSlotDemoState(),
    val trailing: EdgeSlotDemoState = EdgeSlotDemoState(),
    val top: EdgeSlotDemoState = EdgeSlotDemoState(),
    val bottom: EdgeSlotDemoState = EdgeSlotDemoState(),
) {
    val edgeLayoutStyle: EdgeLayoutStyle
        get() = EdgeLayoutStyle(
            leading = leading.slotStyle,
            trailing = trailing.slotStyle,
            top = top.slotStyle,
            bottom = bottom.slotStyle,
        )

    constructor(
        styleInitial: EdgeLayoutStyle,
    ) : this(
        leading = EdgeSlotDemoState(styleInitial.leading),
        trailing = EdgeSlotDemoState(styleInitial.trailing),
        top = EdgeSlotDemoState(styleInitial.top),
        bottom = EdgeSlotDemoState(styleInitial.bottom),
    )

    fun slot(edge: Edge): EdgeSlotDemoState = when (edge) {
        Edge.Leading -> leading
        Edge.Trailing -> trailing
        Edge.Top -> top
        Edge.Bottom -> bottom
    }
}

private const val LeadingKey = "leading"
private const val TrailingKey = "trailing"
private const val TopKey = "top"
private const val BottomKey = "bottom"

val EdgeLayoutStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            LeadingKey to save(value = value.leading, saver = EdgeSlotDemoStateSaver, scope = this),
            TrailingKey to save(value = value.trailing, saver = EdgeSlotDemoStateSaver, scope = this),
            TopKey to save(value = value.top, saver = EdgeSlotDemoStateSaver, scope = this),
            BottomKey to save(value = value.bottom, saver = EdgeSlotDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        EdgeLayoutStyleDemoState(
            leading = map.requireRestore(key = LeadingKey, saver = EdgeSlotDemoStateSaver),
            trailing = map.requireRestore(key = TrailingKey, saver = EdgeSlotDemoStateSaver),
            top = map.requireRestore(key = TopKey, saver = EdgeSlotDemoStateSaver),
            bottom = map.requireRestore(key = BottomKey, saver = EdgeSlotDemoStateSaver),
        )
    },
)

/** Which edges show content. Reusable by demos of components that take edge content. */
@Stable
class EdgeContentDemoState(
    shownEdgesInitial: Set<Edge> = Edge.entries.toSet(),
) {
    var shownEdges by mutableStateOf(shownEdgesInitial)
        internal set

    fun isShown(edge: Edge): Boolean = edge in shownEdges

    internal fun setShown(
        edge: Edge,
        shown: Boolean,
    ) {
        shownEdges = if (shown) shownEdges + edge else shownEdges - edge
    }
}

private const val ShownEdgesKey = "shownEdges"

val EdgeContentDemoStateSaver = mapSaverSafe(
    save = { value -> mapOf(ShownEdgesKey to value.shownEdges.map { it.name }) },
    restore = { map ->
        EdgeContentDemoState(
            shownEdgesInitial = (map[ShownEdgesKey] as List<*>).map { Edge.valueOf(it as String) }.toSet(),
        )
    },
)

/** The style of one of an `EdgeLayout`'s edge slots. Reusable by demos of components that place edge content. */
@Stable
class EdgeSlotDemoState(
    alignmentInitial: EdgeAlignment = EdgeAlignment.Center,
    spacingInitial: Dp = 8.dp,
) {
    var alignment by mutableStateOf(alignmentInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set

    val slotStyle: EdgeSlotStyle
        get() = EdgeSlotStyle(alignment = alignment, spacing = spacing)

    constructor(
        styleInitial: EdgeSlotStyle,
    ) : this(
        alignmentInitial = styleInitial.alignment,
        spacingInitial = styleInitial.spacing,
    )
}

private const val AlignmentKey = "alignment"
private const val SpacingKey = "spacing"

val EdgeSlotDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            AlignmentKey to value.alignment.name,
            SpacingKey to value.spacing.value,
        )
    },
    restore = { map ->
        EdgeSlotDemoState(
            alignmentInitial = EdgeAlignment.valueOf(map[AlignmentKey] as String),
            spacingInitial = (map[SpacingKey] as Float).dp,
        )
    },
)

/** Content placed on one edge with an [EdgeSlotDemoState], as an [EdgePlacement]. */
@Stable
class EdgePlacementDemoState(
    edgeInitial: Edge = Edge.Trailing,
    val slot: EdgeSlotDemoState = EdgeSlotDemoState(),
) {
    var edge by mutableStateOf(edgeInitial)
        internal set

    val placement: EdgePlacement
        get() = EdgePlacement(edge = edge, slotStyle = slot.slotStyle)

    constructor(
        placementInitial: EdgePlacement,
    ) : this(
        edgeInitial = placementInitial.edge,
        slot = EdgeSlotDemoState(placementInitial.slotStyle),
    )
}

private const val EdgeKey = "edge"
private const val SlotKey = "slot"

val EdgePlacementDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EdgeKey to value.edge.name,
            SlotKey to save(value = value.slot, saver = EdgeSlotDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        EdgePlacementDemoState(
            edgeInitial = Edge.valueOf(map[EdgeKey] as String),
            slot = map.requireRestore(key = SlotKey, saver = EdgeSlotDemoStateSaver),
        )
    },
)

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

    val edgeLayoutStyleDemoControl = EdgeLayoutStyleDemoControl(
        state = state.edgeLayoutStyleDemoState,
        edgeContentState = state.edgeContentState,
        expandedEdgeInitial = Edge.Leading,
    )

    val controls = (listOf<Control>(widthControl) + edgeLayoutStyleDemoControl.controls).toPersistentList()

    fun onSizeChanged(width: Dp) {
        state.maxWidth = width
        if (state.width > width) {
            state.width = width
        }
    }
}

/** A column per edge of an [EdgeLayoutStyleDemoState], each with a toggle for whether that edge shows content. */
@Stable
class EdgeLayoutStyleDemoControl(
    val state: EdgeLayoutStyleDemoState,
    edgeContentState: EdgeContentDemoState,
    expandedEdgeInitial: Edge? = null,
) {
    val edgeContentControl = EdgeContentDemoControl(edgeContentState)

    val controls: PersistentList<Control> = Edge.entries.map { edge ->
        val slotControl = EdgeSlotDemoControl(state.slot(edge))
        Control.ControlColumn(
            name = edge.name,
            indent = true,
            expandedInitial = edge == expandedEdgeInitial,
            controls = {
                buildList {
                    add(edgeContentControl.shownControl(edge = edge, name = "Shown"))
                    addAll(slotControl.controls)
                }.toPersistentList()
            },
        )
    }.toPersistentList()
}

/** A show/hide toggle per edge for an [EdgeContentDemoState]. */
@Stable
class EdgeContentDemoControl(
    val state: EdgeContentDemoState,
) {
    val controls: PersistentList<Control> = Edge.entries.map { shownControl(it) }.toPersistentList()

    fun shownControl(
        edge: Edge,
        name: String = edge.name,
    ): Control = Control.Toggle(
        name = name,
        value = { state.isShown(edge) },
        onValueChange = { state.setShown(edge = edge, shown = it) },
    )
}

/** Controls for an [EdgeSlotDemoState]: its alignment along the edge and its spacing from the content. */
@Stable
class EdgeSlotDemoControl(
    val state: EdgeSlotDemoState,
) {
    val alignmentControl = enumControl(
        name = "Alignment",
        values = { EdgeAlignment.entries },
        selectedValue = { state.alignment },
        onValueChange = { state.alignment = it },
    )

    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..MaxSpacing },
    )

    val controls: PersistentList<Control> = persistentListOf(alignmentControl, spacingControl)

    private companion object {
        const val MaxSpacing = 32f
    }
}

/** Controls for an [EdgePlacementDemoState]: which edge, plus the [EdgeSlotDemoControl] controls. */
@Stable
class EdgePlacementDemoControl(
    val state: EdgePlacementDemoState,
) {
    val edgeControl = enumControl(
        name = "Edge",
        values = { Edge.entries },
        selectedValue = { state.edge },
        onValueChange = { state.edge = it },
    )

    val slotControl = EdgeSlotDemoControl(state.slot)

    val controls: PersistentList<Control> = (listOf<Control>(edgeControl) + slotControl.controls).toPersistentList()
}

@Preview
@Composable
private fun EdgeLayoutDemoPreview() {
    PaletteTheme {
        EdgeLayoutDemo()
    }
}
