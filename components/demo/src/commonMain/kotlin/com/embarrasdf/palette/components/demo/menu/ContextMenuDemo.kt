package com.embarrasdf.palette.components.demo.menu

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.OffsetSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.menu.ContextMenu
import com.embarrasdf.palette.components.menu.ContextMenuStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ContextMenuDemo(
    modifier: Modifier = Modifier,
    state: ContextMenuDemoState = rememberContextMenuDemoState(),
    control: ContextMenuDemoControl = rememberContextMenuDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ContextMenuDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ContextMenuDemo(
    modifier: Modifier = Modifier,
    state: ContextMenuDemoState = rememberContextMenuDemoState(),
) {
    val menuState = state.dropdownMenuDemoState
    val style = menuState.dropdownMenuStyle(PaletteTheme.component.menu.contextMenu.dropdownMenuStyle)
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(state) {
                detectTapGestures(
                    onLongPress = { position ->
                        state.offset = position
                        menuState.expanded = true
                    },
                )
            },
    ) {
        Text(
            text = "Long press anywhere",
            style = PaletteTheme.component.core.text.bodyMedium,
            modifier = Modifier
                .align(Alignment.Center),
        )
        ContextMenu(
            expanded = menuState.expanded,
            onDismissRequest = { menuState.expanded = false },
            style = ContextMenuStyle(dropdownMenuStyle = style),
            offset = state.offset,
        ) {
            DropdownMenuDemoItems(
                style = style.itemStyle,
                enabled = menuState.itemsEnabled,
                onItemClick = { menuState.expanded = false },
            )
        }
    }
}

@Composable
fun rememberContextMenuDemoState(
    styleInitial: ContextMenuStyle = PaletteTheme.component.menu.contextMenu,
): ContextMenuDemoState = rememberThemedSaveable(saver = ContextMenuDemoStateSaver) {
    ContextMenuDemoState(
        dropdownMenuDemoState = DropdownMenuDemoState(styleInitial = styleInitial.dropdownMenuStyle),
    )
}

@Stable
class ContextMenuDemoState(
    offsetInitial: Offset = Offset.Zero,
    val dropdownMenuDemoState: DropdownMenuDemoState = DropdownMenuDemoState(),
) {
    var offset by mutableStateOf(offsetInitial)
        internal set
}

private const val OffsetKey = "offset"
private const val DropdownMenuDemoStateKey = "dropdownMenuDemoState"

val ContextMenuDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            OffsetKey to save(value = value.offset, saver = OffsetSaver, scope = this),
            DropdownMenuDemoStateKey to save(
                value = value.dropdownMenuDemoState,
                saver = DropdownMenuDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ContextMenuDemoState(
            offsetInitial = map.requireRestore(key = OffsetKey, saver = OffsetSaver),
            dropdownMenuDemoState = map.requireRestore(
                key = DropdownMenuDemoStateKey,
                saver = DropdownMenuDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberContextMenuDemoControl(
    state: ContextMenuDemoState = rememberContextMenuDemoState(),
): ContextMenuDemoControl = remember(state) { ContextMenuDemoControl(state) }

@Stable
class ContextMenuDemoControl(
    val state: ContextMenuDemoState,
) {
    val dropdownMenuDemoControl = DropdownMenuDemoControl(state = state.dropdownMenuDemoState)

    val dropdownMenuDemoControls = Control.ControlColumn(
        name = "Dropdown menu",
        indent = true,
        expandedInitial = true,
        controls = { dropdownMenuDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        dropdownMenuDemoControls,
    )
}

@Preview
@Composable
private fun ContextMenuDemoPreview() {
    PaletteTheme {
        ContextMenuDemo()
    }
}
