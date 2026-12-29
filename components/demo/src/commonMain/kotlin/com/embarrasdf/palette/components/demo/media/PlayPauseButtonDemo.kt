package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.media.PlayPauseButton
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun PlayPauseButtonDemo(
    modifier: Modifier = Modifier,
    state: PlayPauseButtonDemoState = rememberPlayPauseButtonDemoState(),
    control: PlayPauseButtonDemoControl = rememberPlayPauseButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        PlayPauseButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.PlayPauseButtonDemo(
    modifier: Modifier = Modifier,
    state: PlayPauseButtonDemoState = rememberPlayPauseButtonDemoState(),
) {
    val style = PaletteTheme.component.media.playPauseButton
    PlayPauseButton(
        onClick = { state.isPlaying = !state.isPlaying },
        isPlaying = state.isPlaying,
        enabled = state.enabled,
        style = style.copy(buttonStyle = style.buttonStyle.copy(contentPadding = state.contentPadding)),
        modifier = modifier
            .size(52.dp)
            .align(Alignment.Center),
    )
}

@Composable
fun rememberPlayPauseButtonDemoState(
    contentPaddingInitial: PaddingValues = PaletteTheme.component.media.playPauseButton.buttonStyle.contentPadding,
): PlayPauseButtonDemoState = rememberSaveable(saver = PlayPauseButtonDemoStateSaver) {
    PlayPauseButtonDemoState(contentPaddingInitial = contentPaddingInitial)
}

@Stable
class PlayPauseButtonDemoState(
    isPlayingInitial: Boolean = false,
    enabledInitial: Boolean = true,
    contentPaddingInitial: PaddingValues = PaddingValues(),
) {
    var isPlaying by mutableStateOf(isPlayingInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val IsPlayingKey = "isPlaying"
private const val EnabledKey = "enabled"
private const val ContentPaddingKey = "contentPadding"

val PlayPauseButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            IsPlayingKey to value.isPlaying,
            EnabledKey to value.enabled,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
        )
    },
    restore = { map ->
        PlayPauseButtonDemoState(
            isPlayingInitial = map[IsPlayingKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
        )
    },
)

@Composable
fun rememberPlayPauseButtonDemoControl(
    state: PlayPauseButtonDemoState = rememberPlayPauseButtonDemoState(),
): PlayPauseButtonDemoControl = remember(state) { PlayPauseButtonDemoControl(state) }

@Stable
class PlayPauseButtonDemoControl(
    val state: PlayPauseButtonDemoState,
) {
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

    val controls = persistentListOf(
        playingControl,
        enabledControl,
        styleControls,
    )
}

@Preview
@Composable
private fun PlayPauseButtonDemoPreview() {
    PaletteTheme {
        PlayPauseButtonDemo()
    }
}
