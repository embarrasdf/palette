package com.embarrasdf.palette.components.demo.layout.dialog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.dialog.ErrorDialogContent
import com.embarrasdf.palette.components.layout.dialog.ErrorDialogContentStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ErrorDialogContentDemo(
    modifier: Modifier = Modifier,
    state: ErrorDialogContentDemoState = rememberErrorDialogContentDemoState(),
    control: ErrorDialogContentDemoControl = rememberErrorDialogContentDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ErrorDialogContentDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.ErrorDialogContentDemo(
    modifier: Modifier = Modifier,
    state: ErrorDialogContentDemoState = rememberErrorDialogContentDemoState(),
) {
    val style = PaletteTheme.component.layout.errorDialogContent
    ErrorDialogContent(
        title = state.dialogContentDemoState.title.text.toString(),
        message = state.dialogContentDemoState.message.text.toString(),
        onDismissRequest = {},
        style = style.copy(
            dialogContentStyle = state.dialogContentDemoState.dialogContentStyle(style.dialogContentStyle),
        ),
        modifier = modifier
            .align(Alignment.Center)
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

@Composable
fun rememberErrorDialogContentDemoState(
    styleInitial: ErrorDialogContentStyle = PaletteTheme.component.layout.errorDialogContent,
): ErrorDialogContentDemoState = rememberThemedSaveable(saver = ErrorDialogContentDemoStateSaver) {
    ErrorDialogContentDemoState(
        dialogContentDemoState = DialogContentDemoState(
            styleInitial = styleInitial.dialogContentStyle,
            title = TextFieldState("Error"),
            message = TextFieldState("Something went wrong."),
        ),
    )
}

@Stable
class ErrorDialogContentDemoState(
    val dialogContentDemoState: DialogContentDemoState = DialogContentDemoState(),
)

private const val DialogContentDemoStateKey = "dialogContentDemoState"

val ErrorDialogContentDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            DialogContentDemoStateKey to save(
                value = value.dialogContentDemoState,
                saver = DialogContentDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ErrorDialogContentDemoState(
            dialogContentDemoState = map.requireRestore(
                key = DialogContentDemoStateKey,
                saver = DialogContentDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberErrorDialogContentDemoControl(
    state: ErrorDialogContentDemoState = rememberErrorDialogContentDemoState(),
): ErrorDialogContentDemoControl = remember(state) { ErrorDialogContentDemoControl(state) }

@Stable
class ErrorDialogContentDemoControl(
    val state: ErrorDialogContentDemoState,
) {
    val dialogContentDemoControl =
        DialogContentDemoControl(state = state.dialogContentDemoState, includeButtonRowControls = false)

    val dialogContentDemoControls = Control.ControlColumn(
        name = "Dialog content",
        indent = true,
        expandedInitial = true,
        controls = { dialogContentDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        dialogContentDemoControls,
    )
}

@Preview
@Composable
private fun ErrorDialogContentDemoPreview() {
    PaletteTheme {
        ErrorDialogContentDemo()
    }
}
