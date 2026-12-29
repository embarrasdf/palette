package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.RevealToggle
import com.embarrasdf.palette.components.core.RevealToggleStyle
import com.embarrasdf.palette.components.core.SecureTextField
import com.embarrasdf.palette.components.core.Toggle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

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
        style = state.revealToggleStyle(PaletteTheme.component.core.revealToggle),
        enabled = state.toggleDemoState.enabled,
        modifier = modifier,
    )
}

@Composable
fun rememberRevealToggleDemoState(
    styleInitial: RevealToggleStyle = PaletteTheme.component.core.revealToggle,
): RevealToggleDemoState = rememberThemedSaveable(saver = RevealToggleDemoStateSaver) {
    RevealToggleDemoState(styleInitial)
}

/** A [RevealToggle] is a `Toggle`, so its state is a [ToggleDemoState] whose value is whether it's revealed. */
@Stable
class RevealToggleDemoState(
    val toggleDemoState: ToggleDemoState = ToggleDemoState(),
    val iconDemoState: IconDemoState = IconDemoState(fixedSizeInitial = 16.dp),
) {
    var revealed: Boolean
        get() = toggleDemoState.value
        internal set(value) {
            toggleDemoState.value = value
        }

    constructor(
        styleInitial: RevealToggleStyle,
    ) : this(
        toggleDemoState = ToggleDemoState(styleInitial = styleInitial.toggleStyle),
        iconDemoState = IconDemoState(styleInitial = styleInitial.iconStyle),
    )

    /** [style] with the values edited in this demo. */
    fun revealToggleStyle(style: RevealToggleStyle): RevealToggleStyle = style.copy(
        toggleStyle = toggleDemoState.toggleStyle(style.toggleStyle),
        iconStyle = iconDemoState.iconStyle,
    )
}

private const val ToggleDemoStateKey = "toggleDemoState"
private const val IconDemoStateKey = "iconDemoState"

val RevealToggleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ToggleDemoStateKey to save(value = value.toggleDemoState, saver = ToggleDemoStateSaver, scope = this),
            IconDemoStateKey to save(value = value.iconDemoState, saver = IconDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        RevealToggleDemoState(
            toggleDemoState = map.requireRestore(key = ToggleDemoStateKey, saver = ToggleDemoStateSaver),
            iconDemoState = map.requireRestore(key = IconDemoStateKey, saver = IconDemoStateSaver),
        )
    },
)

@Composable
fun rememberRevealToggleDemoControl(state: RevealToggleDemoState = rememberRevealToggleDemoState()) =
    remember(state) { RevealToggleDemoControl(state) }

/**
 * Controls for a [RevealToggleDemoState]: the [ToggleDemoControl] controls, with the value labelled "Revealed", and
 * the icon's. Leave out [includeEnabledControl] when the toggle's enabled state comes from elsewhere, such as the
 * `SecureTextField` it's part of.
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

    val iconDemoControl = IconDemoControl(state = state.iconDemoState)

    val iconDemoControls = Control.ControlColumn(
        name = "Icon",
        indent = true,
        controls = { iconDemoControl.controls },
    )

    val controls: PersistentList<Control> = (toggleDemoControl.controls + iconDemoControls).toPersistentList()
}

@Preview
@Composable
private fun RevealToggleDemoPreview() {
    PaletteTheme {
        RevealToggleDemo()
    }
}
