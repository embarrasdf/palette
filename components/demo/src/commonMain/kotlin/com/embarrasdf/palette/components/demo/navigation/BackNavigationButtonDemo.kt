package com.embarrasdf.palette.components.demo.navigation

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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.ChevronIconStyle
import com.embarrasdf.palette.components.core.Sizing
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.IconDemoControl
import com.embarrasdf.palette.components.demo.core.IconDemoState
import com.embarrasdf.palette.components.demo.core.IconDemoStateSaver
import com.embarrasdf.palette.components.navigation.BackNavigationButton
import com.embarrasdf.palette.components.navigation.BackNavigationButtonStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun BackNavigationButtonDemo(
    modifier: Modifier = Modifier,
    state: BackNavigationButtonDemoState = rememberBackNavigationButtonDemoState(),
    control: BackNavigationButtonDemoControl = rememberBackNavigationButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        BackNavigationButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.BackNavigationButtonDemo(
    modifier: Modifier = Modifier,
    state: BackNavigationButtonDemoState = rememberBackNavigationButtonDemoState(),
) {
    val style = PaletteTheme.component.navigation.backNavigationButton
    BackNavigationButton(
        onClick = {},
        style = style.copy(
            buttonStyle = style.buttonStyle.copy(contentPadding = state.contentPadding),
            chevronIconStyle = ChevronIconStyle(iconStyle = state.iconDemoState.iconStyle),
            size = Sizing.Fixed(state.size),
        ),
        enabled = state.enabled,
        modifier = modifier
            .align(Alignment.Center),
    )
}

@Composable
fun rememberBackNavigationButtonDemoState(
    styleInitial: BackNavigationButtonStyle = PaletteTheme.component.navigation.backNavigationButton,
): BackNavigationButtonDemoState = rememberSaveable(saver = BackNavigationButtonDemoStateSaver) {
    BackNavigationButtonDemoState(
        contentPaddingInitial = styleInitial.buttonStyle.contentPadding,
        iconDemoState = IconDemoState(
            fixedSizeInitial = 16.dp,
            colorInitial = styleInitial.chevronIconStyle.iconStyle.color,
        ),
    )
}

@Stable
class BackNavigationButtonDemoState(
    enabledInitial: Boolean = true,
    sizeInitial: Dp = 48.dp,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    val iconDemoState: IconDemoState = IconDemoState(),
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var size by mutableStateOf(sizeInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val EnabledKey = "enabled"
private const val SizeKey = "size"
private const val ContentPaddingKey = "contentPadding"
private const val IconDemoStateKey = "iconDemoState"

val BackNavigationButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            SizeKey to value.size.value,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            IconDemoStateKey to save(
                value = value.iconDemoState,
                saver = IconDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        BackNavigationButtonDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            sizeInitial = (map[SizeKey] as Float).dp,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            iconDemoState = map.requireRestore(key = IconDemoStateKey, saver = IconDemoStateSaver),
        )
    },
)

@Composable
fun rememberBackNavigationButtonDemoControl(
    state: BackNavigationButtonDemoState = rememberBackNavigationButtonDemoState(),
): BackNavigationButtonDemoControl = remember(state) { BackNavigationButtonDemoControl(state) }

@Stable
class BackNavigationButtonDemoControl(
    val state: BackNavigationButtonDemoState,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val sizeControl = Control.Slider(
        name = "Size",
        value = { state.size.value },
        onValueChange = { state.size = it.dp },
        valueRange = { 16f..128f },
    )

    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val iconDemoControl = IconDemoControl(state = state.iconDemoState)

    val iconDemoControls = Control.ControlColumn(
        name = "Icon",
        indent = true,
        controls = { iconDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                sizeControl,
                contentPaddingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        enabledControl,
        styleControls,
        iconDemoControls,
    )
}

@Preview
@Composable
private fun BackNavigationButtonDemoPreview() {
    PaletteTheme {
        BackNavigationButtonDemo()
    }
}
