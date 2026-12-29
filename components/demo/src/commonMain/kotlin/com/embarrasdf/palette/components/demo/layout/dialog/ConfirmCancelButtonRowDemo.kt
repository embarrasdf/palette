package com.embarrasdf.palette.components.demo.layout.dialog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.core.TextButtonStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextButtonStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextButtonStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.dialog.CancelButtonStyle
import com.embarrasdf.palette.components.layout.dialog.ConfirmButtonRow
import com.embarrasdf.palette.components.layout.dialog.ConfirmButtonRowStyle
import com.embarrasdf.palette.components.layout.dialog.ConfirmButtonStyle
import com.embarrasdf.palette.components.layout.dialog.ConfirmCancelButtonRow
import com.embarrasdf.palette.components.layout.dialog.ConfirmCancelButtonRowStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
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
            style = state.confirmCancelButtonRowStyle(PaletteTheme.component.layout.confirmCancelButtonRow),
            enabled = state.enabled,
            modifier = rowModifier,
        )
    } else {
        ConfirmButtonRow(
            onConfirm = {},
            style = state.confirmButtonRowStyle(PaletteTheme.component.layout.confirmButtonRow),
            enabled = state.enabled,
            modifier = rowModifier,
        )
    }
}

@Composable
fun rememberConfirmCancelButtonRowDemoState(
    styleInitial: ConfirmCancelButtonRowStyle = PaletteTheme.component.layout.confirmCancelButtonRow,
): ConfirmCancelButtonRowDemoState = rememberThemedSaveable(saver = ConfirmCancelButtonRowDemoStateSaver) {
    ConfirmCancelButtonRowDemoState(styleInitial)
}

@Stable
class ConfirmCancelButtonRowDemoState(
    enabledInitial: Boolean = true,
    cancelInitial: Boolean = true,
    spacingInitial: Dp = 16.dp,
    val confirmButtonStyleDemoState: TextButtonStyleDemoState = TextButtonStyleDemoState(),
    val cancelButtonStyleDemoState: TextButtonStyleDemoState = TextButtonStyleDemoState(),
) {
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var cancel by mutableStateOf(cancelInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set

    constructor(
        styleInitial: ConfirmCancelButtonRowStyle,
    ) : this(
        spacingInitial = styleInitial.spacing,
        confirmButtonStyleDemoState = TextButtonStyleDemoState(
            buttonStyleInitial = styleInitial.confirmButtonStyle.buttonStyle,
            textStyleInitial = styleInitial.confirmButtonStyle.textStyle,
        ),
        cancelButtonStyleDemoState = TextButtonStyleDemoState(
            buttonStyleInitial = styleInitial.cancelButtonStyle.buttonStyle,
            textStyleInitial = styleInitial.cancelButtonStyle.textStyle,
        ),
    )

    /** [style] with the values edited in this demo. */
    fun confirmCancelButtonRowStyle(style: ConfirmCancelButtonRowStyle): ConfirmCancelButtonRowStyle = style.copy(
        confirmButtonStyle = confirmButtonStyle(style.confirmButtonStyle),
        cancelButtonStyle = CancelButtonStyle(
            buttonStyle = cancelButtonStyleDemoState.buttonStyleDemoState.buttonStyle(
                style.cancelButtonStyle.buttonStyle,
            ),
            textStyle = cancelButtonStyleDemoState.textStyleDemoState.textStyle,
        ),
        spacing = spacing,
    )

    /** [style] with the values edited in this demo. */
    fun confirmButtonRowStyle(style: ConfirmButtonRowStyle): ConfirmButtonRowStyle = style.copy(
        confirmButtonStyle = confirmButtonStyle(style.confirmButtonStyle),
    )

    private fun confirmButtonStyle(style: ConfirmButtonStyle) = ConfirmButtonStyle(
        buttonStyle = confirmButtonStyleDemoState.buttonStyleDemoState.buttonStyle(style.buttonStyle),
        textStyle = confirmButtonStyleDemoState.textStyleDemoState.textStyle,
    )
}

private const val EnabledKey = "enabled"
private const val CancelKey = "cancel"
private const val SpacingKey = "spacing"
private const val ConfirmButtonStyleDemoStateKey = "confirmButtonStyleDemoState"
private const val CancelButtonStyleDemoStateKey = "cancelButtonStyleDemoState"

val ConfirmCancelButtonRowDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            CancelKey to value.cancel,
            SpacingKey to value.spacing.value,
            ConfirmButtonStyleDemoStateKey to save(
                value = value.confirmButtonStyleDemoState,
                saver = TextButtonStyleDemoStateSaver,
                scope = this,
            ),
            CancelButtonStyleDemoStateKey to save(
                value = value.cancelButtonStyleDemoState,
                saver = TextButtonStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ConfirmCancelButtonRowDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            cancelInitial = map[CancelKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
            confirmButtonStyleDemoState = map.requireRestore(
                key = ConfirmButtonStyleDemoStateKey,
                saver = TextButtonStyleDemoStateSaver,
            ),
            cancelButtonStyleDemoState = map.requireRestore(
                key = CancelButtonStyleDemoStateKey,
                saver = TextButtonStyleDemoStateSaver,
            ),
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
        name = "Has cancel button",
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

    val confirmButtonStyleDemoControl = TextButtonStyleDemoControl(
        state = state.confirmButtonStyleDemoState,
        includeDisabledControls = includeEnabledControl,
    )

    val confirmButtonStyleDemoControls = Control.ControlColumn(
        name = "Confirm button",
        indent = true,
        controls = { confirmButtonStyleDemoControl.controls },
    )

    val cancelButtonStyleDemoControl = TextButtonStyleDemoControl(
        state = state.cancelButtonStyleDemoState,
        includeDisabledControls = includeEnabledControl,
    )

    val cancelButtonStyleDemoControls = Control.ControlColumn(
        name = "Cancel button",
        indent = true,
        controls = { cancelButtonStyleDemoControl.controls },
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
                    add(confirmButtonStyleDemoControls)
                    if (state.cancel) add(cancelButtonStyleDemoControls)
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
