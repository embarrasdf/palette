package com.embarrasdf.palette.modifiers.demo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import com.embarrasdf.palette.components.demo.ComponentDemo
import com.embarrasdf.palette.components.demo.ComponentDemoControl
import com.embarrasdf.palette.components.demo.ComponentDemoState
import com.embarrasdf.palette.components.demo.ComponentDemoType
import com.embarrasdf.palette.components.demo.componentDemoStateSaver
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.core.textFieldDemoStyle
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun ModifierDemo(
    controls: PersistentList<Control>,
    modifier: Modifier = Modifier,
    demoModifier: Modifier = Modifier,
    state: ModifierDemoState = rememberModifierDemoState(),
    control: ModifierDemoControl = rememberModifierDemoControl(state = state, modifierControls = controls),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ComponentDemo(
            state = state.componentDemoState,
            control = control.componentDemoControl,
            modifier = demoModifier
                .align(Alignment.Center),
        )
    }
}

@Composable
fun rememberModifierDemoState(
    componentDemoTypeInitial: ComponentDemoType = ComponentDemoType.Circle,
): ModifierDemoState {
    val density = LocalDensity.current
    val color = PaletteTheme.semantic.color.primary
    val textFieldStyle = textFieldDemoStyle()
    return rememberThemedSaveable(
        density,
        saver = modifierDemoStateSaver(
            density = density,
            color = color,
        ),
    ) {
        ModifierDemoState(
            componentDemoState = ComponentDemoState(
                density = density,
                color = color,
                textFieldStyle = textFieldStyle,
                componentDemoTypeInitial = componentDemoTypeInitial,
            ),
        )
    }
}

@Stable
class ModifierDemoState(
    val componentDemoState: ComponentDemoState,
)

private const val ComponentDemoStateKey = "componentDemoState"

fun modifierDemoStateSaver(
    density: Density,
    color: Color,
) = mapSaverSafe(
    save = { value ->
        mapOf(
            ComponentDemoStateKey to save(
                value = value.componentDemoState,
                saver = componentDemoStateSaver(density = density, color = color),
                scope = this,
            ),
        )
    },
    restore = { map ->
        ModifierDemoState(
            componentDemoState = map.requireRestore(
                key = ComponentDemoStateKey,
                saver = componentDemoStateSaver(density = density, color = color),
            ),
        )
    },
)

@Composable
fun rememberModifierDemoControl(
    modifierControls: PersistentList<Control> = persistentListOf(),
    state: ModifierDemoState = rememberModifierDemoState(),
): ModifierDemoControl {
    return remember(modifierControls, state) { ModifierDemoControl(modifierControls, state) }
}

@Stable
class ModifierDemoControl(
    val modifierControls: PersistentList<Control>,
    val state: ModifierDemoState,
) {
    val componentDemoControl = ComponentDemoControl(
        state = state.componentDemoState,
    )
    val componentDemoControls = Control.ControlColumn(
        name = "Component",
        controls = { componentDemoControl.controls },
        expandedInitial = false,
    )

    val controls
        get() = buildList<Control> {
            addAll(modifierControls)
            add(componentDemoControls)
        }.toPersistentList()
}

@Preview
@Composable
private fun ModifierDemoPreview() {
    PaletteTheme {
        ModifierDemo(controls = persistentListOf())
    }
}
