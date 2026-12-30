package com.embarrasdf.palette.components.demo.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.embarrasdf.palette.components.core.BorderStyle
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingEdgesControls
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoControl
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoState
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.FloatingAction
import com.embarrasdf.palette.components.layout.Scaffold
import com.embarrasdf.palette.components.layout.ScaffoldStyle
import com.embarrasdf.palette.components.layout.TopBar
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.only
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ScaffoldDemo(
    modifier: Modifier = Modifier,
    state: ScaffoldDemoState = rememberScaffoldDemoState(),
    control: ScaffoldDemoControl = rememberScaffoldDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ScaffoldDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ScaffoldDemo(
    modifier: Modifier = Modifier,
    state: ScaffoldDemoState = rememberScaffoldDemoState(),
) {
    Scaffold(
        style = ScaffoldStyle(surfaceStyle = state.surfaceStyleDemoState.surfaceStyle()),
        topBar = {
            if (state.topBar) {
                TopBar(
                    style = PaletteTheme.component.layout.topBar,
                    title = { Text(text = "Top bar", style = PaletteTheme.component.core.text.titleLarge) },
                )
            }
        },
        floatingAction = {
            if (state.floatingAction) {
                FloatingAction(style = PaletteTheme.component.layout.floatingAction) {
                    Button(
                        onClick = {},
                        style = PaletteTheme.component.core.button.secondary,
                    ) {
                        Text(text = "Action", style = PaletteTheme.component.core.text.labelLarge)
                    }
                }
            }
        },
        navigationBar = { if (state.navigationBar) ScaffoldDemoNavigationBar() },
        modifier = modifier
            .fillMaxSize(),
    ) { contentPadding ->
        // Bordered, so the content's bounds are visible: inside the bars where the content padding is applied as
        // padding, and behind them where it isn't.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding.only(state.contentPaddingAsPaddingEdges))
                .border(width = 1.dp, color = PaletteTheme.semantic.color.outline),
        ) {
            Text(text = "Content", style = PaletteTheme.component.core.text.bodyMedium)
        }
    }
}

@Composable
private fun ScaffoldDemoNavigationBar() {
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    ) {
        Text(text = "Home", style = PaletteTheme.component.core.text.labelLarge)
        Text(text = "Search", style = PaletteTheme.component.core.text.labelLarge)
    }
}

@Composable
fun rememberScaffoldDemoState(
    styleInitial: ScaffoldStyle = PaletteTheme.component.layout.scaffold,
    borderStyleInitial: BorderStyle = PaletteTheme.component.core.border.surface,
): ScaffoldDemoState = rememberThemedSaveable(saver = ScaffoldDemoStateSaver) {
    ScaffoldDemoState(
        surfaceStyleDemoState = SurfaceStyleDemoState(
            surfaceStyleInitial = styleInitial.surfaceStyle,
            borderStyleInitial = borderStyleInitial,
        ),
    )
}

// Scaffold pads its content only where its bars are.
private val ScaffoldContentPaddingEdges = listOf(Edge.Top, Edge.Bottom)

@Stable
class ScaffoldDemoState(
    topBarInitial: Boolean = true,
    floatingActionInitial: Boolean = true,
    navigationBarInitial: Boolean = false,
    contentPaddingAsPaddingEdgesInitial: Set<Edge> = ScaffoldContentPaddingEdges.toSet(),
    val surfaceStyleDemoState: SurfaceStyleDemoState = SurfaceStyleDemoState(),
) {
    var topBar by mutableStateOf(topBarInitial)
        internal set
    var floatingAction by mutableStateOf(floatingActionInitial)
        internal set
    var navigationBar by mutableStateOf(navigationBarInitial)
        internal set
    var contentPaddingAsPaddingEdges by mutableStateOf(contentPaddingAsPaddingEdgesInitial)
        internal set
}

private const val TopBarKey = "topBar"
private const val FloatingActionKey = "floatingAction"
private const val NavigationBarKey = "navigationBar"
private const val ContentPaddingAsPaddingEdgesKey = "contentPaddingAsPaddingEdges"
private const val SurfaceStyleDemoStateKey = "surfaceStyleDemoState"

val ScaffoldDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TopBarKey to value.topBar,
            FloatingActionKey to value.floatingAction,
            NavigationBarKey to value.navigationBar,
            ContentPaddingAsPaddingEdgesKey to value.contentPaddingAsPaddingEdges.map { it.name },
            SurfaceStyleDemoStateKey to save(
                value = value.surfaceStyleDemoState,
                saver = SurfaceStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ScaffoldDemoState(
            topBarInitial = map[TopBarKey] as Boolean,
            floatingActionInitial = map[FloatingActionKey] as Boolean,
            navigationBarInitial = map[NavigationBarKey] as Boolean,
            contentPaddingAsPaddingEdgesInitial = (map[ContentPaddingAsPaddingEdgesKey] as List<*>)
                .map { Edge.valueOf(it as String) }
                .toSet(),
            surfaceStyleDemoState = map.requireRestore(
                key = SurfaceStyleDemoStateKey,
                saver = SurfaceStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberScaffoldDemoControl(state: ScaffoldDemoState = rememberScaffoldDemoState()): ScaffoldDemoControl =
    remember(state) { ScaffoldDemoControl(state) }

@Stable
class ScaffoldDemoControl(
    val state: ScaffoldDemoState,
) {
    val topBarControl = Control.Toggle(
        name = "Top bar",
        value = { state.topBar },
        onValueChange = { state.topBar = it },
    )

    val floatingActionControl = Control.Toggle(
        name = "Floating action",
        value = { state.floatingAction },
        onValueChange = { state.floatingAction = it },
    )

    val navigationBarControl = Control.Toggle(
        name = "Navigation bar",
        value = { state.navigationBar },
        onValueChange = { state.navigationBar = it },
    )

    val contentPaddingAsPaddingControls = paddingEdgesControls(
        name = "Apply content padding as padding",
        value = { state.contentPaddingAsPaddingEdges },
        onValueChange = { state.contentPaddingAsPaddingEdges = it },
        edges = ScaffoldContentPaddingEdges,
        expandedInitial = true,
    )

    val surfaceStyleDemoControl =
        SurfaceStyleDemoControl(state = state.surfaceStyleDemoState, includeDisabledControls = false)

    val surfaceStyleDemoControls = Control.ControlColumn(
        name = "Surface",
        indent = true,
        controls = { surfaceStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        topBarControl,
        floatingActionControl,
        navigationBarControl,
        contentPaddingAsPaddingControls,
        surfaceStyleDemoControls,
    )
}

@Preview
@Composable
private fun ScaffoldDemoPreview() {
    PaletteTheme {
        ScaffoldDemo()
    }
}
