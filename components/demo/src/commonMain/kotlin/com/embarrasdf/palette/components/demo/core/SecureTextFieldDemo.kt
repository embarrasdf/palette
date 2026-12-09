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
import com.embarrasdf.palette.components.core.SecureTextFieldStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgePlacement
import com.embarrasdf.palette.components.layout.EdgeSlotStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.persistentListOf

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
            revealTogglePlacement = EdgePlacement(
                edge = state.revealToggleEdge,
                slotStyle = EdgeSlotStyle(
                    alignment = state.revealToggleAlignment,
                    spacing = state.revealToggleSpacing,
                ),
            ),
        ),
        enabled = state.enabled,
        readOnly = state.readOnly,
        textObfuscationMode = state.obfuscationMode.textObfuscationMode,
        revealed = state.revealed,
        onRevealedChange = if (state.revealToggle) {
            { state.revealed = it }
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
        revealToggleEdgeInitial = style.revealTogglePlacement.edge,
        revealToggleAlignmentInitial = style.revealTogglePlacement.slotStyle.alignment,
        revealToggleSpacingInitial = style.revealTogglePlacement.slotStyle.spacing,
    )
}

@Stable
class SecureTextFieldDemoState(
    initialText: String,
    maxWidthInitial: Dp = 0.dp,
    widthInitial: Dp = 200.dp,
    enabledInitial: Boolean = true,
    readOnlyInitial: Boolean = false,
    obfuscationModeInitial: ObfuscationMode = ObfuscationMode.System,
    revealedInitial: Boolean = false,
    revealToggleInitial: Boolean = true,
    autofillContentTypeInitial: SecureAutofillContentType = SecureAutofillContentType.Password,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    revealToggleEdgeInitial: Edge = Edge.Trailing,
    revealToggleAlignmentInitial: EdgeAlignment = EdgeAlignment.Center,
    revealToggleSpacingInitial: Dp = 8.dp,
) {
    internal val textFieldState = TextFieldState(initialText = initialText)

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
    var revealed by mutableStateOf(revealedInitial)
        internal set
    var revealToggle by mutableStateOf(revealToggleInitial)
        internal set
    var autofillContentType by mutableStateOf(autofillContentTypeInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var revealToggleEdge by mutableStateOf(revealToggleEdgeInitial)
        internal set
    var revealToggleAlignment by mutableStateOf(revealToggleAlignmentInitial)
        internal set
    var revealToggleSpacing by mutableStateOf(revealToggleSpacingInitial)
        internal set
}

private const val TextKey = "text"
private const val MaxWidthKey = "maxWidth"
private const val WidthKey = "width"
private const val EnabledKey = "enabled"
private const val ReadOnlyKey = "readOnly"
private const val ObfuscationModeKey = "obfuscationMode"
private const val RevealedKey = "revealed"
private const val RevealToggleKey = "revealToggle"
private const val AutofillContentTypeKey = "autofillContentType"
private const val ContentPaddingKey = "contentPadding"
private const val RevealToggleEdgeKey = "revealToggleEdge"
private const val RevealToggleAlignmentKey = "revealToggleAlignment"
private const val RevealToggleSpacingKey = "revealToggleSpacing"

val SecureTextFieldDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            TextKey to value.textFieldState.text.toString(),
            MaxWidthKey to value.maxWidth.value,
            WidthKey to value.width.value,
            EnabledKey to value.enabled,
            ReadOnlyKey to value.readOnly,
            ObfuscationModeKey to value.obfuscationMode.name,
            RevealedKey to value.revealed,
            RevealToggleKey to value.revealToggle,
            AutofillContentTypeKey to value.autofillContentType.name,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            RevealToggleEdgeKey to value.revealToggleEdge.name,
            RevealToggleAlignmentKey to value.revealToggleAlignment.name,
            RevealToggleSpacingKey to value.revealToggleSpacing.value,
        )
    },
    restore = { map ->
        SecureTextFieldDemoState(
            initialText = map[TextKey] as String,
            maxWidthInitial = (map[MaxWidthKey] as Float).dp,
            widthInitial = (map[WidthKey] as Float).dp,
            enabledInitial = map[EnabledKey] as Boolean,
            readOnlyInitial = map[ReadOnlyKey] as Boolean,
            obfuscationModeInitial = ObfuscationMode.valueOf(map[ObfuscationModeKey] as String),
            revealedInitial = map[RevealedKey] as Boolean,
            revealToggleInitial = map[RevealToggleKey] as Boolean,
            autofillContentTypeInitial = SecureAutofillContentType.valueOf(map[AutofillContentTypeKey] as String),
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            revealToggleEdgeInitial = Edge.valueOf(map[RevealToggleEdgeKey] as String),
            revealToggleAlignmentInitial = EdgeAlignment.valueOf(map[RevealToggleAlignmentKey] as String),
            revealToggleSpacingInitial = (map[RevealToggleSpacingKey] as Float).dp,
        )
    },
)

private const val MaxRevealToggleSpacing = 32f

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

    val revealedControl = Control.Toggle(
        name = "Revealed",
        value = { state.revealed },
        onValueChange = { state.revealed = it },
    )

    val revealToggleControl = Control.Toggle(
        name = "Reveal toggle",
        value = { state.revealToggle },
        onValueChange = { state.revealToggle = it },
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

    val revealToggleEdgeControl = enumControl(
        name = "Reveal toggle edge",
        values = { Edge.entries },
        selectedValue = { state.revealToggleEdge },
        onValueChange = { state.revealToggleEdge = it },
    )

    val revealToggleAlignmentControl = enumControl(
        name = "Reveal toggle alignment",
        values = { EdgeAlignment.entries },
        selectedValue = { state.revealToggleAlignment },
        onValueChange = { state.revealToggleAlignment = it },
    )

    val revealToggleSpacingControl = Control.Slider(
        name = "Reveal toggle spacing",
        value = { state.revealToggleSpacing.value },
        onValueChange = { state.revealToggleSpacing = it.dp },
        valueRange = { 0f..MaxRevealToggleSpacing },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
                revealToggleEdgeControl,
                revealToggleAlignmentControl,
                revealToggleSpacingControl,
            )
        },
    )

    val controls = persistentListOf(
        textFieldControl,
        styleControls,
        widthControl,
        enabledControl,
        readOnlyControl,
        obfuscationModeControl,
        revealedControl,
        revealToggleControl,
        autofillContentTypeControl,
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
