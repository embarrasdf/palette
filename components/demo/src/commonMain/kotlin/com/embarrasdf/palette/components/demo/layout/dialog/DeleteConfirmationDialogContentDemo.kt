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
import com.embarrasdf.palette.components.layout.dialog.DeleteConfirmationDialogContent
import com.embarrasdf.palette.components.layout.dialog.DeleteConfirmationDialogContentStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun DeleteConfirmationDialogContentDemo(
    modifier: Modifier = Modifier,
    state: DeleteConfirmationDialogContentDemoState = rememberDeleteConfirmationDialogContentDemoState(),
    control: DeleteConfirmationDialogContentDemoControl = rememberDeleteConfirmationDialogContentDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        DeleteConfirmationDialogContentDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.DeleteConfirmationDialogContentDemo(
    modifier: Modifier = Modifier,
    state: DeleteConfirmationDialogContentDemoState = rememberDeleteConfirmationDialogContentDemoState(),
) {
    val style = PaletteTheme.component.layout.deleteConfirmationDialogContent
    DeleteConfirmationDialogContent(
        contentTitle = state.contentTitle.text.toString(),
        onConfirm = {},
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
fun rememberDeleteConfirmationDialogContentDemoState(
    styleInitial: DeleteConfirmationDialogContentStyle = PaletteTheme.component.layout.deleteConfirmationDialogContent,
): DeleteConfirmationDialogContentDemoState =
    rememberThemedSaveable(saver = DeleteConfirmationDialogContentDemoStateSaver) {
        DeleteConfirmationDialogContentDemoState(
            dialogContentDemoState = DialogContentDemoState(
                styleInitial = styleInitial.dialogContentStyle,
            ),
        )
    }

@Stable
class DeleteConfirmationDialogContentDemoState(
    val contentTitle: TextFieldState = TextFieldState("Log entry"),
    val dialogContentDemoState: DialogContentDemoState = DialogContentDemoState(),
)

private const val ContentTitleKey = "contentTitle"
private const val DialogContentDemoStateKey = "dialogContentDemoState"

val DeleteConfirmationDialogContentDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ContentTitleKey to save(value = value.contentTitle, saver = TextFieldState.Saver, scope = this),
            DialogContentDemoStateKey to save(
                value = value.dialogContentDemoState,
                saver = DialogContentDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        DeleteConfirmationDialogContentDemoState(
            contentTitle = map.requireRestore(key = ContentTitleKey, saver = TextFieldState.Saver),
            dialogContentDemoState = map.requireRestore(
                key = DialogContentDemoStateKey,
                saver = DialogContentDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberDeleteConfirmationDialogContentDemoControl(
    state: DeleteConfirmationDialogContentDemoState = rememberDeleteConfirmationDialogContentDemoState(),
): DeleteConfirmationDialogContentDemoControl = remember(state) { DeleteConfirmationDialogContentDemoControl(state) }

@Stable
class DeleteConfirmationDialogContentDemoControl(
    val state: DeleteConfirmationDialogContentDemoState,
) {
    val contentTitleControl = Control.TextField(
        name = "Content title",
        textFieldState = state.contentTitle,
    )

    val dialogContentDemoControl =
        DialogContentDemoControl(
            state = state.dialogContentDemoState,
            includeTitleControl = false,
            includeMessageControls = false,
            includeCancelControl = false,
        )

    val dialogContentDemoControls = Control.ControlColumn(
        name = "Dialog content",
        indent = true,
        expandedInitial = true,
        controls = { dialogContentDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        contentTitleControl,
        dialogContentDemoControls,
    )
}

@Preview
@Composable
private fun DeleteConfirmationDialogContentDemoPreview() {
    PaletteTheme {
        DeleteConfirmationDialogContentDemo()
    }
}
