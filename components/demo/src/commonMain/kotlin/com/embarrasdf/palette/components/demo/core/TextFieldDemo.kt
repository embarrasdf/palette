package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.allCaps
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.BorderStyle
import com.embarrasdf.palette.components.core.Icon
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextField
import com.embarrasdf.palette.components.core.TextFieldDecorationStyle
import com.embarrasdf.palette.components.core.TextFieldStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.layout.EdgeContentDemoState
import com.embarrasdf.palette.components.demo.layout.EdgeContentDemoStateSaver
import com.embarrasdf.palette.components.demo.layout.EdgeLayoutStyleDemoControl
import com.embarrasdf.palette.components.demo.layout.EdgeLayoutStyleDemoState
import com.embarrasdf.palette.components.demo.layout.EdgeLayoutStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.KeyboardCapitalizationSaver
import com.embarrasdf.palette.components.demo.util.KeyboardTypeSaver
import com.embarrasdf.palette.components.demo.util.onlyDigits
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.formats.core.format
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList

@Composable
fun TextFieldDemo(
    modifier: Modifier = Modifier,
    state: TextFieldDemoState = rememberTextFieldDemoState(),
    control: TextFieldDemoControl = rememberTextFieldDemoControl(state = state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        TextFieldDemo(
            state = state,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(vertical = PaletteTheme.semantic.dimension.spacing.medium),
        )
    }
}

@Composable
fun DemoScope.TextFieldDemo(
    modifier: Modifier = Modifier,
    state: TextFieldDemoState = rememberTextFieldDemoState(),
    control: TextFieldDemoControl = rememberTextFieldDemoControl(state = state),
) {
    SideEffect(maxWidth) {
        control.onSizeChanged(maxWidth)
    }

    val textFormat = state.textFieldStyleDemoState.textStyleDemoState.textStyle.format
    SideEffect(textFormat) {
        val currentText = state.textFieldState.text.toString()
        val formatted = textFormat.format(currentText)
        if (formatted != currentText) {
            state.textFieldState.edit {
                replace(start = 0, end = length, text = formatted)
            }
        }
    }

    TextField(
        state = state.textFieldState,
        style = state.textFieldStyleDemoState.textFieldStyle,
        enabled = state.enabled,
        lineLimits = when (state.lineLimits) {
            LineLimits.SingleLine -> TextFieldLineLimits.SingleLine
            LineLimits.Multiline -> TextFieldLineLimits.MultiLine(
                minHeightInLines = state.minHeightInLines,
                maxHeightInLines = state.maxHeightInLines,
            )
        },
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = state.keyboardType,
            autoCorrectEnabled = state.autoCorrectEnabled,
            capitalization = state.keyboardCapitalization,
            showKeyboardOnFocus = state.showKeyboardOnFocus,
        ),
        inputTransformation = when (state.inputTransformation) {
            InputTransformations.None -> null
            InputTransformations.AllCaps -> InputTransformation.allCaps(Locale.current)
            InputTransformations.OnlyDigits -> InputTransformation.onlyDigits()
        },
        modifier = modifier
            .width(state.width),
        leading = demoEdgeContent(Edge.Leading).takeIf { state.edgeContentState.isShown(Edge.Leading) },
        trailing = demoEdgeContent(Edge.Trailing).takeIf { state.edgeContentState.isShown(Edge.Trailing) },
        top = demoEdgeContent(Edge.Top).takeIf { state.edgeContentState.isShown(Edge.Top) },
        bottom = demoEdgeContent(Edge.Bottom).takeIf { state.edgeContentState.isShown(Edge.Bottom) },
    )
}

/** Sample edge content: icons beside the text, and a label above and supporting text below it. */
private fun demoEdgeContent(edge: Edge): @Composable () -> Unit = {
    when (edge) {
        Edge.Leading -> Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            style = PaletteTheme.component.core.icon,
        )
        Edge.Trailing -> Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = null,
            style = PaletteTheme.component.core.icon,
        )
        Edge.Top -> Text(text = "Label", style = PaletteTheme.component.core.text.labelSmall)
        Edge.Bottom -> Text(text = "Supporting text", style = PaletteTheme.component.core.text.labelSmall)
    }
}

private val keyboardTypes = persistentListOf(
    KeyboardType.Text,
    KeyboardType.Number,
    KeyboardType.Ascii,
    KeyboardType.Decimal,
    KeyboardType.Email,
    KeyboardType.NumberPassword,
    KeyboardType.Password,
    KeyboardType.Phone,
    KeyboardType.Unspecified,
    KeyboardType.Uri,
)

private val keyboardCapitalizations = persistentListOf(
    KeyboardCapitalization.Characters,
    KeyboardCapitalization.None,
    KeyboardCapitalization.Sentences,
    KeyboardCapitalization.Unspecified,
    KeyboardCapitalization.Words,
)

enum class LineLimits {
    SingleLine,
    Multiline,
}

enum class InputTransformations {
    None,
    AllCaps,
    OnlyDigits,
}

@Composable
fun rememberTextFieldDemoState(
    initialText: String = "Hello world",
    styleInitial: TextFieldStyle = textFieldDemoStyle(),
): TextFieldDemoState = rememberThemedSaveable(saver = TextFieldDemoStateSaver) {
    TextFieldDemoState(
        textFieldStyleDemoState = TextFieldStyleDemoState(
            styleInitial = styleInitial,
            demoTextFieldState = TextFieldState(initialText = initialText),
        ),
    )
}

/** The theme's [TextFieldStyle] with the larger text that text demos start with. */
@Composable
fun textFieldDemoStyle(): TextFieldStyle = PaletteTheme.component.core.textField.copy(
    textStyle = TextStyleDemoDefault.copy(color = PaletteTheme.semantic.color.onSurface),
)

@Stable
class TextFieldDemoState(
    initialText: String = "",
    maxWidthInitial: Dp = 0.dp,
    widthInitial: Dp = 200.dp,
    enabledInitial: Boolean = true,
    keyboardTypeInitial: KeyboardType = KeyboardType.Unspecified,
    keyboardCapitalizationInitial: KeyboardCapitalization = KeyboardCapitalization.Unspecified,
    autoCorrectEnabledInitial: Boolean = true,
    showKeyboardOnFocusInitial: Boolean = false,
    lineLimitsInitial: LineLimits = LineLimits.SingleLine,
    minHeightInLinesInitial: Int = 1,
    maxHeightInLinesInitial: Int = Int.MAX_VALUE,
    inputTransformationInitial: InputTransformations = InputTransformations.None,
    val textFieldStyleDemoState: TextFieldStyleDemoState = TextFieldStyleDemoState(
        textStyleDemoState = TextStyleDemoState(demoTextFieldState = TextFieldState(initialText = initialText)),
    ),
    val edgeContentState: EdgeContentDemoState = EdgeContentDemoState(shownEdgesInitial = emptySet()),
) {
    internal val textFieldState: TextFieldState
        get() = textFieldStyleDemoState.textStyleDemoState.demoTextFieldState

    val text = snapshotFlow { textFieldState.text.toString() }

    var maxWidth by mutableStateOf(maxWidthInitial)
        internal set
    var width by mutableStateOf(widthInitial)
        internal set

    var enabled by mutableStateOf(enabledInitial)
        internal set

    var keyboardType by mutableStateOf(keyboardTypeInitial)
        internal set
    var keyboardCapitalization by mutableStateOf(keyboardCapitalizationInitial)
        internal set
    var autoCorrectEnabled by mutableStateOf(autoCorrectEnabledInitial)
        internal set
    var showKeyboardOnFocus by mutableStateOf(showKeyboardOnFocusInitial)
        internal set

    var lineLimits by mutableStateOf(lineLimitsInitial)
        internal set
    var minHeightInLines by mutableIntStateOf(minHeightInLinesInitial)
        internal set
    var maxHeightInLines by mutableIntStateOf(maxHeightInLinesInitial)
        internal set

    var inputTransformation by mutableStateOf(inputTransformationInitial)
        internal set
}

private const val WidthKey = "width"
private const val MaxWidthKey = "maxWidth"
private const val EnabledKey = "enabled"
private const val TextFieldStyleDemoStateKey = "textFieldStyleDemoState"
private const val KeyboardTypeKey = "keyboardType"
private const val KeyboardCapitalizationKey = "keyboardCapitalization"
private const val AutoCorrectEnabledKey = "autoCorrectEnabled"
private const val ShowKeyboardOnFocusKey = "showKeyboardOnFocus"
private const val LineLimitsKey = "lineLimits"
private const val MinHeightInLinesKey = "minHeightInLines"
private const val MaxHeightInLinesKey = "maxHeightInLines"
private const val InputTransformationKey = "inputTransformation"
private const val EdgeContentKey = "edgeContent"

val TextFieldDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            WidthKey to value.width.value,
            MaxWidthKey to value.maxWidth.value,
            EnabledKey to value.enabled,
            TextFieldStyleDemoStateKey to save(
                value = value.textFieldStyleDemoState,
                saver = TextFieldStyleDemoStateSaver,
                scope = this,
            ),
            KeyboardTypeKey to save(value = value.keyboardType, saver = KeyboardTypeSaver, scope = this),
            KeyboardCapitalizationKey to save(
                value = value.keyboardCapitalization,
                saver = KeyboardCapitalizationSaver,
                scope = this,
            ),
            AutoCorrectEnabledKey to value.autoCorrectEnabled,
            ShowKeyboardOnFocusKey to value.showKeyboardOnFocus,
            LineLimitsKey to value.lineLimits.name,
            MinHeightInLinesKey to value.minHeightInLines,
            MaxHeightInLinesKey to value.maxHeightInLines,
            InputTransformationKey to value.inputTransformation.name,
            EdgeContentKey to save(value = value.edgeContentState, saver = EdgeContentDemoStateSaver, scope = this),
        )
    },
    restore = { map ->
        TextFieldDemoState(
            textFieldStyleDemoState = map.requireRestore(
                key = TextFieldStyleDemoStateKey,
                saver = TextFieldStyleDemoStateSaver,
            ),
            widthInitial = (map[WidthKey] as Float).dp,
            maxWidthInitial = (map[MaxWidthKey] as Float).dp,
            enabledInitial = map[EnabledKey] as Boolean,
            keyboardTypeInitial = map.requireRestore(key = KeyboardTypeKey, saver = KeyboardTypeSaver),
            keyboardCapitalizationInitial = map.requireRestore(
                key = KeyboardCapitalizationKey,
                saver = KeyboardCapitalizationSaver,
            ),
            autoCorrectEnabledInitial = map[AutoCorrectEnabledKey] as Boolean,
            showKeyboardOnFocusInitial = map[ShowKeyboardOnFocusKey] as Boolean,
            lineLimitsInitial = LineLimits.valueOf(map[LineLimitsKey] as String),
            minHeightInLinesInitial = map[MinHeightInLinesKey] as Int,
            maxHeightInLinesInitial = map[MaxHeightInLinesKey] as Int,
            inputTransformationInitial = InputTransformations.valueOf(map[InputTransformationKey] as String),
            edgeContentState = map.requireRestore(key = EdgeContentKey, saver = EdgeContentDemoStateSaver),
        )
    },
)

/** The editable values of a [TextFieldStyle]. Reusable by demos of components built on a text field. */
@Stable
class TextFieldStyleDemoState(
    contentPaddingInitial: PaddingValues = PaddingValues(),
    cursorColorInitial: Color = Color.Unspecified,
    disabledContentAlphaInitial: Float = 1f,
    val textStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
    val borderStyleDemoState: BorderStyleDemoState = BorderStyleDemoState(),
    val edgeLayoutStyleDemoState: EdgeLayoutStyleDemoState = EdgeLayoutStyleDemoState(),
) {
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var cursorColor by mutableStateOf(cursorColorInitial)
        internal set
    var disabledContentAlpha by mutableFloatStateOf(disabledContentAlphaInitial)
        internal set

    val textFieldStyle: TextFieldStyle
        get() = TextFieldStyle(
            textStyle = textStyleDemoState.textStyle,
            cursorBrush = SolidColor(cursorColor),
            decorationStyle = TextFieldDecorationStyle(
                borderStroke = BorderStroke(width = borderStyleDemoState.width, color = borderStyleDemoState.color),
                contentPadding = contentPadding,
                edgeLayoutStyle = edgeLayoutStyleDemoState.edgeLayoutStyle,
            ),
            disabledContentAlpha = disabledContentAlpha,
        )

    constructor(
        styleInitial: TextFieldStyle,
        demoTextFieldState: TextFieldState = TextFieldState(),
    ) : this(
        contentPaddingInitial = styleInitial.decorationStyle.contentPadding,
        cursorColorInitial = styleInitial.cursorBrush.solidColor,
        disabledContentAlphaInitial = styleInitial.disabledContentAlpha,
        textStyleDemoState = TextStyleDemoState(
            textStyleInitial = styleInitial.textStyle,
            demoTextFieldState = demoTextFieldState,
        ),
        borderStyleDemoState = BorderStyleDemoState(
            borderStyleInitial = BorderStyle(
                width = styleInitial.decorationStyle.borderStroke.width,
                color = styleInitial.decorationStyle.borderStroke.brush.solidColor,
            ),
        ),
        edgeLayoutStyleDemoState = EdgeLayoutStyleDemoState(styleInitial.decorationStyle.edgeLayoutStyle),
    )
}

private val Brush.solidColor: Color
    get() = (this as? SolidColor)?.value ?: Color.Unspecified

private const val ContentPaddingKey = "contentPadding"
private const val CursorColorKey = "cursorColor"
private const val DisabledContentAlphaKey = "disabledContentAlpha"
private const val TextStyleDemoStateKey = "textStyleDemoState"
private const val BorderStyleDemoStateKey = "borderStyleDemoState"
private const val EdgeLayoutStyleDemoStateKey = "edgeLayoutStyleDemoState"

val TextFieldStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            CursorColorKey to save(value = value.cursorColor, saver = ColorSaver, scope = this),
            DisabledContentAlphaKey to value.disabledContentAlpha,
            TextStyleDemoStateKey to save(
                value = value.textStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
            BorderStyleDemoStateKey to save(
                value = value.borderStyleDemoState,
                saver = BorderStyleDemoStateSaver,
                scope = this,
            ),
            EdgeLayoutStyleDemoStateKey to save(
                value = value.edgeLayoutStyleDemoState,
                saver = EdgeLayoutStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        TextFieldStyleDemoState(
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            cursorColorInitial = map.requireRestore(key = CursorColorKey, saver = ColorSaver),
            disabledContentAlphaInitial = map[DisabledContentAlphaKey] as Float,
            textStyleDemoState = map.requireRestore(key = TextStyleDemoStateKey, saver = TextStyleDemoStateSaver),
            borderStyleDemoState = map.requireRestore(key = BorderStyleDemoStateKey, saver = BorderStyleDemoStateSaver),
            edgeLayoutStyleDemoState = map.requireRestore(
                key = EdgeLayoutStyleDemoStateKey,
                saver = EdgeLayoutStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberTextFieldDemoControl(state: TextFieldDemoState = rememberTextFieldDemoState()) =
    remember(state) { TextFieldDemoControl(state) }

@Stable
class TextFieldDemoControl(
    val state: TextFieldDemoState,
) {
    val textFieldControl = Control.TextField(
        name = "Text",
        textFieldState = state.textFieldState,
        includeLabel = false,
    )

    val textFieldStyleDemoControl = TextFieldStyleDemoControl(state = state.textFieldStyleDemoState)

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { textFieldStyleDemoControl.controls },
    )

    val widthControl = Control.Slider(
        name = "Width",
        value = { state.width.value },
        onValueChange = {
            state.width = it.dp
        },
        valueRange = { 0f..state.maxWidth.value },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = {
            state.enabled = it
        },
    )

    val keyboardTypeControl = Control.Dropdown(
        name = "Keyboard type",
        values = {
            keyboardTypes.map {
                Control.Dropdown.DropdownItem(
                    name = it.toString(),
                    value = it,
                )
            }.toImmutableList()
        },
        selectedIndex = { keyboardTypes.indexOf(state.keyboardType) },
        onValueChange = {
            state.keyboardType = keyboardTypes[it]
        },
    )

    val keyboardCapitalizationControl = Control.Dropdown(
        name = "Keyboard capitalization",
        values = {
            keyboardCapitalizations.map {
                Control.Dropdown.DropdownItem(
                    name = it.toString(),
                    value = it,
                )
            }.toImmutableList()
        },
        selectedIndex = { keyboardCapitalizations.indexOf(state.keyboardCapitalization) },
        onValueChange = {
            state.keyboardCapitalization = keyboardCapitalizations[it]
        },
    )

    val autoCorrectEnabledControl = Control.Toggle(
        name = "Auto-correct",
        value = { state.autoCorrectEnabled },
        onValueChange = { state.autoCorrectEnabled = it },
    )

    val showKeyboardOnFocusControl = Control.Toggle(
        name = "Show keyboard on focus",
        value = { state.showKeyboardOnFocus },
        onValueChange = { state.showKeyboardOnFocus = it },
    )

    val lineLimitsControl = enumControl(
        name = "Line limits",
        values = { LineLimits.entries },
        selectedValue = { state.lineLimits },
        onValueChange = { state.lineLimits = it },
    )

    val minHeightInLinesControl = Control.Slider(
        name = "Min height in lines",
        value = { state.minHeightInLines.toFloat() },
        onValueChange = { state.minHeightInLines = it.toInt() },
        valueRange = {
            val max = if (state.maxHeightInLines == Int.MAX_VALUE) 100 else state.maxHeightInLines
            1f..max.toFloat()
        },
    )

    val maxHeightInLinesControl = Control.Slider(
        name = "Max height in lines",
        value = {
            if (state.maxHeightInLines == Int.MAX_VALUE) 100f else state.maxHeightInLines.toFloat()
        },
        onValueChange = { state.maxHeightInLines = if (it >= 100f) Int.MAX_VALUE else it.toInt() },
        valueRange = { state.minHeightInLines.toFloat()..100f },
    )

    val inputTransformationControl = enumControl(
        name = "Input Transformations",
        values = { InputTransformations.entries },
        selectedValue = { state.inputTransformation },
        onValueChange = { state.inputTransformation = it },
    )

    val keyboardControls = persistentListOf(
        keyboardTypeControl,
        keyboardCapitalizationControl,
        autoCorrectEnabledControl,
        showKeyboardOnFocusControl,
    )

    val lineControls
        get() = if (state.lineLimits == LineLimits.Multiline) {
            persistentListOf(
                lineLimitsControl,
                minHeightInLinesControl,
                maxHeightInLinesControl,
            )
        } else {
            persistentListOf(
                lineLimitsControl,
            )
        }

    val edgeLayoutStyleDemoControl = EdgeLayoutStyleDemoControl(
        state = state.textFieldStyleDemoState.edgeLayoutStyleDemoState,
        edgeContentState = state.edgeContentState,
    )

    val edgeContentControls = Control.ControlColumn(
        name = "Edge content",
        indent = true,
        expandedInitial = false,
        controls = { edgeLayoutStyleDemoControl.controls },
    )

    val controls
        get() = buildList<Control> {
            add(textFieldControl)
            add(styleControls)
            add(widthControl)
            add(enabledControl)
            add(edgeContentControls)
            addAll(keyboardControls)
            addAll(lineControls)
            add(inputTransformationControl)
        }.toPersistentList()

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

/**
 * Controls for a [TextFieldStyleDemoState], except its edge layout, which a demo with edge content edits with an
 * [EdgeLayoutStyleDemoControl]. Leave out [includeDecorationControls] when the component draws its own decoration.
 */
@Stable
class TextFieldStyleDemoControl(
    val state: TextFieldStyleDemoState,
    includeDecorationControls: Boolean = true,
) {
    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val cursorColorControl = Control.Color(
        name = "Cursor color",
        color = { state.cursorColor },
        onColorChange = { state.cursorColor = it },
    )

    val disabledContentAlphaControl = Control.Slider(
        name = "Disabled content alpha",
        value = { state.disabledContentAlpha },
        onValueChange = { state.disabledContentAlpha = it },
    )

    val borderStyleDemoControl = BorderStyleDemoControl(state = state.borderStyleDemoState)

    val borderStyleDemoControls = Control.ControlColumn(
        name = "Border",
        indent = true,
        controls = { borderStyleDemoControl.controls },
    )

    val textStyleDemoControl = TextStyleDemoControl(state = state.textStyleDemoState)

    val textStyleDemoControls = Control.ControlColumn(
        name = "Text style",
        indent = true,
        controls = { textStyleDemoControl.controls },
    )

    val controls: PersistentList<Control> = buildList {
        if (includeDecorationControls) add(contentPaddingControl)
        add(cursorColorControl)
        add(disabledContentAlphaControl)
        if (includeDecorationControls) add(borderStyleDemoControls)
        add(textStyleDemoControls)
    }.toPersistentList()
}

@Preview
@Composable
private fun TextFieldDemoPreview() {
    PaletteTheme {
        TextFieldDemo()
    }
}
