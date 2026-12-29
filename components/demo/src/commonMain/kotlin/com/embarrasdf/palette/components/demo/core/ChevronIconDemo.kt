package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.ChevronDirection
import com.embarrasdf.palette.components.core.ChevronIcon
import com.embarrasdf.palette.components.core.ChevronIconStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ChevronIconDemo(
    modifier: Modifier = Modifier,
    state: ChevronIconDemoState = rememberChevronIconDemoState(),
    control: ChevronIconDemoControl = rememberChevronIconDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ChevronIconDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ChevronIconDemo(
    modifier: Modifier = Modifier,
    state: ChevronIconDemoState = rememberChevronIconDemoState(),
) {
    // A fixed, bordered container so the Scale/Fill sizes have visible bounds to size against.
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(240.dp)
            .align(Alignment.Center)
            .border(width = 1.dp, color = PaletteTheme.semantic.color.outline),
    ) {
        ChevronIcon(
            direction = state.direction,
            style = ChevronIconStyle(iconStyle = state.iconDemoState.iconStyle),
        )
    }
}

@Composable
fun rememberChevronIconDemoState(
    styleInitial: ChevronIconStyle = PaletteTheme.component.core.chevronIcon,
): ChevronIconDemoState = rememberThemedSaveable(saver = ChevronIconDemoStateSaver) {
    ChevronIconDemoState(
        iconDemoState = IconDemoState(colorInitial = styleInitial.iconStyle.color),
    )
}

@Stable
class ChevronIconDemoState(
    directionInitial: ChevronDirection = ChevronDirection.Right,
    val iconDemoState: IconDemoState = IconDemoState(),
) {
    var direction by mutableStateOf(directionInitial)
        internal set
}

private const val DirectionKey = "direction"
private const val IconDemoStateKey = "iconDemoState"

val ChevronIconDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            DirectionKey to value.direction,
            IconDemoStateKey to save(
                value = value.iconDemoState,
                saver = IconDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ChevronIconDemoState(
            directionInitial = map[DirectionKey] as ChevronDirection,
            iconDemoState = map.requireRestore(key = IconDemoStateKey, saver = IconDemoStateSaver),
        )
    },
)

@Composable
fun rememberChevronIconDemoControl(
    state: ChevronIconDemoState = rememberChevronIconDemoState(),
): ChevronIconDemoControl = remember(state) { ChevronIconDemoControl(state) }

@Stable
class ChevronIconDemoControl(
    val state: ChevronIconDemoState,
) {
    val directionControl = enumControl(
        name = "Direction",
        values = { ChevronDirection.entries },
        selectedValue = { state.direction },
        onValueChange = { state.direction = it },
    )

    val iconDemoControl = IconDemoControl(state = state.iconDemoState)

    val iconDemoControls = Control.ControlColumn(
        name = "Icon",
        indent = true,
        expandedInitial = true,
        controls = { iconDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        directionControl,
        iconDemoControls,
    )
}

@Preview
@Composable
private fun ChevronIconDemoPreview() {
    PaletteTheme {
        ChevronIconDemo()
    }
}
