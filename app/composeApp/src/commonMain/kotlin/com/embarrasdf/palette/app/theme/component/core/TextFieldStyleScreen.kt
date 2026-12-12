package com.embarrasdf.palette.app.theme.component.core

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextField
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.layout.EdgeContentDemoControl
import com.embarrasdf.palette.components.demo.layout.EdgeContentDemoState
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.TextFieldDecorationTokenSet
import com.embarrasdf.palette.theme.component.core.TextFieldStyleToken
import com.embarrasdf.palette.theme.component.core.TextFieldStyleTokenSet
import com.embarrasdf.palette.theme.component.core.TextStyleToken
import com.embarrasdf.palette.theme.component.core.resolve
import com.embarrasdf.palette.theme.component.layout.EdgeLayoutStyleTokenSet
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.demo.control.spacingTokenPaddingControls
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.layout.InlineSlotToken
import com.embarrasdf.palette.theme.semantic.layout.StackedSlotToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun TextFieldStyleScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberTextFieldStyleScreenState(themeState = themeController)
    val control = rememberTextFieldStyleScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Text field style",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        DemoList(
            items = TextFieldStyleToken.entries,
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { token ->
            val labelStyle = PaletteTheme.component.core.text.labelSmall
            fun edgeLabel(
                edge: Edge,
                text: String,
            ): (@Composable () -> Unit)? = if (state.edgeContentState.isShown(edge)) {
                { Text(text = text, style = labelStyle) }
            } else {
                null
            }
            TextField(
                state = rememberTextFieldState(initialText = token.name),
                style = token.resolve(),
                modifier = Modifier.width(DemoWidth),
                leading = edgeLabel(edge = Edge.Leading, text = "Leading"),
                trailing = edgeLabel(edge = Edge.Trailing, text = "Trailing"),
                top = edgeLabel(edge = Edge.Top, text = "Label"),
                bottom = edgeLabel(edge = Edge.Bottom, text = "Supporting text"),
            )
        }
    }
}

private val DemoWidth = 240.dp

@Composable
fun rememberTextFieldStyleScreenState(themeState: ThemeState): TextFieldStyleScreenState =
    remember(themeState) { TextFieldStyleScreenState(themeState = themeState) }

@Stable
class TextFieldStyleScreenState(
    val themeState: ThemeState,
    val edgeContentState: EdgeContentDemoState = EdgeContentDemoState(),
) {
    fun tokenSet(token: TextFieldStyleToken): TextFieldStyleTokenSet = themeState.component.textField.getValue(token)
}

@Composable
fun rememberTextFieldStyleScreenControl(
    state: TextFieldStyleScreenState,
    themeController: ThemeController,
): TextFieldStyleScreenControl = remember(state, themeController) {
    TextFieldStyleScreenControl(state = state, themeController = themeController)
}

@Stable
class TextFieldStyleScreenControl(
    val state: TextFieldStyleScreenState,
    val themeController: ThemeController,
) {
    val edgeContentControl = EdgeContentDemoControl(state.edgeContentState)

    val edgeContentControls = Control.ControlColumn(
        name = "Edge content",
        indent = true,
        expandedInitial = true,
        controls = { edgeContentControl.controls },
    )

    val controls: PersistentList<Control> = (
        listOf<Control>(edgeContentControls) +
            TextFieldStyleToken.entries.map { token ->
                makeControlForToken(token = token, state = state, themeController = themeController)
            }
        ).toPersistentList()
}

private fun makeControlForToken(
    token: TextFieldStyleToken,
    state: TextFieldStyleScreenState,
    themeController: ThemeController,
): Control {
    fun tokenSet() = state.tokenSet(token)
    fun setTokenSet(value: TextFieldStyleTokenSet) {
        themeController.updateComponent { it.copy(textField = it.textField + (token to value)) }
    }
    fun decoration() = tokenSet().decoration
    fun setDecoration(value: TextFieldDecorationTokenSet) = setTokenSet(tokenSet().copy(decoration = value))

    return Control.ControlColumn(
        name = token.name,
        expandedInitial = true,
        controls = {
            persistentListOf(
                enumControl(
                    name = "Text style",
                    values = { TextStyleToken.entries },
                    selectedValue = { tokenSet().textStyle },
                    onValueChange = { setTokenSet(tokenSet().copy(textStyle = it)) },
                ),
                enumControl(
                    name = "Cursor color",
                    values = { ColorToken.entries },
                    selectedValue = { tokenSet().cursorColor },
                    onValueChange = { setTokenSet(tokenSet().copy(cursorColor = it)) },
                ),
                enumControl(
                    name = "Border color",
                    values = { ColorToken.entries },
                    selectedValue = { decoration().borderColor },
                    onValueChange = { setDecoration(decoration().copy(borderColor = it)) },
                ),
                Control.Slider(
                    name = "Border width",
                    value = { decoration().borderWidth.value },
                    onValueChange = { setDecoration(decoration().copy(borderWidth = it.dp)) },
                    valueRange = { 0f..MaxBorderWidth },
                ),
                spacingTokenPaddingControls(
                    name = "Content padding",
                    value = { decoration().contentPadding },
                    onValueChange = { setDecoration(decoration().copy(contentPadding = it)) },
                ),
                edgeSlotControls(
                    value = { decoration().edgeLayout },
                    onValueChange = { setDecoration(decoration().copy(edgeLayout = it)) },
                ),
            )
        },
    )
}

private fun edgeSlotControls(
    value: () -> EdgeLayoutStyleTokenSet,
    onValueChange: (EdgeLayoutStyleTokenSet) -> Unit,
): Control {
    val controls = persistentListOf<Control>(
        enumControl(
            name = "Leading",
            values = { InlineSlotToken.entries },
            selectedValue = { value().leading },
            onValueChange = { onValueChange(value().copy(leading = it)) },
        ),
        enumControl(
            name = "Trailing",
            values = { InlineSlotToken.entries },
            selectedValue = { value().trailing },
            onValueChange = { onValueChange(value().copy(trailing = it)) },
        ),
        enumControl(
            name = "Top",
            values = { StackedSlotToken.entries },
            selectedValue = { value().top },
            onValueChange = { onValueChange(value().copy(top = it)) },
        ),
        enumControl(
            name = "Bottom",
            values = { StackedSlotToken.entries },
            selectedValue = { value().bottom },
            onValueChange = { onValueChange(value().copy(bottom = it)) },
        ),
    )
    return Control.ControlColumn(
        name = "Edge slots",
        indent = true,
        controls = { controls },
    )
}

private const val MaxBorderWidth = 8f

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        TextFieldStyleScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}
