package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.SecureTextField
import com.embarrasdf.palette.components.core.SecureTextFieldDefaults
import com.embarrasdf.palette.components.core.SecureTextFieldStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.layout.EdgePlacementDemoControl
import com.embarrasdf.palette.components.demo.layout.EdgePlacementDemoState
import com.embarrasdf.palette.components.demo.layout.EdgePlacementDemoStateSaver
import com.embarrasdf.palette.components.demo.layout.EdgeSlotDemoState
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun SecureTextFieldDemo(
    modifier: Modifier = Modifier,
    state: SecureTextFieldDemoState = rememberSecureTextFieldDemoState(),
    control: SecureTextFieldDemoControl = rememberSecureTextFieldDemoControl(state = state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        SecureTextFieldDemo(
            state = state,
            control = control,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(vertical = PaletteTheme.semantic.dimension.spacing.medium),
        )
    }
}

@Composable
fun DemoScope.SecureTextFieldDemo(
    modifier: Modifier = Modifier,
    state: SecureTextFieldDemoState = rememberSecureTextFieldDemoState(),
    control: SecureTextFieldDemoControl = rememberSecureTextFieldDemoControl(state = state),
) {
    SideEffect(maxWidth) {
        control.onSizeChanged(maxWidth)
    }

    val style = PaletteTheme.component.core.secureTextField
    SecureTextField(
        state = state.textFieldState,
        style = style.copy(
            textFieldStyle = style.textFieldStyle.copy(
                decorationStyle = style.textFieldStyle.decorationStyle.copy(contentPadding = state.contentPadding),
            ),
            revealTogglePlacement = state.revealTogglePlacementState.placement,
            obfuscationCharacter = state.obfuscationCharacter,
        ),
        enabled = state.enabled,
        readOnly = state.readOnly,
        textObfuscationMode = state.obfuscationMode.textObfuscationMode,
        revealed = state.revealToggleDemoState.revealed,
        onRevealedChange = if (state.revealToggle) {
            { state.revealToggleDemoState.revealed = it }
        } else {
            null
        },
        contentType = state.autofillContentType.contentType,
        modifier = modifier
            .width(state.width),
    )
}

enum class ObfuscationMode(val textObfuscationMode: TextObfuscationMode) {
    System(TextObfuscationMode.System),
    RevealLastTyped(TextObfuscationMode.RevealLastTyped),
    Hidden(TextObfuscationMode.Hidden),
    Visible(TextObfuscationMode.Visible),
}

enum class SecureAutofillContentType(val contentType: ContentType) {
    Password(ContentType.Password),
    NewPassword(ContentType.NewPassword),
}

@Composable
fun rememberSecureTextFieldDemoState(
    initialText: String = "hunter2",
    style: SecureTextFieldStyle = PaletteTheme.component.core.secureTextField,
): SecureTextFieldDemoState = rememberSaveable(saver = SecureTextFieldDemoStateSaver) {
    SecureTextFieldDemoState(
        initialText = initialText,
        contentPaddingInitial = style.textFieldStyle.decorationStyle.contentPadding,
        obfuscationCharacterInitial = style.obfuscationCharacter,
        revealTogglePlacementState = EdgePlacementDemoState(
            edgeInitial = style.revealTogglePlacement.edge,
            slot = EdgeSlotDemoState(
                alignmentInitial = style.revealTogglePlacement.slotStyle.alignment,
                spacingInitial = style.revealTogglePlacement.slotStyle.spacing,
            ),
        ),
    )
}

@Stable
class SecureTextFieldDemoState(
    initialText: String = "",
    internal val textFieldState: TextFieldState = TextFieldState(initialText = initialText),
    maxWidthInitial: Dp = 0.dp,
    widthInitial: Dp = 200.dp,
    enabledInitial: Boolean = true,
    readOnlyInitial: Boolean = false,
    obfuscationModeInitial: ObfuscationMode = ObfuscationMode.System,
    revealToggleInitial: Boolean = true,
    autofillContentTypeInitial: SecureAutofillContentType = SecureAutofillContentType.Password,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    obfuscationCharacterInitial: Char = SecureTextFieldDefaults.ObfuscationCharacter,
    val revealToggleDemoState: RevealToggleDemoState = RevealToggleDemoState(),
    val revealTogglePlacementState: EdgePlacementDemoState = EdgePlacementDemoState(),
) {
    var maxWidth by mutableStateOf(maxWidthInitial)
        internal set
    var width by mutableStateOf(widthInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
    var readOnly by mutableStateOf(readOnlyInitial)
        internal set
    var obfuscationMode by mutableStateOf(obfuscationModeInitial)
        internal set
    var revealToggle by mutableStateOf(revealToggleInitial)
        internal set
    var autofillContentType by mutableStateOf(autofillContentTypeInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var obfuscationCharacter by mutableStateOf(obfuscationCharacterInitial)
        internal set
}

private const val TextFieldStateKey = "textFieldState"
private const val MaxWidthKey = "maxWidth"
private const val WidthKey = "width"
private const val EnabledKey = "enabled"
private const val ReadOnlyKey = "readOnly"
private const val ObfuscationModeKey = "obfuscationMode"
private const val RevealToggleKey = "revealToggle"
private const val AutofillContentTypeKey = "autofillContentType"
private const val ContentPaddingKey = "contentPadding"
private const val ObfuscationCharacterKey = "obfuscationCharacter"
private const val RevealToggleDemoStateKey = "revealToggleDemoState"
private const val RevealTogglePlacementKey = "revealTogglePlacement"

val SecureTextFieldDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TextFieldStateKey to save(value = value.textFieldState, saver = TextFieldState.Saver, scope = this),
            MaxWidthKey to value.maxWidth.value,
            WidthKey to value.width.value,
            EnabledKey to value.enabled,
            ReadOnlyKey to value.readOnly,
            ObfuscationModeKey to value.obfuscationMode.name,
            RevealToggleKey to value.revealToggle,
            AutofillContentTypeKey to value.autofillContentType.name,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            ObfuscationCharacterKey to value.obfuscationCharacter.toString(),
            RevealToggleDemoStateKey to save(
                value = value.revealToggleDemoState,
                saver = RevealToggleDemoStateSaver,
                scope = this,
            ),
            RevealTogglePlacementKey to save(
                value = value.revealTogglePlacementState,
                saver = EdgePlacementDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        SecureTextFieldDemoState(
            textFieldState = map.requireRestore(key = TextFieldStateKey, saver = TextFieldState.Saver),
            maxWidthInitial = (map[MaxWidthKey] as Float).dp,
            widthInitial = (map[WidthKey] as Float).dp,
            enabledInitial = map[EnabledKey] as Boolean,
            readOnlyInitial = map[ReadOnlyKey] as Boolean,
            obfuscationModeInitial = ObfuscationMode.valueOf(map[ObfuscationModeKey] as String),
            revealToggleInitial = map[RevealToggleKey] as Boolean,
            autofillContentTypeInitial = SecureAutofillContentType.valueOf(map[AutofillContentTypeKey] as String),
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            obfuscationCharacterInitial = (map[ObfuscationCharacterKey] as String).single(),
            revealToggleDemoState = map.requireRestore(
                key = RevealToggleDemoStateKey,
                saver = RevealToggleDemoStateSaver,
            ),
            revealTogglePlacementState = map.requireRestore(
                key = RevealTogglePlacementKey,
                saver = EdgePlacementDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberSecureTextFieldDemoControl(state: SecureTextFieldDemoState = rememberSecureTextFieldDemoState()) =
    remember(state) { SecureTextFieldDemoControl(state) }

@Stable
class SecureTextFieldDemoControl(
    val state: SecureTextFieldDemoState,
) {
    val textFieldControl = Control.TextField(
        name = "Text",
        textFieldState = state.textFieldState,
        includeLabel = false,
    )

    val widthControl = Control.Slider(
        name = "Width",
        value = { state.width.value },
        onValueChange = { state.width = it.dp },
        valueRange = { 0f..state.maxWidth.value },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val readOnlyControl = Control.Toggle(
        name = "Read only",
        value = { state.readOnly },
        onValueChange = { state.readOnly = it },
    )

    val obfuscationModeControl = enumControl(
        name = "Obfuscation mode",
        values = { ObfuscationMode.entries },
        selectedValue = { state.obfuscationMode },
        onValueChange = { state.obfuscationMode = it },
    )

    val autofillContentTypeControl = enumControl(
        name = "Autofill content type",
        values = { SecureAutofillContentType.entries },
        selectedValue = { state.autofillContentType },
        onValueChange = { state.autofillContentType = it },
    )

    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val obfuscationCharacterControl = Control.CharField(
        name = "Obfuscation character",
        value = { state.obfuscationCharacter },
        onValueChange = { state.obfuscationCharacter = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
                obfuscationCharacterControl,
            )
        },
    )

    val revealToggleShownControl = Control.Toggle(
        name = "Shown",
        value = { state.revealToggle },
        onValueChange = { state.revealToggle = it },
    )

    // The field's enabled state drives the toggle's, so the toggle's own Enabled control is left out.
    val revealToggleDemoControl = RevealToggleDemoControl(
        state = state.revealToggleDemoState,
        includeEnabledControl = false,
    )

    val revealTogglePlacementControl = EdgePlacementDemoControl(state.revealTogglePlacementState)

    val revealToggleControls = Control.ControlColumn(
        name = "Reveal toggle",
        indent = true,
        expandedInitial = true,
        controls = {
            buildList {
                add(revealToggleShownControl)
                addAll(revealToggleDemoControl.controls)
                add(
                    Control.ControlColumn(
                        name = "Placement",
                        indent = true,
                        controls = { revealTogglePlacementControl.controls },
                    ),
                )
            }.toPersistentList()
        },
    )

    val controls = persistentListOf(
        textFieldControl,
        styleControls,
        widthControl,
        enabledControl,
        readOnlyControl,
        obfuscationModeControl,
        autofillContentTypeControl,
        revealToggleControls,
    )

    fun onSizeChanged(width: Dp) {
        if (state.maxWidth == 0.dp) {
            state.width = width
        }
        state.maxWidth = width
        if (state.width > width) {
            state.width = width
        }
    }
}

@Preview
@Composable
private fun SecureTextFieldDemoPreview() {
    PaletteTheme {
        SecureTextFieldDemo()
    }
}
