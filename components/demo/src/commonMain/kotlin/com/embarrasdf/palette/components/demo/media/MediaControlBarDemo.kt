package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.media.MediaControlBar
import com.embarrasdf.palette.components.media.model.Artist
import com.embarrasdf.palette.components.media.model.MediaItem
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

internal val DemoMediaItem = MediaItem(
    artworkThumbnailUrl = null,
    artworkLargeUrl = null,
    title = "Title",
    artists = listOf(Artist("Artist 1"), Artist("Artist 2")),
)

@Composable
fun MediaControlBarDemo(
    modifier: Modifier = Modifier,
    state: MediaControlBarDemoState = rememberMediaControlBarDemoState(),
    control: MediaControlBarDemoControl = rememberMediaControlBarDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        MediaControlBarDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.MediaControlBarDemo(
    modifier: Modifier = Modifier,
    state: MediaControlBarDemoState = rememberMediaControlBarDemoState(),
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        MediaControlBar(
            mediaItem = DemoMediaItem,
            isPlaying = state.isPlaying,
            onPlayPauseClick = { state.isPlaying = !state.isPlaying },
            enabled = state.enabled,
            progress = { state.progress },
            style = PaletteTheme.component.media.mediaControlBar.copy(contentPadding = state.contentPadding),
            expandedContentSize = DpSize(width = maxWidth, height = maxHeight / 2f),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun rememberMediaControlBarDemoState(
    contentPaddingInitial: PaddingValues = PaletteTheme.component.media.mediaControlBar.contentPadding,
): MediaControlBarDemoState = rememberSaveable(saver = MediaControlBarDemoStateSaver) {
    MediaControlBarDemoState(contentPaddingInitial = contentPaddingInitial)
}

@Stable
class MediaControlBarDemoState(
    progressInitial: Float = 0f,
    isPlayingInitial: Boolean = false,
    enabledInitial: Boolean = true,
    contentPaddingInitial: PaddingValues = PaddingValues(),
) {
    var progress by mutableFloatStateOf(progressInitial)
        internal set
    var isPlaying by mutableStateOf(isPlayingInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val ProgressKey = "progress"
private const val IsPlayingKey = "isPlaying"
private const val EnabledKey = "enabled"
private const val ContentPaddingKey = "contentPadding"

val MediaControlBarDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ProgressKey to value.progress,
            IsPlayingKey to value.isPlaying,
            EnabledKey to value.enabled,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
        )
    },
    restore = { map ->
        MediaControlBarDemoState(
            progressInitial = map[ProgressKey] as Float,
            isPlayingInitial = map[IsPlayingKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
        )
    },
)

@Composable
fun rememberMediaControlBarDemoControl(
    state: MediaControlBarDemoState = rememberMediaControlBarDemoState(),
): MediaControlBarDemoControl = remember(state) { MediaControlBarDemoControl(state) }

/** A parent that drives the bar's progress, or has no enabled state for it, leaves out that control. */
@Stable
class MediaControlBarDemoControl(
    val state: MediaControlBarDemoState,
    includeProgressControl: Boolean = true,
    includeEnabledControl: Boolean = true,
) {
    val progressControl = Control.Slider(
        name = "Progress",
        value = { state.progress },
        onValueChange = { state.progress = it },
    )

    val playingControl = Control.Toggle(
        name = "Playing",
        value = { state.isPlaying },
        onValueChange = { state.isPlaying = it },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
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
        controls = { persistentListOf(contentPaddingControl) },
    )

    val controls: PersistentList<Control> = buildList {
        if (includeProgressControl) {
            add(progressControl)
        }
        add(playingControl)
        if (includeEnabledControl) {
            add(enabledControl)
        }
        add(styleControls)
    }.toPersistentList()
}

@Preview
@Composable
private fun MediaControlBarDemoPreview() {
    PaletteTheme {
        MediaControlBarDemo()
    }
}
