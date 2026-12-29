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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoControl
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoState
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.media.MediaControlBar
import com.embarrasdf.palette.components.media.MediaControlBarStyle
import com.embarrasdf.palette.components.media.model.Artist
import com.embarrasdf.palette.components.media.model.MediaItem
import com.embarrasdf.palette.components.util.DpSizeSaver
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
            style = state.mediaControlBarStyle(PaletteTheme.component.media.mediaControlBar),
            expandedContentSize = DpSize(width = maxWidth, height = maxHeight / 2f),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun rememberMediaControlBarDemoState(
    styleInitial: MediaControlBarStyle = PaletteTheme.component.media.mediaControlBar,
): MediaControlBarDemoState = rememberThemedSaveable(saver = MediaControlBarDemoStateSaver) {
    MediaControlBarDemoState(styleInitial)
}

@Stable
class MediaControlBarDemoState(
    progressInitial: Float = 0f,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    contentSpacingInitial: Dp = 8.dp,
    playPauseButtonSizeInitial: Dp = 52.dp,
    minContentSizeInitial: DpSize = DpSize(width = 64.dp, height = 64.dp),
    maxContentSizeInitial: DpSize = DpSize(width = Dp.Infinity, height = Dp.Infinity),
    val surfaceStyleDemoState: SurfaceStyleDemoState = SurfaceStyleDemoState(),
    val titleStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
    val artistStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
    val mediaItemArtworkDemoState: MediaItemArtworkDemoState = MediaItemArtworkDemoState(),
    val playPauseButtonDemoState: PlayPauseButtonDemoState = PlayPauseButtonDemoState(),
) {
    var progress by mutableFloatStateOf(progressInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var contentSpacing by mutableStateOf(contentSpacingInitial)
        internal set
    var playPauseButtonSize by mutableStateOf(playPauseButtonSizeInitial)
        internal set
    var minContentSize by mutableStateOf(minContentSizeInitial)
        internal set
    var maxContentSize by mutableStateOf(maxContentSizeInitial)
        internal set

    var isPlaying: Boolean
        get() = playPauseButtonDemoState.isPlaying
        internal set(value) {
            playPauseButtonDemoState.isPlaying = value
        }
    var enabled: Boolean
        get() = playPauseButtonDemoState.enabled
        internal set(value) {
            playPauseButtonDemoState.enabled = value
        }

    constructor(
        styleInitial: MediaControlBarStyle,
    ) : this(
        contentPaddingInitial = styleInitial.contentPadding,
        contentSpacingInitial = styleInitial.contentSpacing,
        playPauseButtonSizeInitial = styleInitial.playPauseButtonSize,
        minContentSizeInitial = styleInitial.minContentSize,
        maxContentSizeInitial = styleInitial.maxContentSize,
        surfaceStyleDemoState = SurfaceStyleDemoState(surfaceStyleInitial = styleInitial.surfaceStyle),
        titleStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.titleStyle),
        artistStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.artistStyle),
        mediaItemArtworkDemoState = MediaItemArtworkDemoState(styleInitial = styleInitial.artworkStyle),
        playPauseButtonDemoState = PlayPauseButtonDemoState(styleInitial.playPauseButtonStyle),
    )

    /** [style] with the values edited in this demo. */
    fun mediaControlBarStyle(style: MediaControlBarStyle): MediaControlBarStyle = style.copy(
        titleStyle = titleStyleDemoState.textStyle,
        artistStyle = artistStyleDemoState.textStyle,
        contentSpacing = contentSpacing,
        playPauseButtonSize = playPauseButtonSize,
        contentPadding = contentPadding,
        minContentSize = minContentSize,
        maxContentSize = maxContentSize,
        artworkStyle = mediaItemArtworkDemoState.mediaItemArtworkStyle,
        playPauseButtonStyle = playPauseButtonDemoState.playPauseButtonStyle(style.playPauseButtonStyle),
        surfaceStyle = surfaceStyleDemoState.surfaceStyle(indication = style.surfaceStyle.indication),
    )
}

private const val ProgressKey = "progress"
private const val ContentPaddingKey = "contentPadding"
private const val ContentSpacingKey = "contentSpacing"
private const val PlayPauseButtonSizeKey = "playPauseButtonSize"
private const val MinContentSizeKey = "minContentSize"
private const val MaxContentSizeKey = "maxContentSize"
private const val SurfaceStyleDemoStateKey = "surfaceStyleDemoState"
private const val TitleStyleDemoStateKey = "titleStyleDemoState"
private const val ArtistStyleDemoStateKey = "artistStyleDemoState"
private const val MediaItemArtworkDemoStateKey = "mediaItemArtworkDemoState"
private const val PlayPauseButtonDemoStateKey = "playPauseButtonDemoState"

val MediaControlBarDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ProgressKey to value.progress,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            ContentSpacingKey to value.contentSpacing.value,
            PlayPauseButtonSizeKey to value.playPauseButtonSize.value,
            MinContentSizeKey to save(value = value.minContentSize, saver = DpSizeSaver, scope = this),
            MaxContentSizeKey to save(value = value.maxContentSize, saver = DpSizeSaver, scope = this),
            SurfaceStyleDemoStateKey to save(
                value = value.surfaceStyleDemoState,
                saver = SurfaceStyleDemoStateSaver,
                scope = this,
            ),
            TitleStyleDemoStateKey to save(
                value = value.titleStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
            ArtistStyleDemoStateKey to save(
                value = value.artistStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
            MediaItemArtworkDemoStateKey to save(
                value = value.mediaItemArtworkDemoState,
                saver = MediaItemArtworkDemoStateSaver,
                scope = this,
            ),
            PlayPauseButtonDemoStateKey to save(
                value = value.playPauseButtonDemoState,
                saver = PlayPauseButtonDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        MediaControlBarDemoState(
            progressInitial = map[ProgressKey] as Float,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            contentSpacingInitial = (map[ContentSpacingKey] as Float).dp,
            playPauseButtonSizeInitial = (map[PlayPauseButtonSizeKey] as Float).dp,
            minContentSizeInitial = map.requireRestore(key = MinContentSizeKey, saver = DpSizeSaver),
            maxContentSizeInitial = map.requireRestore(key = MaxContentSizeKey, saver = DpSizeSaver),
            surfaceStyleDemoState = map.requireRestore(
                key = SurfaceStyleDemoStateKey,
                saver = SurfaceStyleDemoStateSaver,
            ),
            titleStyleDemoState = map.requireRestore(key = TitleStyleDemoStateKey, saver = TextStyleDemoStateSaver),
            artistStyleDemoState = map.requireRestore(key = ArtistStyleDemoStateKey, saver = TextStyleDemoStateSaver),
            mediaItemArtworkDemoState = map.requireRestore(
                key = MediaItemArtworkDemoStateKey,
                saver = MediaItemArtworkDemoStateSaver,
            ),
            playPauseButtonDemoState = map.requireRestore(
                key = PlayPauseButtonDemoStateKey,
                saver = PlayPauseButtonDemoStateSaver,
            ),
        )
    },
)

private const val MaxContentSizeSliderMax = 1000f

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

    val contentSpacingControl = Control.Slider(
        name = "Content spacing",
        value = { state.contentSpacing.value },
        onValueChange = { state.contentSpacing = it.dp },
        valueRange = { 0f..24f },
    )

    val playPauseButtonSizeControl = Control.Slider(
        name = "Play button size",
        value = { state.playPauseButtonSize.value },
        onValueChange = { state.playPauseButtonSize = it.dp },
        valueRange = { 48f..128f },
    )

    val minContentWidthControl = Control.Slider(
        name = "Min content width",
        value = { state.minContentSize.width.value },
        onValueChange = { state.minContentSize = state.minContentSize.copy(width = it.dp) },
        valueRange = { 16f..128f },
    )

    val minContentHeightControl = Control.Slider(
        name = "Min content height",
        value = { state.minContentSize.height.value },
        onValueChange = { state.minContentSize = state.minContentSize.copy(height = it.dp) },
        valueRange = { 16f..128f },
    )

    val maxContentWidthControl = maxContentSizeControl(
        name = "Max content width",
        value = { state.maxContentSize.width },
        onValueChange = { state.maxContentSize = state.maxContentSize.copy(width = it) },
    )

    val maxContentHeightControl = maxContentSizeControl(
        name = "Max content height",
        value = { state.maxContentSize.height },
        onValueChange = { state.maxContentSize = state.maxContentSize.copy(height = it) },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
                contentSpacingControl,
                playPauseButtonSizeControl,
                minContentWidthControl,
                minContentHeightControl,
                maxContentWidthControl,
                maxContentHeightControl,
            )
        },
    )

    val surfaceStyleDemoControl = SurfaceStyleDemoControl(
        state = state.surfaceStyleDemoState,
        includeDisabledControls = includeEnabledControl,
    )

    val surfaceStyleDemoControls = Control.ControlColumn(
        name = "Surface",
        indent = true,
        controls = { surfaceStyleDemoControl.controls },
    )

    val titleStyleDemoControl = TextStyleDemoControl(state = state.titleStyleDemoState)

    val titleStyleDemoControls = Control.ControlColumn(
        name = "Title style",
        indent = true,
        controls = { titleStyleDemoControl.controls },
    )

    val artistStyleDemoControl = TextStyleDemoControl(state = state.artistStyleDemoState)

    val artistStyleDemoControls = Control.ControlColumn(
        name = "Artist style",
        indent = true,
        controls = { artistStyleDemoControl.controls },
    )

    val mediaItemArtworkDemoControl = MediaItemArtworkDemoControl(
        state = state.mediaItemArtworkDemoState,
        includeEnabledControls = false,
    )

    val mediaItemArtworkDemoControls = Control.ControlColumn(
        name = "Artwork",
        indent = true,
        controls = { mediaItemArtworkDemoControl.controls },
    )

    val playPauseButtonDemoControl = PlayPauseButtonDemoControl(
        state = state.playPauseButtonDemoState,
        includeStateControls = false,
        includeDisabledControls = includeEnabledControl,
    )

    val playPauseButtonDemoControls = Control.ControlColumn(
        name = "Play button",
        indent = true,
        controls = { playPauseButtonDemoControl.controls },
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
        add(surfaceStyleDemoControls)
        add(titleStyleDemoControls)
        add(artistStyleDemoControls)
        add(mediaItemArtworkDemoControls)
        add(playPauseButtonDemoControls)
    }.toPersistentList()

    // The end of the slider stands for no limit.
    private fun maxContentSizeControl(
        name: String,
        value: () -> Dp,
        onValueChange: (Dp) -> Unit,
    ) = Control.Slider(
        name = name,
        value = { value().value.coerceAtMost(MaxContentSizeSliderMax) },
        onValueChange = { onValueChange(if (it >= MaxContentSizeSliderMax) Dp.Infinity else it.dp) },
        valueRange = { 128f..MaxContentSizeSliderMax },
    )
}

@Preview
@Composable
private fun MediaControlBarDemoPreview() {
    PaletteTheme {
        MediaControlBarDemo()
    }
}
