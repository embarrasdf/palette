package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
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
import com.embarrasdf.palette.components.core.RevealToggle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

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
    RevealToggle(
        revealed = state.revealed,
        onRevealedChange = { state.revealed = it },
        style = PaletteTheme.component.core.revealToggle,
        enabled = state.enabled,
        modifier = modifier,
    )
}

@Composable
fun rememberRevealToggleDemoState(): RevealToggleDemoState =
    rememberSaveable(saver = RevealToggleDemoStateSaver) { RevealToggleDemoState() }

@Stable
class RevealToggleDemoState(
    revealedInitial: Boolean = false,
    enabledInitial: Boolean = true,
) {
    var revealed by mutableStateOf(revealedInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
}

private const val RevealedKey = "revealed"
private const val EnabledKey = "enabled"

val RevealToggleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            RevealedKey to value.revealed,
            EnabledKey to value.enabled,
        )
    },
    restore = { map ->
        RevealToggleDemoState(
            revealedInitial = map[RevealedKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
        )
    },
)

@Composable
fun rememberRevealToggleDemoControl(state: RevealToggleDemoState = rememberRevealToggleDemoState()) =
    remember(state) { RevealToggleDemoControl(state) }

/**
 * Controls for a [RevealToggleDemoState]. Leave out [includeEnabledControl] when the toggle's enabled state
 * comes from elsewhere, such as the `SecureTextField` it's part of.
 */
@Stable
class RevealToggleDemoControl(
    val state: RevealToggleDemoState,
    includeEnabledControl: Boolean = true,
) {
    val revealedControl = Control.Toggle(
        name = "Revealed",
        value = { state.revealed },
        onValueChange = { state.revealed = it },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val controls: PersistentList<Control> = if (includeEnabledControl) {
        persistentListOf(revealedControl, enabledControl)
    } else {
        persistentListOf(revealedControl)
    }
}

@Preview
@Composable
private fun RevealToggleDemoPreview() {
    PaletteTheme {
        RevealToggleDemo()
    }
}
