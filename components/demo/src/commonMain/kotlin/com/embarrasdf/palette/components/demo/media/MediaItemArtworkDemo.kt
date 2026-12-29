package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.media.MediaItemArtwork
import com.embarrasdf.palette.components.media.MediaItemArtworkStyle
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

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
        style = state.mediaItemArtworkStyle,
        modifier = modifier
            .size(200.dp)
            .align(Alignment.Center),
    )
}

@Composable
fun rememberMediaItemArtworkDemoState(
    styleInitial: MediaItemArtworkStyle = PaletteTheme.component.media.mediaItemArtwork,
): MediaItemArtworkDemoState = rememberThemedSaveable(saver = MediaItemArtworkDemoStateSaver) {
    MediaItemArtworkDemoState(styleInitial = styleInitial)
}

@Stable
class MediaItemArtworkDemoState(
    enabledInitial: Boolean = true,
    styleInitial: MediaItemArtworkStyle = MediaItemArtworkStyle(),
    val fallbackTextStyleDemoState: TextStyleDemoState = TextStyleDemoState(
        textStyleInitial = styleInitial.fallbackTextStyle,
    ),
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var fallbackColor by mutableStateOf(styleInitial.fallbackColor)
        internal set
    var disabledContentAlpha by mutableFloatStateOf(styleInitial.disabledContentAlpha)
        internal set

    val mediaItemArtworkStyle: MediaItemArtworkStyle
        get() = MediaItemArtworkStyle(
            fallbackColor = fallbackColor,
            fallbackTextStyle = fallbackTextStyleDemoState.textStyle,
            disabledContentAlpha = disabledContentAlpha,
        )
}

private const val EnabledKey = "enabled"
private const val FallbackColorKey = "fallbackColor"
private const val DisabledContentAlphaKey = "disabledContentAlpha"
private const val FallbackTextStyleDemoStateKey = "fallbackTextStyleDemoState"

val MediaItemArtworkDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            FallbackColorKey to save(value = value.fallbackColor, saver = ColorSaver, scope = this),
            DisabledContentAlphaKey to value.disabledContentAlpha,
            FallbackTextStyleDemoStateKey to save(
                value = value.fallbackTextStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        MediaItemArtworkDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            styleInitial = MediaItemArtworkStyle(
                fallbackColor = map.requireRestore(key = FallbackColorKey, saver = ColorSaver),
                disabledContentAlpha = map[DisabledContentAlphaKey] as Float,
            ),
            fallbackTextStyleDemoState = map.requireRestore(
                key = FallbackTextStyleDemoStateKey,
                saver = TextStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberMediaItemArtworkDemoControl(
    state: MediaItemArtworkDemoState = rememberMediaItemArtworkDemoState(),
): MediaItemArtworkDemoControl = remember(state) { MediaItemArtworkDemoControl(state) }

/** A parent that never disables the artwork leaves out [includeEnabledControls]. */
@Stable
class MediaItemArtworkDemoControl(
    val state: MediaItemArtworkDemoState,
    includeEnabledControls: Boolean = true,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val fallbackColorControl = Control.Color(
        name = "Fallback color",
        color = { state.fallbackColor },
        onColorChange = { state.fallbackColor = it },
    )

    val disabledContentAlphaControl = Control.Slider(
        name = "Disabled content alpha",
        value = { state.disabledContentAlpha },
        onValueChange = { state.disabledContentAlpha = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            if (includeEnabledControls) {
                persistentListOf(fallbackColorControl, disabledContentAlphaControl)
            } else {
                persistentListOf(fallbackColorControl)
            }
        },
    )

    val fallbackTextStyleDemoControl = TextStyleDemoControl(state = state.fallbackTextStyleDemoState)

    val fallbackTextStyleDemoControls = Control.ControlColumn(
        name = "Fallback text style",
        indent = true,
        controls = { fallbackTextStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = buildList {
        if (includeEnabledControls) add(enabledControl)
        add(styleControls)
        add(fallbackTextStyleDemoControls)
    }.toPersistentList()
}

@Preview
@Composable
private fun MediaItemArtworkDemoPreview() {
    PaletteTheme {
        MediaItemArtworkDemo()
    }
}
