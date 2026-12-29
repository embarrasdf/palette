package com.embarrasdf.palette.components.demo.layout.dialog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.layout.dialog.ConfirmButtonRow
import com.embarrasdf.palette.components.layout.dialog.ConfirmCancelButtonRow
import com.embarrasdf.palette.components.layout.dialog.ConfirmCancelButtonRowStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun ConfirmCancelButtonRowDemo(
    modifier: Modifier = Modifier,
    state: ConfirmCancelButtonRowDemoState = rememberConfirmCancelButtonRowDemoState(),
    control: ConfirmCancelButtonRowDemoControl = rememberConfirmCancelButtonRowDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ConfirmCancelButtonRowDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ConfirmCancelButtonRowDemo(
    modifier: Modifier = Modifier,
    state: ConfirmCancelButtonRowDemoState = rememberConfirmCancelButtonRowDemoState(),
) {
    val rowModifier = modifier
        .align(Alignment.Center)
        .padding(PaletteTheme.semantic.dimension.spacing.medium)
    if (state.cancel) {
        ConfirmCancelButtonRow(
            onConfirm = {},
            onDismiss = {},
            style = PaletteTheme.component.layout.confirmCancelButtonRow.copy(spacing = state.spacing),
            enabled = state.enabled,
            modifier = rowModifier,
        )
    } else {
        ConfirmButtonRow(
            onConfirm = {},
            style = PaletteTheme.component.layout.confirmButtonRow,
            enabled = state.enabled,
            modifier = rowModifier,
        )
    }
}

@Composable
fun rememberConfirmCancelButtonRowDemoState(
    styleInitial: ConfirmCancelButtonRowStyle = PaletteTheme.component.layout.confirmCancelButtonRow,
): ConfirmCancelButtonRowDemoState = rememberSaveable(saver = ConfirmCancelButtonRowDemoStateSaver) {
    ConfirmCancelButtonRowDemoState(
        spacingInitial = styleInitial.spacing,
    )
}

@Stable
class ConfirmCancelButtonRowDemoState(
    enabledInitial: Boolean = true,
    cancelInitial: Boolean = true,
    spacingInitial: Dp = 16.dp,
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var cancel by mutableStateOf(cancelInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set
}

private const val EnabledKey = "enabled"
private const val CancelKey = "cancel"
private const val SpacingKey = "spacing"

val ConfirmCancelButtonRowDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            CancelKey to value.cancel,
            SpacingKey to value.spacing.value,
        )
    },
    restore = { map ->
        ConfirmCancelButtonRowDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            cancelInitial = map[CancelKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
        )
    },
)

@Composable
fun rememberConfirmCancelButtonRowDemoControl(
    state: ConfirmCancelButtonRowDemoState = rememberConfirmCancelButtonRowDemoState(),
): ConfirmCancelButtonRowDemoControl = remember(state) { ConfirmCancelButtonRowDemoControl(state) }

/**
 * Controls for a [ConfirmCancelButtonRowDemoState]. Demos of dialogs reuse it, leaving out the controls for inputs
 * the dialog doesn't take ([includeEnabledControl], [includeCancelControl]).
 */
@Stable
class ConfirmCancelButtonRowDemoControl(
    val state: ConfirmCancelButtonRowDemoState,
    includeEnabledControl: Boolean = true,
    includeCancelControl: Boolean = true,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val cancelControl = Control.Toggle(
        name = "Cancel button",
        value = { state.cancel },
        onValueChange = { state.cancel = it },
    )

    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..64f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
            )
        },
    )

    // The spacing is between the two buttons, so there's nothing to space without the cancel button.
    val controls: PersistentList<Control> = persistentListOf(
        Control.ControlColumn(
            indent = false,
            controls = {
                buildList<Control> {
                    if (includeEnabledControl) add(enabledControl)
                    if (includeCancelControl) add(cancelControl)
                    if (state.cancel) add(styleControls)
                }.toPersistentList()
            },
        ),
    )
}

@Preview
@Composable
private fun ConfirmCancelButtonRowDemoPreview() {
    PaletteTheme {
        ConfirmCancelButtonRowDemo()
    }
}
