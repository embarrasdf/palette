package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.RevealToggle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList

@Composable
fun RevealToggleDemo(
    modifier: Modifier = Modifier,
    state: RevealToggleDemoState = rememberRevealToggleDemoState(),
    control: RevealToggleDemoControl = rememberRevealToggleDemoControl(state = state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        RevealToggleDemo(
            state = state,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
fun DemoScope.RevealToggleDemo(
    modifier: Modifier = Modifier,
    state: RevealToggleDemoState = rememberRevealToggleDemoState(),
) {
    val style = PaletteTheme.component.core.revealToggle
    RevealToggle(
        revealed = state.revealed,
        onRevealedChange = { state.revealed = it },
        style = style.copy(toggleStyle = state.toggleDemoState.toggleStyle(base = style.toggleStyle)),
        enabled = state.toggleDemoState.enabled,
        modifier = modifier,
    )
}

@Composable
fun rememberRevealToggleDemoState(): RevealToggleDemoState =
    rememberSaveable(saver = RevealToggleDemoStateSaver) { RevealToggleDemoState() }

/** A [RevealToggle] is a `Toggle`, so its state is a [ToggleDemoState] whose value is whether it's revealed. */
@Stable
class RevealToggleDemoState(
    val toggleDemoState: ToggleDemoState = ToggleDemoState(),
) {
    var revealed: Boolean
        get() = toggleDemoState.value
        internal set(value) {
            toggleDemoState.value = value
        }
}

private const val ToggleDemoStateKey = "toggleDemoState"

val RevealToggleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ToggleDemoStateKey to save(value = value.toggleDemoState, saver = ToggleDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        RevealToggleDemoState(
            toggleDemoState = map.requireRestore(key = ToggleDemoStateKey, saver = ToggleDemoStateSaver),
        )
    },
)

@Composable
fun rememberRevealToggleDemoControl(state: RevealToggleDemoState = rememberRevealToggleDemoState()) =
    remember(state) { RevealToggleDemoControl(state) }

/**
 * Controls for a [RevealToggleDemoState]: the [ToggleDemoControl] controls, with the value labelled "Revealed".
 * [RevealToggle] adds nothing a demo can change beyond its toggle, so they're shown directly rather than in a
 * nested column. Leave out [includeEnabledControl] when the toggle's enabled state comes from elsewhere, such
 * as the `SecureTextField` it's part of.
 */
@Stable
class RevealToggleDemoControl(
    val state: RevealToggleDemoState,
    includeEnabledControl: Boolean = true,
) {
    val toggleDemoControl = ToggleDemoControl(
        state = state.toggleDemoState,
        valueName = "Revealed",
        includeEnabledControl = includeEnabledControl,
    )

    val controls: PersistentList<Control> = toggleDemoControl.controls
}

@Preview
@Composable
private fun RevealToggleDemoPreview() {
    PaletteTheme {
        RevealToggleDemo()
    }
}
