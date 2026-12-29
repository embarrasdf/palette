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
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.dialog.IndeterminateProgressDialogContent
import com.embarrasdf.palette.components.layout.dialog.IndeterminateProgressDialogContentStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun IndeterminateProgressDialogContentDemo(
    modifier: Modifier = Modifier,
    state: IndeterminateProgressDialogContentDemoState = rememberIndeterminateProgressDialogContentDemoState(),
    control: IndeterminateProgressDialogContentDemoControl =
        rememberIndeterminateProgressDialogContentDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        IndeterminateProgressDialogContentDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.IndeterminateProgressDialogContentDemo(
    modifier: Modifier = Modifier,
    state: IndeterminateProgressDialogContentDemoState = rememberIndeterminateProgressDialogContentDemoState(),
) {
    val style = PaletteTheme.component.layout.indeterminateProgressDialogContent
    IndeterminateProgressDialogContent(
        title = state.dialogContentDemoState.title.text.toString(),
        style = style.copy(
            dialogContentStyle = state.dialogContentDemoState.dialogContentStyle(style.dialogContentStyle),
            progressIndicatorStyle = style.progressIndicatorStyle.copy(
                textStyle = state.progressIndicatorStyleDemoState.textStyle,
            ),
        ),
        modifier = modifier
            .align(Alignment.Center)
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

@Composable
fun rememberIndeterminateProgressDialogContentDemoState(
    styleInitial: IndeterminateProgressDialogContentStyle =
        PaletteTheme.component.layout.indeterminateProgressDialogContent,
): IndeterminateProgressDialogContentDemoState =
    rememberThemedSaveable(saver = IndeterminateProgressDialogContentDemoStateSaver) {
        IndeterminateProgressDialogContentDemoState(
            dialogContentDemoState = DialogContentDemoState(
                styleInitial = styleInitial.dialogContentStyle,
                title = TextFieldState("Doing something"),
            ),
            progressIndicatorStyleDemoState = TextStyleDemoState(
                textStyleInitial = styleInitial.progressIndicatorStyle.textStyle,
            ),
        )
    }

@Stable
class IndeterminateProgressDialogContentDemoState(
    val dialogContentDemoState: DialogContentDemoState = DialogContentDemoState(),
    val progressIndicatorStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
)

private const val DialogContentDemoStateKey = "dialogContentDemoState"
private const val ProgressIndicatorStyleDemoStateKey = "progressIndicatorStyleDemoState"

val IndeterminateProgressDialogContentDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            DialogContentDemoStateKey to save(
                value = value.dialogContentDemoState,
                saver = DialogContentDemoStateSaver,
                scope = this,
            ),
            ProgressIndicatorStyleDemoStateKey to save(
                value = value.progressIndicatorStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        IndeterminateProgressDialogContentDemoState(
            dialogContentDemoState = map.requireRestore(
                key = DialogContentDemoStateKey,
                saver = DialogContentDemoStateSaver,
            ),
            progressIndicatorStyleDemoState = map.requireRestore(
                key = ProgressIndicatorStyleDemoStateKey,
                saver = TextStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberIndeterminateProgressDialogContentDemoControl(
    state: IndeterminateProgressDialogContentDemoState = rememberIndeterminateProgressDialogContentDemoState(),
): IndeterminateProgressDialogContentDemoControl =
    remember(state) { IndeterminateProgressDialogContentDemoControl(state) }

@Stable
class IndeterminateProgressDialogContentDemoControl(
    val state: IndeterminateProgressDialogContentDemoState,
) {
    val dialogContentDemoControl =
        DialogContentDemoControl(
            state = state.dialogContentDemoState,
            includeMessageControls = false,
            includeButtonRowControls = false,
        )

    val dialogContentDemoControls = Control.ControlColumn(
        name = "Dialog content",
        indent = true,
        expandedInitial = true,
        controls = { dialogContentDemoControl.controls },
    )

    val progressIndicatorStyleDemoControl = TextStyleDemoControl(state = state.progressIndicatorStyleDemoState)

    val progressIndicatorStyleDemoControls = Control.ControlColumn(
        name = "Progress indicator",
        indent = true,
        controls = { progressIndicatorStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        dialogContentDemoControls,
        progressIndicatorStyleDemoControls,
    )
}

@Preview
@Composable
private fun IndeterminateProgressDialogContentDemoPreview() {
    PaletteTheme {
        IndeterminateProgressDialogContentDemo()
    }
}
