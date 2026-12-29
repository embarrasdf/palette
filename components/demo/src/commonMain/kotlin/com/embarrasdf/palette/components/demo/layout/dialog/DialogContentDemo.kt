package com.embarrasdf.palette.components.demo.layout.dialog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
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
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoControl
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoState
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.dialog.DialogContent
import com.embarrasdf.palette.components.layout.dialog.DialogContentStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

@Composable
fun DialogContentDemo(
    modifier: Modifier = Modifier,
    state: DialogContentDemoState = rememberDialogContentDemoState(),
    control: DialogContentDemoControl = rememberDialogContentDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        DialogContentDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.DialogContentDemo(
    modifier: Modifier = Modifier,
    state: DialogContentDemoState = rememberDialogContentDemoState(),
) {
    DialogContent(
        title = state.title.text.toString(),
        message = state.message.text.toString(),
        onDismissRequest = {},
        onConfirm = if (state.confirmCancelButtonRowDemoState.cancel) ({}) else null,
        style = state.dialogContentStyle(PaletteTheme.component.layout.dialogContent),
        modifier = modifier
            .align(Alignment.Center)
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

@Composable
fun rememberDialogContentDemoState(
    styleInitial: DialogContentStyle = PaletteTheme.component.layout.dialogContent,
): DialogContentDemoState = rememberThemedSaveable(saver = DialogContentDemoStateSaver) {
    DialogContentDemoState(styleInitial = styleInitial)
}

@Stable
class DialogContentDemoState(
    val title: TextFieldState = TextFieldState("Title"),
    val message: TextFieldState = TextFieldState("Do you want to continue?"),
    spacingInitial: Dp = 16.dp,
    paddingInitial: PaddingValues = PaddingValues(),
    titlePaddingInitial: PaddingValues = PaddingValues(),
    messagePaddingInitial: PaddingValues = PaddingValues(),
    val surfaceStyleDemoState: SurfaceStyleDemoState = SurfaceStyleDemoState(),
    val titleStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
    val messageStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
    val confirmCancelButtonRowDemoState: ConfirmCancelButtonRowDemoState = ConfirmCancelButtonRowDemoState(),
) {
    var spacing by mutableStateOf(spacingInitial)
        internal set
    var padding by mutableStateOf(paddingInitial)
        internal set
    var titlePadding by mutableStateOf(titlePaddingInitial)
        internal set
    var messagePadding by mutableStateOf(messagePaddingInitial)
        internal set

    constructor(
        styleInitial: DialogContentStyle,
        title: TextFieldState = TextFieldState("Title"),
        message: TextFieldState = TextFieldState("Do you want to continue?"),
    ) : this(
        title = title,
        message = message,
        spacingInitial = styleInitial.spacing,
        paddingInitial = styleInitial.padding,
        titlePaddingInitial = styleInitial.titlePadding,
        messagePaddingInitial = styleInitial.messagePadding,
        surfaceStyleDemoState = SurfaceStyleDemoState(
            surfaceStyleInitial = styleInitial.surfaceStyle,
        ),
        titleStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.titleStyle),
        messageStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.messageStyle),
        confirmCancelButtonRowDemoState = ConfirmCancelButtonRowDemoState(styleInitial.confirmCancelButtonRowStyle),
    )

    /** [style] with the values edited in this demo. */
    fun dialogContentStyle(style: DialogContentStyle): DialogContentStyle = style.copy(
        titleStyle = titleStyleDemoState.textStyle.copy(
            textAlign = style.titleStyle.composeTextStyle.textAlign,
        ),
        messageStyle = messageStyleDemoState.textStyle.copy(
            textAlign = style.messageStyle.composeTextStyle.textAlign,
        ),
        surfaceStyle = surfaceStyleDemoState.surfaceStyle(indication = style.surfaceStyle.indication),
        confirmButtonRowStyle = confirmCancelButtonRowDemoState.confirmButtonRowStyle(style.confirmButtonRowStyle),
        confirmCancelButtonRowStyle = confirmCancelButtonRowDemoState.confirmCancelButtonRowStyle(
            style.confirmCancelButtonRowStyle,
        ),
        spacing = spacing,
        padding = padding,
        titlePadding = titlePadding,
        messagePadding = messagePadding,
    )
}

private const val TitleKey = "title"
private const val MessageKey = "message"
private const val SpacingKey = "spacing"
private const val PaddingKey = "padding"
private const val TitlePaddingKey = "titlePadding"
private const val MessagePaddingKey = "messagePadding"
private const val SurfaceStyleDemoStateKey = "surfaceStyleDemoState"
private const val TitleStyleDemoStateKey = "titleStyleDemoState"
private const val MessageStyleDemoStateKey = "messageStyleDemoState"
private const val ConfirmCancelButtonRowDemoStateKey = "confirmCancelButtonRowDemoState"

val DialogContentDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TitleKey to save(value = value.title, saver = TextFieldState.Saver, scope = this),
            MessageKey to save(value = value.message, saver = TextFieldState.Saver, scope = this),
            SpacingKey to value.spacing.value,
            PaddingKey to save(value = value.padding, saver = PaddingValuesSaver, scope = this),
            TitlePaddingKey to save(value = value.titlePadding, saver = PaddingValuesSaver, scope = this),
            MessagePaddingKey to save(value = value.messagePadding, saver = PaddingValuesSaver, scope = this),
            SurfaceStyleDemoStateKey to save(
                value = value.surfaceStyleDemoState,
                saver = SurfaceStyleDemoStateSaver,
                scope = this,
            ),
            TitleStyleDemoStateKey to save(
                value = value.titleStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
            MessageStyleDemoStateKey to save(
                value = value.messageStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
            ConfirmCancelButtonRowDemoStateKey to save(
                value = value.confirmCancelButtonRowDemoState,
                saver = ConfirmCancelButtonRowDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        DialogContentDemoState(
            title = map.requireRestore(key = TitleKey, saver = TextFieldState.Saver),
            message = map.requireRestore(key = MessageKey, saver = TextFieldState.Saver),
            spacingInitial = (map[SpacingKey] as Float).dp,
            paddingInitial = map.requireRestore(key = PaddingKey, saver = PaddingValuesSaver),
            titlePaddingInitial = map.requireRestore(key = TitlePaddingKey, saver = PaddingValuesSaver),
            messagePaddingInitial = map.requireRestore(key = MessagePaddingKey, saver = PaddingValuesSaver),
            surfaceStyleDemoState = map.requireRestore(
                key = SurfaceStyleDemoStateKey,
                saver = SurfaceStyleDemoStateSaver,
            ),
            titleStyleDemoState = map.requireRestore(key = TitleStyleDemoStateKey, saver = TextStyleDemoStateSaver),
            messageStyleDemoState = map.requireRestore(key = MessageStyleDemoStateKey, saver = TextStyleDemoStateSaver),
            confirmCancelButtonRowDemoState = map.requireRestore(
                key = ConfirmCancelButtonRowDemoStateKey,
                saver = ConfirmCancelButtonRowDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberDialogContentDemoControl(
    state: DialogContentDemoState = rememberDialogContentDemoState(),
): DialogContentDemoControl = remember(state) { DialogContentDemoControl(state) }

/**
 * Controls for a [DialogContentDemoState]. Demos of dialogs built on [DialogContent] reuse it, leaving out the
 * controls for parts the dialog doesn't show or sets itself.
 */
@Stable
class DialogContentDemoControl(
    val state: DialogContentDemoState,
    includeTitleControl: Boolean = true,
    includeMessageControls: Boolean = true,
    includeButtonRowControls: Boolean = true,
    includeCancelControl: Boolean = true,
) {
    val titleControl = Control.TextField(
        name = "Title",
        textFieldState = state.title,
    )

    val messageControl = Control.TextField(
        name = "Message",
        textFieldState = state.message,
    )

    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..48f },
    )

    val paddingControl = paddingValuesControls(
        name = "Padding",
        value = { state.padding },
        onValueChange = { state.padding = it },
    )

    val titlePaddingControl = paddingValuesControls(
        name = "Title padding",
        value = { state.titlePadding },
        onValueChange = { state.titlePadding = it },
    )

    val messagePaddingControl = paddingValuesControls(
        name = "Message padding",
        value = { state.messagePadding },
        onValueChange = { state.messagePadding = it },
    )

    val surfaceStyleDemoControl =
        SurfaceStyleDemoControl(state = state.surfaceStyleDemoState, includeDisabledControls = false)

    val surfaceStyleDemoControls = Control.ControlColumn(
        name = "Surface",
        indent = true,
        controls = { surfaceStyleDemoControl.controls },
    )

    val titleStyleDemoControl = TextStyleDemoControl(state = state.titleStyleDemoState)

    val titleStyleDemoControls = Control.ControlColumn(
        name = "Title style",
        indent = true,
        controls = { titleStyleDemoControl.controls },
    )

    val messageStyleDemoControl = TextStyleDemoControl(state = state.messageStyleDemoState)

    val messageStyleDemoControls = Control.ControlColumn(
        name = "Message style",
        indent = true,
        controls = { messageStyleDemoControl.controls },
    )

    val confirmCancelButtonRowDemoControl =
        ConfirmCancelButtonRowDemoControl(
            state = state.confirmCancelButtonRowDemoState,
            includeEnabledControl = false,
            includeCancelControl = includeCancelControl,
        )

    val confirmCancelButtonRowDemoControls = Control.ControlColumn(
        name = "Button row",
        indent = true,
        controls = { confirmCancelButtonRowDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            buildList<Control> {
                add(spacingControl)
                add(paddingControl)
                add(titlePaddingControl)
                if (includeMessageControls) add(messagePaddingControl)
            }.toPersistentList()
        },
    )

    val controls: PersistentList<Control> = buildList<Control> {
        if (includeTitleControl) add(titleControl)
        if (includeMessageControls) add(messageControl)
        add(styleControls)
        add(surfaceStyleDemoControls)
        add(titleStyleDemoControls)
        if (includeMessageControls) add(messageStyleDemoControls)
        if (includeButtonRowControls) add(confirmCancelButtonRowDemoControls)
    }.toPersistentList()
}

@Preview
@Composable
private fun DialogContentDemoPreview() {
    PaletteTheme {
        DialogContentDemo()
    }
}
