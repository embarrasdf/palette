package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoControl
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoState
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.IconDemoControl
import com.embarrasdf.palette.components.demo.core.IconDemoState
import com.embarrasdf.palette.components.demo.core.IconDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.media.PlayPauseButton
import com.embarrasdf.palette.components.media.PlayPauseButtonStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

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
    PlayPauseButton(
        onClick = { state.isPlaying = !state.isPlaying },
        isPlaying = state.isPlaying,
        enabled = state.enabled,
        style = state.playPauseButtonStyle(PaletteTheme.component.media.playPauseButton),
        modifier = modifier
            .size(52.dp)
            .align(Alignment.Center),
    )
}

@Composable
fun rememberPlayPauseButtonDemoState(
    styleInitial: PlayPauseButtonStyle = PaletteTheme.component.media.playPauseButton,
): PlayPauseButtonDemoState = rememberThemedSaveable(saver = PlayPauseButtonDemoStateSaver) {
    PlayPauseButtonDemoState(styleInitial)
}

@Stable
class PlayPauseButtonDemoState(
    isPlayingInitial: Boolean = false,
    enabledInitial: Boolean = true,
    val buttonStyleDemoState: ButtonStyleDemoState = ButtonStyleDemoState(),
    val iconDemoState: IconDemoState = IconDemoState(),
) {
    var isPlaying by mutableStateOf(isPlayingInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set

    constructor(
        styleInitial: PlayPauseButtonStyle,
    ) : this(
        buttonStyleDemoState = ButtonStyleDemoState(styleInitial.buttonStyle),
        iconDemoState = IconDemoState(styleInitial = styleInitial.iconStyle),
    )

    /** [style] with the values edited in this demo. */
    fun playPauseButtonStyle(style: PlayPauseButtonStyle): PlayPauseButtonStyle = style.copy(
        buttonStyle = buttonStyleDemoState.buttonStyle(style.buttonStyle),
        iconStyle = iconDemoState.iconStyle,
    )
}

private const val IsPlayingKey = "isPlaying"
private const val EnabledKey = "enabled"
private const val ButtonStyleDemoStateKey = "buttonStyleDemoState"
private const val IconDemoStateKey = "iconDemoState"

val PlayPauseButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            IsPlayingKey to value.isPlaying,
            EnabledKey to value.enabled,
            ButtonStyleDemoStateKey to save(
                value = value.buttonStyleDemoState,
                saver = ButtonStyleDemoStateSaver,
                scope = this,
            ),
            IconDemoStateKey to save(value = value.iconDemoState, saver = IconDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        PlayPauseButtonDemoState(
            isPlayingInitial = map[IsPlayingKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
            buttonStyleDemoState = map.requireRestore(key = ButtonStyleDemoStateKey, saver = ButtonStyleDemoStateSaver),
            iconDemoState = map.requireRestore(key = IconDemoStateKey, saver = IconDemoStateSaver),
        )
    },
)

@Composable
fun rememberPlayPauseButtonDemoControl(
    state: PlayPauseButtonDemoState = rememberPlayPauseButtonDemoState(),
): PlayPauseButtonDemoControl = remember(state) { PlayPauseButtonDemoControl(state) }

/**
 * A parent with controls of its own for the button's playing and enabled states leaves out [includeStateControls],
 * and one that can't be disabled leaves out [includeDisabledControls].
 */
@Stable
class PlayPauseButtonDemoControl(
    val state: PlayPauseButtonDemoState,
    includeStateControls: Boolean = true,
    includeDisabledControls: Boolean = true,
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

    val buttonStyleDemoControl = ButtonStyleDemoControl(
        state = state.buttonStyleDemoState,
        includeDisabledControls = includeDisabledControls,
        includeMinWidthControl = false,
        includeMinHeightControl = false,
    )

    val buttonStyleDemoControls = Control.ControlColumn(
        name = "Button",
        indent = true,
        controls = { buttonStyleDemoControl.controls },
    )

    val iconDemoControl = IconDemoControl(state = state.iconDemoState)

    val iconDemoControls = Control.ControlColumn(
        name = "Icon",
        indent = true,
        controls = { iconDemoControl.controls },
    )

    val controls: PersistentList<Control> = buildList {
        if (includeStateControls) {
            add(playingControl)
            add(enabledControl)
        }
        add(buttonStyleDemoControls)
        add(iconDemoControls)
    }.toPersistentList()
}

@Preview
@Composable
private fun PlayPauseButtonDemoPreview() {
    PaletteTheme {
        PlayPauseButtonDemo()
    }
}
