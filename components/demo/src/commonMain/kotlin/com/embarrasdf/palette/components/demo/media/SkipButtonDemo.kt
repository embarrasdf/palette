package com.embarrasdf.palette.components.demo.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.embarrasdf.palette.components.media.SkipBackButton
import com.embarrasdf.palette.components.media.SkipButton
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

@Composable
fun SkipButtonDemo(
    modifier: Modifier = Modifier,
    state: SkipButtonDemoState = rememberSkipButtonDemoState(),
    control: SkipButtonDemoControl = rememberSkipButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        SkipButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.SkipButtonDemo(
    modifier: Modifier = Modifier,
    state: SkipButtonDemoState = rememberSkipButtonDemoState(),
) {
    val skipBackStyle = PaletteTheme.component.media.skipBackButton
    val skipStyle = PaletteTheme.component.media.skipButton
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .align(Alignment.Center),
    ) {
        SkipBackButton(
            onClick = {},
            enabled = state.enabled,
            style = skipBackStyle.copy(
                buttonStyle = skipBackStyle.buttonStyle.copy(contentPadding = state.contentPadding),
            ),
            modifier = Modifier.size(52.dp),
        )
        SkipButton(
            onClick = {},
            enabled = state.enabled,
            style = skipStyle.copy(
                buttonStyle = skipStyle.buttonStyle.copy(contentPadding = state.contentPadding),
            ),
            modifier = Modifier.size(52.dp),
        )
    }
}

@Composable
fun rememberSkipButtonDemoState(
    contentPaddingInitial: PaddingValues = PaletteTheme.component.media.skipButton.buttonStyle.contentPadding,
): SkipButtonDemoState = rememberSaveable(saver = SkipButtonDemoStateSaver) {
    SkipButtonDemoState(contentPaddingInitial = contentPaddingInitial)
}

@Stable
class SkipButtonDemoState(
    enabledInitial: Boolean = true,
    contentPaddingInitial: PaddingValues = PaddingValues(),
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
}

private const val EnabledKey = "enabled"
private const val ContentPaddingKey = "contentPadding"

val SkipButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
        )
    },
    restore = { map ->
        SkipButtonDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
        )
    },
)

@Composable
fun rememberSkipButtonDemoControl(state: SkipButtonDemoState = rememberSkipButtonDemoState()): SkipButtonDemoControl =
    remember(state) { SkipButtonDemoControl(state) }

@Stable
class SkipButtonDemoControl(
    val state: SkipButtonDemoState,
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

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { persistentListOf(contentPaddingControl) },
    )

    val controls = persistentListOf(
        enabledControl,
        styleControls,
    )
}

@Preview
@Composable
private fun SkipButtonDemoPreview() {
    PaletteTheme {
        SkipButtonDemo()
    }
}
