package com.embarrasdf.palette.components.demo.layout

import androidx.compose.foundation.layout.fillMaxSize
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
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.core.ButtonStyleDemoState
import com.embarrasdf.palette.components.demo.core.IconDemoState
import com.embarrasdf.palette.components.demo.core.TextAlign
import com.embarrasdf.palette.components.demo.core.TextButtonStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextButtonStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextButtonStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.core.TextDemo
import com.embarrasdf.palette.components.demo.core.TextDemoControl
import com.embarrasdf.palette.components.demo.core.TextDemoState
import com.embarrasdf.palette.components.demo.core.TextDemoStateSaver
import com.embarrasdf.palette.components.demo.core.buttonStylesByToken
import com.embarrasdf.palette.components.demo.core.demoContentColor
import com.embarrasdf.palette.components.demo.navigation.BackNavigationButtonDemo
import com.embarrasdf.palette.components.demo.navigation.BackNavigationButtonDemoControl
import com.embarrasdf.palette.components.demo.navigation.BackNavigationButtonDemoState
import com.embarrasdf.palette.components.demo.navigation.BackNavigationButtonDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.TopBar
import com.embarrasdf.palette.components.layout.TopBarStyle
import com.embarrasdf.palette.components.navigation.BackNavigationButtonStyle
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.semantic.color.toColor
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun TopBarDemo(
    modifier: Modifier = Modifier,
    state: TopBarDemoState = rememberTopBarDemoState(),
    control: TopBarDemoControl = rememberTopBarDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        TopBarDemo(
            state = state,
            control = control,
        )
    }
}

@Composable
fun DemoScope.TopBarDemo(
    modifier: Modifier = Modifier,
    state: TopBarDemoState = rememberTopBarDemoState(),
    control: TopBarDemoControl = rememberTopBarDemoControl(state),
) {
    TopBar(
        style = TopBarStyle(spacing = state.spacing, minHeight = state.minHeight),
        navButton = if (state.navButton) {
            { BackNavigationButtonDemo(state = state.navButtonDemoState) }
        } else {
            null
        },
        actions = if (state.action) {
            { TopBarDemoAction(state = state) }
        } else {
            null
        },
        title = if (state.title) {
            {
                TextDemo(
                    state = state.titleDemoState,
                    control = control.titleDemoControl,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
        } else {
            null
        },
        modifier = modifier
            .align(Alignment.TopCenter),
    )
}

@Composable
private fun TopBarDemoAction(state: TopBarDemoState) {
    val token = state.actionStyleToken
    val styleDemoState = state.actionStyleDemoStates.getValue(token)
    Button(
        onClick = {},
        style = styleDemoState.buttonStyleDemoState.buttonStyle(PaletteTheme.component.core.button[token]),
        enabled = state.actionEnabled,
    ) {
        Text(
            text = state.actionText.text.toString(),
            style = styleDemoState.textStyleDemoState.textStyle,
        )
    }
}

@Composable
fun rememberTopBarDemoState(
    styleInitial: TopBarStyle = PaletteTheme.component.layout.topBar,
    titleStyleInitial: TextStyle = PaletteTheme.component.core.text.titleLarge
        .copy(color = PaletteTheme.semantic.color.onSurface),
    navButtonStyleInitial: BackNavigationButtonStyle = PaletteTheme.component.navigation.backNavigationButton,
    actionStylesInitial: Map<ButtonStyleToken, ButtonStyle> = buttonStylesByToken(),
    actionTextStylesInitial: Map<ButtonStyleToken, TextStyle> = actionTextStylesByToken(),
): TopBarDemoState = rememberThemedSaveable(saver = TopBarDemoStateSaver) {
    TopBarDemoState(
        spacingInitial = styleInitial.spacing,
        minHeightInitial = styleInitial.minHeight,
        titleDemoState = TextDemoState(
            initialText = "Title",
            textStyleInitial = titleStyleInitial,
            textAlignInitial = TextAlign.Start,
        ),
        navButtonDemoState = BackNavigationButtonDemoState(
            buttonStyleDemoState = ButtonStyleDemoState(navButtonStyleInitial.buttonStyle),
            iconDemoState = IconDemoState(styleInitial = navButtonStyleInitial.chevronIconStyle.iconStyle),
        ),
        actionStyleDemoStates = actionStylesInitial.mapValues { (token, style) ->
            TextButtonStyleDemoState(
                buttonStyleInitial = style,
                textStyleInitial = actionTextStylesInitial.getValue(token),
            )
        },
    )
}

@Composable
private fun actionTextStylesByToken(): Map<ButtonStyleToken, TextStyle> = ButtonStyleToken.entries.associateWith {
    PaletteTheme.component.core.text.labelLarge.copy(color = it.demoContentColor.toColor())
}

/** Each of the action button's style tokens keeps its own edited values. */
@Stable
class TopBarDemoState(
    titleInitial: Boolean = true,
    navButtonInitial: Boolean = true,
    actionInitial: Boolean = true,
    spacingInitial: Dp = 8.dp,
    minHeightInitial: Dp = 48.dp,
    val titleDemoState: TextDemoState = TextDemoState(initialText = "Title", textAlignInitial = TextAlign.Start),
    val navButtonDemoState: BackNavigationButtonDemoState = BackNavigationButtonDemoState(),
    val actionText: TextFieldState = TextFieldState("Action"),
    actionEnabledInitial: Boolean = true,
    actionStyleTokenInitial: ButtonStyleToken = ButtonStyleToken.Secondary,
    val actionStyleDemoStates: Map<ButtonStyleToken, TextButtonStyleDemoState> =
        ButtonStyleToken.entries.associateWith { TextButtonStyleDemoState() },
) {
    var title by mutableStateOf(titleInitial)
        internal set
    var navButton by mutableStateOf(navButtonInitial)
        internal set
    var action by mutableStateOf(actionInitial)
        internal set
    var spacing by mutableStateOf(spacingInitial)
        internal set
    var minHeight by mutableStateOf(minHeightInitial)
        internal set
    var actionEnabled by mutableStateOf(actionEnabledInitial)
        internal set
    var actionStyleToken by mutableStateOf(actionStyleTokenInitial)
        internal set
}

private const val TitleKey = "title"
private const val NavButtonKey = "navButton"
private const val ActionKey = "action"
private const val SpacingKey = "spacing"
private const val MinHeightKey = "minHeight"
private const val TitleDemoStateKey = "titleDemoState"
private const val NavButtonDemoStateKey = "navButtonDemoState"
private const val ActionTextKey = "actionText"
private const val ActionEnabledKey = "actionEnabled"
private const val ActionStyleTokenKey = "actionStyleToken"

val TopBarDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TitleKey to value.title,
            NavButtonKey to value.navButton,
            ActionKey to value.action,
            SpacingKey to value.spacing.value,
            MinHeightKey to value.minHeight.value,
            TitleDemoStateKey to save(value = value.titleDemoState, saver = TextDemoStateSaver, scope = this),
            NavButtonDemoStateKey to save(
                value = value.navButtonDemoState,
                saver = BackNavigationButtonDemoStateSaver,
                scope = this,
            ),
            ActionTextKey to save(value = value.actionText, saver = TextFieldState.Saver, scope = this),
            ActionEnabledKey to value.actionEnabled,
            ActionStyleTokenKey to value.actionStyleToken.name,
        ) + value.actionStyleDemoStates.map { (token, state) ->
            token.name to save(value = state, saver = TextButtonStyleDemoStateSaver, scope = this)
        }
    },
    restore = { map ->
        TopBarDemoState(
            titleInitial = map[TitleKey] as Boolean,
            navButtonInitial = map[NavButtonKey] as Boolean,
            actionInitial = map[ActionKey] as Boolean,
            spacingInitial = (map[SpacingKey] as Float).dp,
            minHeightInitial = (map[MinHeightKey] as Float).dp,
            titleDemoState = map.requireRestore(key = TitleDemoStateKey, saver = TextDemoStateSaver),
            navButtonDemoState = map.requireRestore(
                key = NavButtonDemoStateKey,
                saver = BackNavigationButtonDemoStateSaver,
            ),
            actionText = map.requireRestore(key = ActionTextKey, saver = TextFieldState.Saver),
            actionEnabledInitial = map[ActionEnabledKey] as Boolean,
            actionStyleTokenInitial = ButtonStyleToken.valueOf(map[ActionStyleTokenKey] as String),
            actionStyleDemoStates = ButtonStyleToken.entries.associateWith { token ->
                map.requireRestore(key = token.name, saver = TextButtonStyleDemoStateSaver)
            },
        )
    },
)

@Composable
fun rememberTopBarDemoControl(state: TopBarDemoState = rememberTopBarDemoState()): TopBarDemoControl =
    remember(state) { TopBarDemoControl(state) }

@Stable
class TopBarDemoControl(
    val state: TopBarDemoState,
) {
    val titleControl = Control.Toggle(
        name = "Has title",
        value = { state.title },
        onValueChange = { state.title = it },
    )

    val navButtonControl = Control.Toggle(
        name = "Has nav button",
        value = { state.navButton },
        onValueChange = { state.navButton = it },
    )

    val actionControl = Control.Toggle(
        name = "Has action button",
        value = { state.action },
        onValueChange = { state.action = it },
    )

    val spacingControl = Control.Slider(
        name = "Spacing",
        value = { state.spacing.value },
        onValueChange = { state.spacing = it.dp },
        valueRange = { 0f..48f },
    )

    val minHeightControl = Control.Slider(
        name = "Min height",
        value = { state.minHeight.value },
        onValueChange = { state.minHeight = it.dp },
        valueRange = { 0f..128f },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                spacingControl,
                minHeightControl,
            )
        },
    )

    val titleDemoControl = TextDemoControl(state.titleDemoState)

    val titleDemoControls = Control.ControlColumn(
        name = "Title",
        indent = true,
        controls = { titleDemoControl.controls },
    )

    val navButtonDemoControl = BackNavigationButtonDemoControl(state = state.navButtonDemoState)

    val navButtonDemoControls = Control.ControlColumn(
        name = "Nav button",
        indent = true,
        controls = { navButtonDemoControl.controls },
    )

    val actionTextControl = Control.TextField(
        name = "Text",
        textFieldState = state.actionText,
    )

    val actionEnabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.actionEnabled },
        onValueChange = { state.actionEnabled = it },
    )

    val actionStyleTokenControl = enumControl(
        name = "Token",
        values = { ButtonStyleToken.entries },
        selectedValue = { state.actionStyleToken },
        onValueChange = { state.actionStyleToken = it },
    )

    val actionStyleDemoControls = state.actionStyleDemoStates.mapValues { (_, state) ->
        TextButtonStyleDemoControl(state = state)
    }

    val actionStyleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                actionStyleTokenControl,
                Control.ControlColumn(
                    indent = false,
                    controls = { actionStyleDemoControls.getValue(state.actionStyleToken).controls },
                ),
            )
        },
    )

    val actionControls = Control.ControlColumn(
        name = "Action button",
        indent = true,
        controls = {
            persistentListOf(
                actionTextControl,
                actionEnabledControl,
                actionStyleControls,
            )
        },
    )

    // A slot that's left out has nothing to edit.
    val controls: PersistentList<Control> = persistentListOf(
        Control.ControlColumn(
            indent = false,
            controls = {
                buildList<Control> {
                    add(titleControl)
                    add(navButtonControl)
                    add(actionControl)
                    add(styleControls)
                    if (state.title) add(titleDemoControls)
                    if (state.navButton) add(navButtonDemoControls)
                    if (state.action) add(actionControls)
                }.toPersistentList()
            },
        ),
    )
}

@Preview
@Composable
private fun TopBarDemoPreview() {
    PaletteTheme {
        TopBarDemo()
    }
}
