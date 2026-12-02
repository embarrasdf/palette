package com.embarrasdf.palette.app.theme.semantic.typography

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.core.fontFamilyControl
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.formats.core.TextFormat
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.layout.BoxWithLabel
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.primitive.FontStyle
import com.embarrasdf.palette.theme.primitive.FontWeight
import com.embarrasdf.palette.theme.semantic.typography.TypographyToken
import com.embarrasdf.palette.theme.semantic.typography.TypographyTokenSet
import com.embarrasdf.palette.theme.semantic.typography.toComposeTextStyle
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.toPersistentList

@Composable
fun TypographyScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberTypographyScreenState(themeState = themeController)
    val launchFontImport = rememberFontImportLauncher(
        themeController = themeController,
        onResult = { state.importStatus = it.toStatusMessage() },
    )
    val control = rememberTypographyScreenControl(
        state = state,
        themeController = themeController,
        onImportFontsClick = launchFontImport,
    )

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Typography",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            state.importStatus?.let { status ->
                Text(
                    text = status,
                    style = PaletteTheme.component.core.text.labelSmall,
                    modifier = Modifier.padding(16.dp),
                )
            }
            TypographyList(
                state = state,
                control = control,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

@Composable
private fun TypographyList(
    state: TypographyScreenState,
    control: TypographyScreenControl,
    modifier: Modifier = Modifier,
) {
    DemoList(
        items = TypographyToken.entries.toList(),
        controls = control.controls,
        modifier = modifier,
    ) { token ->
        BoxWithLabel(
            label = token.name,
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Text(
                text = state.text,
                style = TextStyle(
                    composeTextStyle = token.toComposeTextStyle().copy(
                        color = PaletteTheme.semantic.color.onSurface,
                    ),
                    format = TextFormat(),
                ),
            )
        }
    }
}

@Composable
fun rememberTypographyScreenState(
    themeState: ThemeState,
    initialText: String = "Sphinx of black quartz, judge my vow",
): TypographyScreenState {
    val textFieldState = rememberTextFieldState(initialText = initialText)
    return rememberSaveable(
        themeState,
        saver = typographyScreenStateSaver(themeState),
    ) {
        TypographyScreenState(
            themeState = themeState,
            textFieldState = textFieldState,
        )
    }
}

@Stable
class TypographyScreenState(
    val themeState: ThemeState,
    val textFieldState: TextFieldState,
) {
    val text: String
        get() = textFieldState.text.toString()

    /** Feedback from the last font import, if any. */
    var importStatus: String? by mutableStateOf(null)

    fun tokenSet(token: TypographyToken): TypographyTokenSet = themeState.semantic.typography.tokens.getValue(token)
}

private const val TextFieldKey = "textField"

fun typographyScreenStateSaver(themeState: ThemeState) = mapSaverSafe(
    save = { state ->
        mapOf(
            TextFieldKey to save(
                value = state.textFieldState,
                saver = TextFieldState.Saver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        TypographyScreenState(
            themeState = themeState,
            textFieldState = map.requireRestore(key = TextFieldKey, saver = TextFieldState.Saver),
        )
    },
)

@Composable
fun rememberTypographyScreenControl(
    state: TypographyScreenState,
    themeController: ThemeController,
    onImportFontsClick: () -> Unit,
): TypographyScreenControl {
    val currentOnImportFontsClick by rememberUpdatedState(onImportFontsClick)
    return remember(state, themeController) {
        TypographyScreenControl(
            state = state,
            themeController = themeController,
            onImportFontsClick = { currentOnImportFontsClick() },
        )
    }
}

@Stable
class TypographyScreenControl(
    val state: TypographyScreenState,
    val themeController: ThemeController,
    onImportFontsClick: () -> Unit,
) {
    private val importFontsControl = Control.Button(
        name = "Import fonts (.ttf, .otf)",
        onClick = onImportFontsClick,
    )

    private val textFieldControl = Control.TextField(
        name = "Sample text",
        includeLabel = false,
        textFieldState = state.textFieldState,
    )

    private val tokenControls: List<Control.ControlColumn> =
        TypographyToken.entries.map { makeControlForToken(it) }

    val controls: PersistentList<Control> = buildList<Control> {
        add(textFieldControl)
        add(importFontsControl)
        addAll(tokenControls)
    }.toPersistentList()

    private fun makeControlForToken(token: TypographyToken): Control.ControlColumn {
        val fontFamilyControl = fontFamilyControl(
            values = { themeController.availableFontFamilies },
            selectedValue = { state.tokenSet(token).fontFamily },
            onValueChange = { fontFamily ->
                updateTokenSet(token) { it.copy(fontFamily = fontFamily) }
            },
        )
        val fontWeightControl = enumControl(
            name = "Font weight",
            values = { FontWeight.entries },
            selectedValue = { state.tokenSet(token).fontWeight },
            onValueChange = { fontWeight ->
                updateTokenSet(token) { it.copy(fontWeight = fontWeight) }
            },
        )
        val fontStyleControl = enumControl(
            name = "Font style",
            values = { FontStyle.entries },
            selectedValue = { state.tokenSet(token).fontStyle },
            onValueChange = { fontStyle ->
                updateTokenSet(token) { it.copy(fontStyle = fontStyle) }
            },
        )
        val metricControls = makeMetricControls(token)
        return Control.ControlColumn(
            name = token.name,
            controls = {
                buildList<Control> {
                    add(fontFamilyControl)
                    add(fontWeightControl)
                    add(fontStyleControl)
                    addAll(metricControls)
                }.toPersistentList()
            },
            indent = true,
            expandedInitial = false,
        )
    }

    private fun makeMetricControls(token: TypographyToken): List<Control> {
        val fontSizeControl = Control.Slider(
            name = "Font size",
            value = { state.tokenSet(token).fontSize.value },
            onValueChange = { size ->
                updateTokenSet(token) { it.copy(fontSize = size.sp) }
            },
            valueRange = { 8f..96f },
            stepIncrement = 1f,
        )
        val lineHeightControl = Control.Slider(
            name = "Line height",
            value = { state.tokenSet(token).lineHeight.value },
            onValueChange = { lineHeight ->
                updateTokenSet(token) { it.copy(lineHeight = lineHeight.sp) }
            },
            valueRange = { 8f..96f },
            stepIncrement = 1f,
        )
        val letterSpacingControl = Control.Slider(
            name = "Letter spacing",
            value = { state.tokenSet(token).letterSpacing.value },
            onValueChange = { letterSpacing ->
                updateTokenSet(token) { it.copy(letterSpacing = letterSpacing.sp) }
            },
            valueRange = { -1f..2f },
            stepIncrement = 0.1f,
        )
        return listOf(
            fontSizeControl,
            lineHeightControl,
            letterSpacingControl,
        )
    }

    private fun updateTokenSet(
        token: TypographyToken,
        transform: (TypographyTokenSet) -> TypographyTokenSet,
    ) {
        themeController.updateSemantic {
            val current = it.typography.tokens.getValue(token)
            it.copy(
                typography = it.typography.withTokenSet(
                    token = token,
                    tokenSet = transform(current),
                ),
            )
        }
    }
}
