package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.IndeterminateProgressIndicator
import com.embarrasdf.palette.components.core.IndeterminateProgressIndicatorStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun IndeterminateProgressIndicatorDemo(
    modifier: Modifier = Modifier,
    state: IndeterminateProgressIndicatorDemoState = rememberIndeterminateProgressIndicatorDemoState(),
    control: IndeterminateProgressIndicatorDemoControl = rememberIndeterminateProgressIndicatorDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        IndeterminateProgressIndicatorDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.IndeterminateProgressIndicatorDemo(
    modifier: Modifier = Modifier,
    state: IndeterminateProgressIndicatorDemoState = rememberIndeterminateProgressIndicatorDemoState(),
) {
    IndeterminateProgressIndicator(
        style = IndeterminateProgressIndicatorStyle(textStyle = state.textStyleDemoState.textStyle),
        modifier = modifier
            .align(Alignment.Center),
    )
}

@Composable
fun rememberIndeterminateProgressIndicatorDemoState(
    styleInitial: IndeterminateProgressIndicatorStyle = PaletteTheme.component.core.indeterminateProgressIndicator,
): IndeterminateProgressIndicatorDemoState =
    rememberThemedSaveable(saver = IndeterminateProgressIndicatorDemoStateSaver) {
        IndeterminateProgressIndicatorDemoState(
            textStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.textStyle),
        )
    }

@Stable
class IndeterminateProgressIndicatorDemoState(
    val textStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
)

private const val TextStyleDemoStateKey = "textStyleDemoState"

val IndeterminateProgressIndicatorDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TextStyleDemoStateKey to save(
                value = value.textStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        IndeterminateProgressIndicatorDemoState(
            textStyleDemoState = map.requireRestore(key = TextStyleDemoStateKey, saver = TextStyleDemoStateSaver),
        )
    },
)

@Composable
fun rememberIndeterminateProgressIndicatorDemoControl(
    state: IndeterminateProgressIndicatorDemoState = rememberIndeterminateProgressIndicatorDemoState(),
): IndeterminateProgressIndicatorDemoControl = remember(state) { IndeterminateProgressIndicatorDemoControl(state) }

@Stable
class IndeterminateProgressIndicatorDemoControl(
    val state: IndeterminateProgressIndicatorDemoState,
) {
    val textStyleDemoControl = TextStyleDemoControl(state = state.textStyleDemoState)

    val textStyleDemoControls = Control.ControlColumn(
        name = "Text style",
        indent = true,
        expandedInitial = true,
        controls = { textStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        textStyleDemoControls,
    )
}

@Preview
@Composable
private fun IndeterminateProgressIndicatorDemoPreview() {
    PaletteTheme {
        IndeterminateProgressIndicatorDemo()
    }
}
