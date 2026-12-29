package com.embarrasdf.palette.components.demo.media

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
import com.embarrasdf.palette.components.media.MediaItemArtwork
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun MediaItemArtworkDemo(
    modifier: Modifier = Modifier,
    state: MediaItemArtworkDemoState = rememberMediaItemArtworkDemoState(),
    control: MediaItemArtworkDemoControl = rememberMediaItemArtworkDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        MediaItemArtworkDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.MediaItemArtworkDemo(
    modifier: Modifier = Modifier,
    state: MediaItemArtworkDemoState = rememberMediaItemArtworkDemoState(),
) {
    MediaItemArtwork(
        imageUrl = null,
        enabled = state.enabled,
        style = PaletteTheme.component.media.mediaItemArtwork,
        modifier = modifier
            .size(200.dp)
            .align(Alignment.Center),
    )
}

@Composable
fun rememberMediaItemArtworkDemoState(): MediaItemArtworkDemoState =
    rememberSaveable(saver = MediaItemArtworkDemoStateSaver) { MediaItemArtworkDemoState() }

@Stable
class MediaItemArtworkDemoState(
    enabledInitial: Boolean = true,
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
}

private const val EnabledKey = "enabled"

val MediaItemArtworkDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
        )
    },
    restore = { map ->
        MediaItemArtworkDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
        )
    },
)

@Composable
fun rememberMediaItemArtworkDemoControl(
    state: MediaItemArtworkDemoState = rememberMediaItemArtworkDemoState(),
): MediaItemArtworkDemoControl = remember(state) { MediaItemArtworkDemoControl(state) }

@Stable
class MediaItemArtworkDemoControl(
    val state: MediaItemArtworkDemoState,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val controls = persistentListOf<Control>(
        enabledControl,
    )
}

@Preview
@Composable
private fun MediaItemArtworkDemoPreview() {
    PaletteTheme {
        MediaItemArtworkDemo()
    }
}
