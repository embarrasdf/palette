package com.embarrasdf.palette.components.demo.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.PeekSheet
import com.embarrasdf.palette.components.layout.PeekSheetAnchor
import com.embarrasdf.palette.components.layout.PeekSheetState
import com.embarrasdf.palette.components.layout.PeekSheetStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PeekSheetDemo(
    modifier: Modifier = Modifier,
    state: PeekSheetDemoState = rememberPeekSheetDemoState(),
    control: PeekSheetDemoControl = rememberPeekSheetDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        PeekSheetDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.PeekSheetDemo(
    modifier: Modifier = Modifier,
    state: PeekSheetDemoState = rememberPeekSheetDemoState(),
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = state.peekSheetState
    PeekSheet(
        peekHeight = state.peekHeight,
        style = PeekSheetStyle(contentPadding = state.contentPadding),
        state = sheetState,
        bar = { progress ->
            Surface(
                onClick = {
                    coroutineScope.launch {
                        if (sheetState.isExpanded) sheetState.peek() else sheetState.expand()
                    }
                },
                style = PaletteTheme.component.core.surface.container,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(state.peekHeight),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Expanded ${(progress() * 100).roundToInt()}%",
                        style = PaletteTheme.component.core.text.labelLarge,
                    )
                }
            }
        },
        // The peeking sheet extends past the bottom of the demo.
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .navigationBarsPadding(),
    ) {
        Surface(
            style = PaletteTheme.component.core.surface.container,
            modifier = Modifier
                .fillMaxWidth()
                .height(state.contentHeight),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "Content", style = PaletteTheme.component.core.text.bodyMedium)
            }
        }
    }
}

@Composable
fun rememberPeekSheetDemoState(
    styleInitial: PeekSheetStyle = PaletteTheme.component.layout.peekSheet,
): PeekSheetDemoState = rememberThemedSaveable(saver = PeekSheetDemoStateSaver) {
    PeekSheetDemoState(
        contentPaddingInitial = styleInitial.contentPadding,
    )
}

@Stable
class PeekSheetDemoState(
    peekHeightInitial: Dp = 64.dp,
    contentHeightInitial: Dp = 240.dp,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    val peekSheetState: PeekSheetState = PeekSheetState(initialValue = PeekSheetAnchor.Peek),
) {
    var peekHeight by mutableStateOf(peekHeightInitial)
        internal set
    var contentHeight by mutableStateOf(contentHeightInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val PeekHeightKey = "peekHeight"
private const val ContentHeightKey = "contentHeight"
private const val ContentPaddingKey = "contentPadding"
private const val PeekSheetStateKey = "peekSheetState"

val PeekSheetDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            PeekHeightKey to value.peekHeight.value,
            ContentHeightKey to value.contentHeight.value,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            PeekSheetStateKey to save(
                value = value.peekSheetState,
                saver = PeekSheetState.Saver(),
                scope = this,
            ),
        )
    },
    restore = { map ->
        PeekSheetDemoState(
            peekHeightInitial = (map[PeekHeightKey] as Float).dp,
            contentHeightInitial = (map[ContentHeightKey] as Float).dp,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            peekSheetState = map.requireRestore(key = PeekSheetStateKey, saver = PeekSheetState.Saver()),
        )
    },
)

@Composable
fun rememberPeekSheetDemoControl(state: PeekSheetDemoState = rememberPeekSheetDemoState()): PeekSheetDemoControl =
    remember(state) { PeekSheetDemoControl(state) }

@Stable
class PeekSheetDemoControl(
    val state: PeekSheetDemoState,
) {
    val peekHeightControl = Control.Slider(
        name = "Peek height",
        value = { state.peekHeight.value },
        onValueChange = { state.peekHeight = it.dp },
        valueRange = { 16f..200f },
    )

    val contentHeightControl = Control.Slider(
        name = "Content height",
        value = { state.contentHeight.value },
        onValueChange = { state.contentHeight = it.dp },
        valueRange = { 0f..400f },
    )

    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        peekHeightControl,
        contentHeightControl,
        styleControls,
    )
}

@Preview
@Composable
private fun PeekSheetDemoPreview() {
    PaletteTheme {
        PeekSheetDemo()
    }
}
