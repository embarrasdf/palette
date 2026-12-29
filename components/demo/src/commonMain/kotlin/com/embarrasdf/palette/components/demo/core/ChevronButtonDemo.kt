package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.ChevronButton
import com.embarrasdf.palette.components.core.ChevronButtonStyle
import com.embarrasdf.palette.components.core.ChevronIconStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ChevronButtonDemo(
    modifier: Modifier = Modifier,
    state: ChevronButtonDemoState = rememberChevronButtonDemoState(),
    control: ChevronButtonDemoControl = rememberChevronButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ChevronButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ChevronButtonDemo(
    modifier: Modifier = Modifier,
    state: ChevronButtonDemoState = rememberChevronButtonDemoState(),
) {
    val style = PaletteTheme.component.core.chevronButton
    val iconState = state.chevronIconDemoState
    ChevronButton(
        direction = iconState.direction,
        onClick = {},
        style = style.copy(
            buttonStyle = style.buttonStyle.copy(contentPadding = state.contentPadding),
            chevronIconStyle = ChevronIconStyle(iconStyle = iconState.iconDemoState.iconStyle),
        ),
        enabled = state.enabled,
        modifier = modifier
            .align(Alignment.Center),
    )
}

@Composable
fun rememberChevronButtonDemoState(
    styleInitial: ChevronButtonStyle = PaletteTheme.component.core.chevronButton,
): ChevronButtonDemoState = rememberSaveable(saver = ChevronButtonDemoStateSaver) {
    ChevronButtonDemoState(
        contentPaddingInitial = styleInitial.buttonStyle.contentPadding,
        chevronIconDemoState = ChevronIconDemoState(
            iconDemoState = IconDemoState(
                fixedSizeInitial = 16.dp,
                colorInitial = styleInitial.chevronIconStyle.iconStyle.color,
            ),
        ),
    )
}

@Stable
class ChevronButtonDemoState(
    enabledInitial: Boolean = true,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    val chevronIconDemoState: ChevronIconDemoState = ChevronIconDemoState(),
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val EnabledKey = "enabled"
private const val ContentPaddingKey = "contentPadding"
private const val ChevronIconDemoStateKey = "chevronIconDemoState"

val ChevronButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            ChevronIconDemoStateKey to save(
                value = value.chevronIconDemoState,
                saver = ChevronIconDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ChevronButtonDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            chevronIconDemoState = map.requireRestore(key = ChevronIconDemoStateKey, saver = ChevronIconDemoStateSaver),
        )
    },
)

@Composable
fun rememberChevronButtonDemoControl(
    state: ChevronButtonDemoState = rememberChevronButtonDemoState(),
): ChevronButtonDemoControl = remember(state) { ChevronButtonDemoControl(state) }

@Stable
class ChevronButtonDemoControl(
    val state: ChevronButtonDemoState,
) {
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

    val chevronIconDemoControl = ChevronIconDemoControl(state = state.chevronIconDemoState)

    val chevronIconDemoControls = Control.ControlColumn(
        name = "Chevron icon",
        indent = true,
        expandedInitial = true,
        controls = { chevronIconDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        enabledControl,
        styleControls,
        chevronIconDemoControls,
    )
}

@Preview
@Composable
private fun ChevronButtonDemoPreview() {
    PaletteTheme {
        ChevronButtonDemo()
    }
}
