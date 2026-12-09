package com.embarrasdf.palette.app.theme.semantic.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.components.layout.EdgeLayout
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.DemoList
import com.embarrasdf.palette.theme.components.layout.Scaffold
import com.embarrasdf.palette.theme.control.ThemeController
import com.embarrasdf.palette.theme.control.ThemeState
import com.embarrasdf.palette.theme.control.rememberThemeController
import com.embarrasdf.palette.theme.semantic.layout.EdgeSlotToken
import com.embarrasdf.palette.theme.semantic.layout.EdgeSlotTokenSet
import com.embarrasdf.palette.theme.semantic.layout.tokenSet
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun LayoutScreen(
    themeController: ThemeController,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberLayoutScreenState(themeState = themeController)
    val control = rememberLayoutScreenControl(state = state, themeController = themeController)

    Scaffold(
        topBar = {
            DemoTopBar(
                title = "Layout",
                onNavigateUp = onNavigateUp,
                onThemeClick = {},
                actions = {},
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        DemoList(
            items = EdgeSlotToken.entries.toList(),
            controls = control.controls,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) { token ->
            EdgeSlotDemo(token = token)
        }
    }
}

/** Shows [token]'s slot style on the edges it's meant for: beside the content, or above and below it. */
@Composable
fun EdgeSlotDemo(
    token: EdgeSlotToken,
    modifier: Modifier = Modifier,
) {
    val slotStyle = PaletteTheme.semantic.layout.edgeSlot[token]
    val outline = PaletteTheme.semantic.color.outline
    val textStyle = PaletteTheme.component.core.text.bodyMedium
    val edgeContent: @Composable () -> Unit = {
        Box(modifier = Modifier.size(EdgeContentSize).border(width = 1.dp, color = outline))
    }
    val isInline = token == EdgeSlotToken.Inline
    EdgeLayout(
        style = EdgeLayoutStyle(
            leading = slotStyle,
            trailing = slotStyle,
            top = slotStyle,
            bottom = slotStyle,
        ),
        leading = edgeContent.takeIf { isInline },
        trailing = edgeContent.takeIf { isInline },
        top = edgeContent.takeIf { !isInline },
        bottom = edgeContent.takeIf { !isInline },
        modifier = modifier.width(DemoWidth),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .border(width = 1.dp, color = PaletteTheme.semantic.color.primary)
                .padding(PaletteTheme.semantic.dimension.spacing.medium),
        ) {
            Text(text = token.name, style = textStyle)
        }
    }
}

private val EdgeContentSize = 24.dp
private val DemoWidth = 240.dp

@Composable
fun rememberLayoutScreenState(themeState: ThemeState): LayoutScreenState =
    remember(themeState) { LayoutScreenState(themeState = themeState) }

@Stable
class LayoutScreenState(
    val themeState: ThemeState,
) {
    fun tokenSet(token: EdgeSlotToken): EdgeSlotTokenSet = token.tokenSet(themeState.semantic.layout)
}

@Composable
fun rememberLayoutScreenControl(
    state: LayoutScreenState,
    themeController: ThemeController,
): LayoutScreenControl = remember(state, themeController) {
    LayoutScreenControl(state = state, themeController = themeController)
}

@Stable
class LayoutScreenControl(
    val state: LayoutScreenState,
    val themeController: ThemeController,
) {
    val controls: PersistentList<Control> = EdgeSlotToken.entries.map { token ->
        fun setTokenSet(tokenSet: EdgeSlotTokenSet) {
            themeController.updateSemantic { it.copy(layout = it.layout.withEdgeSlot(token, tokenSet)) }
        }
        Control.ControlColumn(
            name = token.name,
            expandedInitial = true,
            controls = {
                persistentListOf(
                    enumControl(
                        name = "Alignment",
                        values = { EdgeAlignment.entries },
                        selectedValue = { state.tokenSet(token).alignment },
                        onValueChange = { setTokenSet(state.tokenSet(token).copy(alignment = it)) },
                    ),
                    enumControl(
                        name = "Spacing",
                        values = { SpacingToken.entries },
                        selectedValue = { state.tokenSet(token).spacing },
                        onValueChange = { setTokenSet(state.tokenSet(token).copy(spacing = it)) },
                    ),
                )
            },
        )
    }.toPersistentList()
}

@Preview
@Composable
private fun Preview() {
    PaletteTheme {
        LayoutScreen(
            themeController = rememberThemeController(),
            onNavigateUp = {},
        )
    }
}
