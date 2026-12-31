package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.ButtonDefaults
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.TextStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.restore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun ButtonDemo(
    modifier: Modifier = Modifier,
    state: ButtonDemoState = rememberButtonDemoState(),
    control: ButtonDemoControl = rememberButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        ButtonDemo(
            state = state,
            control = control,
        )
    }
}

@Composable
fun DemoScope.ButtonDemo(
    modifier: Modifier = Modifier,
    state: ButtonDemoState = rememberButtonDemoState(),
    control: ButtonDemoControl = rememberButtonDemoControl(state),
    indication: Indication = PaletteTheme.semantic.indication,
) {
    SideEffect(key1 = control, key2 = maxWidth) {
        control.onButtonSizeChanged(maxWidth)
    }
    // A colored button container needs matching content color; the demo, as the caller, picks it
    // per variant — the same way content on a Surface is colored by whoever places it.
    val token = state.buttonStyleTokenDemoState.token
    val contentColor = token.demoContentColor.toColor()
    SideEffect(key1 = state, key2 = token, key3 = contentColor) {
        state.onContentColorChanged(token = token, contentColor = contentColor)
    }
    val style = state.buttonStyleTokenDemoState.buttonStyle(PaletteTheme.component.core.button[token])
    Button(
        onClick = {},
        style = style.copy(surfaceStyle = style.surfaceStyle.copy(indication = indication)),
        enabled = state.enabled,
        modifier = modifier
            .widthIn(max = state.width)
            .align(Alignment.Center)
            .padding(PaletteTheme.semantic.dimension.spacing.medium)
            .semantics { contentDescription = "Demo Button" },
    ) {
        this@ButtonDemo.TextDemo(
            state = state.textDemoState,
            control = control.textDemoControl,
            modifier = Modifier.padding(vertical = PaletteTheme.semantic.dimension.spacing.medium),
        )
    }
}

/**
 * The content color demos use on a button of this style, matched to its default container color. Content color
 * is the caller's to choose, so this lives with the demos rather than in the theme.
 */
val ButtonStyleToken.demoContentColor: ColorToken
    get() = when (this) {
        ButtonStyleToken.Primary -> ColorToken.OnPrimary
        ButtonStyleToken.Secondary -> ColorToken.Secondary
        ButtonStyleToken.Tertiary -> ColorToken.Primary
    }

@Composable
fun rememberButtonDemoState(
    stylesInitial: Map<ButtonStyleToken, ButtonStyle> = buttonStylesByToken(),
): ButtonDemoState = rememberThemedSaveable(saver = ButtonDemoStateSaver) {
    ButtonDemoState(
        buttonStyleTokenDemoState = ButtonStyleTokenDemoState(
            buttonStyleDemoStates = stylesInitial.mapValues { (_, style) -> ButtonStyleDemoState(style) },
        ),
    )
}

@Stable
class ButtonDemoState(
    enabledInitial: Boolean = true,
    maxWidthInitial: Dp = 0.dp,
    widthInitial: Dp = 200.dp,
    val buttonStyleTokenDemoState: ButtonStyleTokenDemoState = ButtonStyleTokenDemoState(),
    val textDemoState: TextDemoState = TextDemoState(
        initialText = "Button",
        textAlignInitial = TextAlign.Center,
    ),
    contentColorTokenInitial: ButtonStyleToken? = null,
    contentColorInitial: Color = Color.Unspecified,
) {
    /** The token whose content color the text got last, and that color. */
    internal var contentColorToken: ButtonStyleToken? = contentColorTokenInitial
        private set
    internal var contentColor: Color = contentColorInitial
        private set

    var enabled by mutableStateOf(enabledInitial)
        internal set
    var maxWidth by mutableStateOf(maxWidthInitial)
        internal set
    var width by mutableStateOf(widthInitial)
        internal set

    /** Gives the text [token]'s [contentColor], unless the text color was edited for the same token. */
    internal fun onContentColorChanged(
        token: ButtonStyleToken,
        contentColor: Color,
    ) {
        val textStyleDemoState = textDemoState.textStyleDemoState
        if (token != contentColorToken || textStyleDemoState.color == this.contentColor) {
            textStyleDemoState.color = contentColor
        }
        contentColorToken = token
        this.contentColor = contentColor
    }
}

private const val EnabledKey = "enabled"
private const val MaxWidthKey = "maxWidth"
private const val WidthKey = "width"
private const val ButtonStyleTokenDemoStateKey = "buttonStyleTokenDemoState"
private const val TextDemoStateKey = "textDemoState"
private const val ContentColorTokenKey = "contentColorToken"
private const val ContentColorKey = "contentColor"

val ButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            EnabledKey to value.enabled,
            MaxWidthKey to value.maxWidth.value,
            WidthKey to value.width.value,
            ButtonStyleTokenDemoStateKey to save(
                value = value.buttonStyleTokenDemoState,
                saver = ButtonStyleTokenDemoStateSaver,
                scope = this,
            ),
            TextDemoStateKey to save(value = value.textDemoState, saver = TextDemoStateSaver, scope = this),
            ContentColorTokenKey to value.contentColorToken?.name,
            ContentColorKey to save(
                value = value.contentColor.takeIf { it.isSpecified },
                saver = ColorSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ButtonDemoState(
            enabledInitial = map[EnabledKey] as Boolean,
            maxWidthInitial = (map[MaxWidthKey] as Float).dp,
            widthInitial = (map[WidthKey] as Float).dp,
            buttonStyleTokenDemoState = map.requireRestore(
                key = ButtonStyleTokenDemoStateKey,
                saver = ButtonStyleTokenDemoStateSaver,
            ),
            textDemoState = map.requireRestore(key = TextDemoStateKey, saver = TextDemoStateSaver),
            contentColorTokenInitial = map[ContentColorTokenKey]?.let { ButtonStyleToken.valueOf(it as String) },
            contentColorInitial = restore(value = map[ContentColorKey], saver = ColorSaver) ?: Color.Unspecified,
        )
    },
)

/** The theme's [ButtonStyle] for each token. */
@Suppress("UnnecessaryComposable") // The rule misses the composable index operator.
@Composable
fun buttonStylesByToken(): Map<ButtonStyleToken, ButtonStyle> =
    ButtonStyleToken.entries.associateWith { PaletteTheme.component.core.button[it] }

/** A [ButtonStyleToken] and the editable values of its style. Each token keeps its own values. */
@Stable
class ButtonStyleTokenDemoState(
    tokenInitial: ButtonStyleToken = ButtonStyleToken.Primary,
    val buttonStyleDemoStates: Map<ButtonStyleToken, ButtonStyleDemoState> =
        ButtonStyleToken.entries.associateWith { ButtonStyleDemoState() },
) {
    var token by mutableStateOf(tokenInitial)
        internal set

    /** [style] with the values edited for the selected token. */
    fun buttonStyle(style: ButtonStyle): ButtonStyle = buttonStyleDemoStates.getValue(token).buttonStyle(style)
}

private const val TokenKey = "token"

val ButtonStyleTokenDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(TokenKey to value.token.name) + value.buttonStyleDemoStates.map { (token, state) ->
            token.name to save(value = state, saver = ButtonStyleDemoStateSaver, scope = this)
        }
    },
    restore = { map ->
        ButtonStyleTokenDemoState(
            tokenInitial = ButtonStyleToken.valueOf(map[TokenKey] as String),
            buttonStyleDemoStates = ButtonStyleToken.entries.associateWith { token ->
                map.requireRestore(key = token.name, saver = ButtonStyleDemoStateSaver)
            },
        )
    },
)

/** The editable values of a [ButtonStyle]. Reusable by demos of components built on [Button]. */
@Stable
class ButtonStyleDemoState(
    contentPaddingInitial: PaddingValues = ButtonDefaults.ContentPadding,
    minWidthInitial: Dp = ButtonDefaults.MinWidth,
    minHeightInitial: Dp = ButtonDefaults.MinHeight,
    val surfaceStyleDemoState: SurfaceStyleDemoState = SurfaceStyleDemoState(),
) {
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var minWidth by mutableStateOf(minWidthInitial)
        internal set
    var minHeight by mutableStateOf(minHeightInitial)
        internal set

    constructor(
        styleInitial: ButtonStyle,
    ) : this(
        contentPaddingInitial = styleInitial.contentPadding,
        minWidthInitial = styleInitial.minWidth,
        minHeightInitial = styleInitial.minHeight,
        surfaceStyleDemoState = SurfaceStyleDemoState(surfaceStyleInitial = styleInitial.surfaceStyle),
    )

    /** [style] with the values edited in this demo. */
    fun buttonStyle(style: ButtonStyle): ButtonStyle = style.copy(
        surfaceStyle = surfaceStyleDemoState.surfaceStyle(indication = style.surfaceStyle.indication),
        contentPadding = contentPadding,
        minWidth = minWidth,
        minHeight = minHeight,
    )
}

private const val ContentPaddingKey = "contentPadding"
private const val MinWidthKey = "minWidth"
private const val MinHeightKey = "minHeight"
private const val SurfaceStyleDemoStateKey = "surfaceStyleDemoState"

val ButtonStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            MinWidthKey to value.minWidth.value,
            MinHeightKey to value.minHeight.value,
            SurfaceStyleDemoStateKey to save(
                value = value.surfaceStyleDemoState,
                saver = SurfaceStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        ButtonStyleDemoState(
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            minWidthInitial = (map[MinWidthKey] as Float).dp,
            minHeightInitial = (map[MinHeightKey] as Float).dp,
            surfaceStyleDemoState = map.requireRestore(
                key = SurfaceStyleDemoStateKey,
                saver = SurfaceStyleDemoStateSaver,
            ),
        )
    },
)

/** The editable values of a [ButtonStyle] and the [TextStyle] of the text inside it. */
@Stable
class TextButtonStyleDemoState(
    val buttonStyleDemoState: ButtonStyleDemoState = ButtonStyleDemoState(),
    val textStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
) {
    constructor(
        buttonStyleInitial: ButtonStyle,
        textStyleInitial: TextStyle,
    ) : this(
        buttonStyleDemoState = ButtonStyleDemoState(buttonStyleInitial),
        textStyleDemoState = TextStyleDemoState(textStyleInitial = textStyleInitial),
    )
}

private const val ButtonStyleDemoStateKey = "buttonStyleDemoState"
private const val TextStyleDemoStateKey = "textStyleDemoState"

val TextButtonStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ButtonStyleDemoStateKey to save(
                value = value.buttonStyleDemoState,
                saver = ButtonStyleDemoStateSaver,
                scope = this,
            ),
            TextStyleDemoStateKey to save(
                value = value.textStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        TextButtonStyleDemoState(
            buttonStyleDemoState = map.requireRestore(key = ButtonStyleDemoStateKey, saver = ButtonStyleDemoStateSaver),
            textStyleDemoState = map.requireRestore(key = TextStyleDemoStateKey, saver = TextStyleDemoStateSaver),
        )
    },
)

@Composable
fun rememberButtonDemoControl(state: ButtonDemoState): ButtonDemoControl = remember(state) { ButtonDemoControl(state) }

@Stable
class ButtonDemoControl(
    val state: ButtonDemoState,
) {
    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val widthControl = Control.Slider(
        name = "Max width",
        value = { state.width.value },
        onValueChange = { state.width = it.dp },
        valueRange = { 0f..state.maxWidth.value },
    )

    val buttonStyleTokenDemoControl = ButtonStyleTokenDemoControl(state = state.buttonStyleTokenDemoState)

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { buttonStyleTokenDemoControl.controls },
    )

    val textDemoControl = TextDemoControl(state.textDemoState)
    val textDemoControls = Control.ControlColumn(
        name = "Text",
        indent = true,
        controls = { textDemoControl.controls },
    )

    val controls = persistentListOf(
        enabledControl,
        styleControls,
        widthControl,
        textDemoControls,
    )

    fun onButtonSizeChanged(width: Dp) {
        if (state.maxWidth == 0.dp) {
            state.width = width
        }
        state.maxWidth = width
        if (state.width > state.maxWidth) {
            state.width = state.maxWidth
        }

        if (state.textDemoState.maxWidth == 0.dp) {
            state.textDemoState.width = width
        }
        state.textDemoState.maxWidth = width
        if (state.textDemoState.width > state.textDemoState.maxWidth) {
            state.textDemoState.width = state.textDemoState.maxWidth
        }
    }
}

@Stable
class ButtonStyleTokenDemoControl(
    val state: ButtonStyleTokenDemoState,
) {
    val tokenControl = enumControl(
        name = "Token",
        values = { ButtonStyleToken.entries },
        selectedValue = { state.token },
        onValueChange = { state.token = it },
    )

    val buttonStyleDemoControls = state.buttonStyleDemoStates.mapValues { (_, state) -> ButtonStyleDemoControl(state) }

    val controls: PersistentList<Control> = persistentListOf(
        tokenControl,
        Control.ControlColumn(
            indent = false,
            controls = { buttonStyleDemoControls.getValue(state.token).controls },
        ),
    )
}

/**
 * Leave out [includeDisabledControls] when the button can't be disabled, and the minimum size controls when the
 * button's size is fixed.
 */
@Stable
class ButtonStyleDemoControl(
    val state: ButtonStyleDemoState,
    includeDisabledControls: Boolean = true,
    includeMinWidthControl: Boolean = true,
    includeMinHeightControl: Boolean = true,
) {
    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val minWidthControl = Control.Slider(
        name = "Min width",
        value = { state.minWidth.value },
        onValueChange = { state.minWidth = it.dp },
        valueRange = { 0f..200f },
    )

    val minHeightControl = Control.Slider(
        name = "Min height",
        value = { state.minHeight.value },
        onValueChange = { state.minHeight = it.dp },
        valueRange = { 0f..200f },
    )

    val surfaceStyleDemoControl = SurfaceStyleDemoControl(
        state = state.surfaceStyleDemoState,
        includeDisabledControls = includeDisabledControls,
    )

    val surfaceStyleDemoControls = Control.ControlColumn(
        name = "Surface",
        indent = true,
        controls = { surfaceStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = buildList<Control> {
        add(contentPaddingControl)
        if (includeMinWidthControl) add(minWidthControl)
        if (includeMinHeightControl) add(minHeightControl)
        add(surfaceStyleDemoControls)
    }.toPersistentList()
}

/** The flags are those of [ButtonStyleDemoControl]. */
@Stable
class TextButtonStyleDemoControl(
    val state: TextButtonStyleDemoState,
    includeDisabledControls: Boolean = true,
    includeMinWidthControl: Boolean = true,
) {
    val buttonStyleDemoControl = ButtonStyleDemoControl(
        state = state.buttonStyleDemoState,
        includeDisabledControls = includeDisabledControls,
        includeMinWidthControl = includeMinWidthControl,
    )

    val buttonStyleDemoControls = Control.ControlColumn(
        name = "Button",
        indent = true,
        controls = { buttonStyleDemoControl.controls },
    )

    val textStyleDemoControl = TextStyleDemoControl(state = state.textStyleDemoState)

    val textStyleDemoControls = Control.ControlColumn(
        name = "Text style",
        indent = true,
        controls = { textStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = persistentListOf(
        buttonStyleDemoControls,
        textStyleDemoControls,
    )
}

@Preview
@Composable
private fun ButtonDemoPreview() {
    PaletteTheme {
        ButtonDemo()
    }
}
