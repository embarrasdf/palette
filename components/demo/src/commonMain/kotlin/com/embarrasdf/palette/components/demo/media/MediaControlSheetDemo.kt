package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.PeekSheetAnchor
import com.embarrasdf.palette.components.layout.PeekSheetState
import com.embarrasdf.palette.components.layout.PeekSheetStyle
import com.embarrasdf.palette.components.media.MediaControlSheet
import com.embarrasdf.palette.components.media.MediaControlSheetStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch

@Composable
fun MediaControlSheetDemo(
    modifier: Modifier = Modifier,
    state: MediaControlSheetDemoState = rememberMediaControlSheetDemoState(),
    control: MediaControlSheetDemoControl = rememberMediaControlSheetDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        MediaControlSheetDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.MediaControlSheetDemo(
    modifier: Modifier = Modifier,
    state: MediaControlSheetDemoState = rememberMediaControlSheetDemoState(),
) {
    val coroutineScope = rememberCoroutineScope()
    val style = PaletteTheme.component.media.mediaControlSheet
    val barState = state.mediaControlBarDemoState
    val sheetState = state.peekSheetState
    // In landscape the controls sit beside the sheet, so it reaches the bottom of the window.
    val bottomPadding = if (maxHeight < maxWidth) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else {
        0.dp
    }

    SheetValues(state = sheetState)
    MediaControlSheet(
        mediaItem = DemoMediaItem,
        isPlaying = barState.isPlaying,
        onPlayPauseClick = { barState.isPlaying = !barState.isPlaying },
        onControlBarClick = {
            coroutineScope.launch {
                if (sheetState.isExpanded) sheetState.peek() else sheetState.expand()
            }
        },
        state = sheetState,
        style = style.copy(
            controlBarStyle = barState.mediaControlBarStyle(style.controlBarStyle),
            peekSheetStyle = PeekSheetStyle(contentPadding = state.sheetContentPadding),
        ),
        expandedContentSize = DpSize(width = Dp.Infinity, height = maxHeight / 2f),
        modifier = modifier
            .padding(bottom = bottomPadding),
    ) {
        SheetValues(
            state = sheetState,
            modifier = Modifier
                .graphicsLayer { alpha = sheetState.partialToFullProgress },
        )
    }
}

@Composable
private fun SheetValues(
    state: PeekSheetState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize(),
    ) {
        Text(
            text = "Current value ${state.currentValue}",
            style = PaletteTheme.component.core.text.labelLarge,
        )
        Text(
            text = "Target value ${state.targetValue}",
            style = PaletteTheme.component.core.text.labelLarge,
        )
    }
}

@Composable
fun rememberMediaControlSheetDemoState(
    styleInitial: MediaControlSheetStyle = PaletteTheme.component.media.mediaControlSheet,
): MediaControlSheetDemoState = rememberThemedSaveable(saver = MediaControlSheetDemoStateSaver) {
    MediaControlSheetDemoState(
        sheetContentPaddingInitial = styleInitial.peekSheetStyle.contentPadding,
        mediaControlBarDemoState = MediaControlBarDemoState(styleInitial.controlBarStyle),
    )
}

@Stable
class MediaControlSheetDemoState(
    sheetContentPaddingInitial: PaddingValues = PaddingValues(),
    val mediaControlBarDemoState: MediaControlBarDemoState = MediaControlBarDemoState(),
    val peekSheetState: PeekSheetState = PeekSheetState(initialValue = PeekSheetAnchor.Peek),
) {
    var sheetContentPadding by mutableStateOf(sheetContentPaddingInitial)
        internal set
}

private const val SheetContentPaddingKey = "sheetContentPadding"
private const val MediaControlBarDemoStateKey = "mediaControlBarDemoState"
private const val PeekSheetStateKey = "peekSheetState"

val MediaControlSheetDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            SheetContentPaddingKey to save(value = value.sheetContentPadding, saver = PaddingValuesSaver, scope = this),
            MediaControlBarDemoStateKey to save(
                value = value.mediaControlBarDemoState,
                saver = MediaControlBarDemoStateSaver,
                scope = this,
            ),
            PeekSheetStateKey to save(value = value.peekSheetState, saver = PeekSheetState.Saver(), scope = this),
        )
    },
    restore = { map ->
        MediaControlSheetDemoState(
            sheetContentPaddingInitial = map.requireRestore(key = SheetContentPaddingKey, saver = PaddingValuesSaver),
            mediaControlBarDemoState = map.requireRestore(
                key = MediaControlBarDemoStateKey,
                saver = MediaControlBarDemoStateSaver,
            ),
            peekSheetState = map.requireRestore(key = PeekSheetStateKey, saver = PeekSheetState.Saver()),
        )
    },
)

@Composable
fun rememberMediaControlSheetDemoControl(
    state: MediaControlSheetDemoState = rememberMediaControlSheetDemoState(),
): MediaControlSheetDemoControl = remember(state) { MediaControlSheetDemoControl(state) }

@Stable
class MediaControlSheetDemoControl(
    val state: MediaControlSheetDemoState,
) {
    val sheetContentPaddingControl = paddingValuesControls(
        name = "Sheet content padding",
        value = { state.sheetContentPadding },
        onValueChange = { state.sheetContentPadding = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { persistentListOf(sheetContentPaddingControl) },
    )

    val mediaControlBarDemoControl = MediaControlBarDemoControl(
        state = state.mediaControlBarDemoState,
        includeProgressControl = false,
        includeEnabledControl = false,
    )

    val mediaControlBarDemoControls = Control.ControlColumn(
        name = "Media control bar",
        indent = true,
        expandedInitial = true,
        controls = { mediaControlBarDemoControl.controls },
    )

    val controls = persistentListOf<Control>(
        styleControls,
        mediaControlBarDemoControls,
    )
}

@Preview
@Composable
private fun MediaControlSheetDemoPreview() {
    PaletteTheme {
        MediaControlSheetDemo()
    }
}
