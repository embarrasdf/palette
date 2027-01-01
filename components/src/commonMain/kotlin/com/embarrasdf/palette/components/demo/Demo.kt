package com.embarrasdf.palette.components.demo

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.movableContentWithReceiverOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.HorizontalDivider
import com.embarrasdf.palette.components.core.HorizontalDividerStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.VerticalDivider
import com.embarrasdf.palette.components.core.VerticalDividerStyle
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.Controls
import com.embarrasdf.palette.components.demo.control.ControlsStyle
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

data class DemoStyle(
    val controlsStyle: ControlsStyle = ControlsStyle(),
    val horizontalDividerStyle: HorizontalDividerStyle = HorizontalDividerStyle(),
    val verticalDividerStyle: VerticalDividerStyle = VerticalDividerStyle(),
    val contentPadding: PaddingValues = PaddingValues(16.dp),
    val controlsMaxSize: Dp = 300.dp,
)

@Stable
interface DemoScope : BoxWithConstraintsScope

private class DemoScopeImpl(
    val boxWithConstraintsScope: BoxWithConstraintsScope,
) : DemoScope, BoxWithConstraintsScope by boxWithConstraintsScope

@Composable
fun Demo(
    modifier: Modifier = Modifier,
    style: DemoStyle = DemoStyle(),
    controls: PersistentList<Control> = persistentListOf(),
    content: @Composable DemoScope.() -> Unit,
) {
    // The content moves between the portrait and landscape layouts; keep its state when it does.
    val movableContent = remember(content) { movableContentWithReceiverOf(content) }
    BoxWithConstraints(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        if (minWidth < minHeight) {
            Column(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .then(
                            if (controls.isNotEmpty()) {
                                // The controls are between the content and the bottom of the window.
                                Modifier.consumeWindowInsets(
                                    WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom),
                                )
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    val scope = DemoScopeImpl(this)
                    scope.movableContent()
                }
                if (controls.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.fillMaxWidth(), style = style.horizontalDividerStyle)
                    Controls(
                        controls = controls,
                        style = style.controlsStyle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = style.controlsMaxSize)
                            .verticalScroll(rememberScrollState())
                            .padding(style.contentPadding)
                            .navigationBarsPadding(),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                // The content's constraints are those of the area beside the controls, not of the whole demo.
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                ) {
                    val scope = DemoScopeImpl(this)
                    scope.movableContent()
                }
                if (controls.isNotEmpty()) {
                    VerticalDivider(modifier = Modifier.fillMaxHeight(), style = style.verticalDividerStyle)
                    Controls(
                        controls = controls,
                        style = style.controlsStyle,
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = style.controlsMaxSize)
                            .verticalScroll(rememberScrollState())
                            .padding(style.contentPadding)
                            .navigationBarsPadding(),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DemoPreview() {
    Demo(
        controls = persistentListOf(
            Control.Toggle(name = "Enabled", value = { true }, onValueChange = {}),
        ),
    ) {
        Text("Content")
    }
}
