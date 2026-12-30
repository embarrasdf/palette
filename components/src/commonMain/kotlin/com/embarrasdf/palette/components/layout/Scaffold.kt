package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.fastMaxOfOrNull
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.SurfaceStyle
import com.embarrasdf.palette.components.core.Text

data class ScaffoldStyle(
    val surfaceStyle: SurfaceStyle = SurfaceStyle(),
)

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    style: ScaffoldStyle = ScaffoldStyle(),
    topBar: @Composable () -> Unit = {},
    floatingAction: @Composable () -> Unit = {},
    navigationBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Surface(
        modifier = modifier,
        style = style.surfaceStyle,
    ) {
        // Layout top bar on top of content to center content whether or not top bar exists.
        // Pass constraints to content with top bar height removed to allow to respect or ignore.
        SubcomposeLayout { constraints ->
            // A scaffold with a fixed size must not stretch its bars to that size.
            val barConstraints = constraints.copy(minWidth = 0, minHeight = 0)
            val topBarPlaceables = subcompose(slotId = ScaffoldComponents.TopBar, content = topBar).fastMap {
                it.measure(barConstraints)
            }
            val topBarHeight = topBarPlaceables.fastMaxOfOrNull { it.height } ?: 0

            val navigationBarPlaceables = subcompose(
                slotId = ScaffoldComponents.NavigationBar,
                content = navigationBar,
            ).fastMap {
                it.measure(barConstraints)
            }
            val navigationBarHeight = navigationBarPlaceables.fastMaxOfOrNull { it.height } ?: 0

            val floatingActionPlaceables = subcompose(
                slotId = ScaffoldComponents.FloatingAction,
            ) {
                // The navigation bar already covers the insets at the bottom of the window.
                Box(
                    modifier = Modifier
                        .consumeWindowInsets(PaddingValues(bottom = navigationBarHeight.toDp())),
                ) {
                    floatingAction()
                }
            }.fastMap {
                it.measure(barConstraints)
            }
            val floatingActionHeight = floatingActionPlaceables.fastMaxOfOrNull { it.height } ?: 0

            val contentPadding = PaddingValues(
                top = topBarHeight.toDp(),
                bottom = (navigationBarHeight + floatingActionHeight).toDp(),
            )
            val contentPlaceables = subcompose(ScaffoldComponents.Content) {
                // The bars, and so the content padding, already cover the insets at the top and bottom of the window.
                Box(
                    modifier = Modifier
                        .consumeWindowInsets(contentPadding),
                    propagateMinConstraints = true,
                ) {
                    content(contentPadding)
                }
            }.fastMap { it.measure(constraints) }

            layout(constraints.maxWidth, constraints.maxHeight) {
                contentPlaceables.fastForEach { it.place(0, 0) }
                topBarPlaceables.fastForEach { it.place(0, 0) }
                navigationBarPlaceables.fastForEach { it.place(0, constraints.maxHeight - it.height) }
                floatingActionPlaceables.fastForEach {
                    it.place(0, constraints.maxHeight - navigationBarHeight - it.height)
                }
            }
        }
    }
}

private enum class ScaffoldComponents {
    TopBar,
    FloatingAction,
    NavigationBar,
    Content,
}

@Preview
@Composable
private fun ScaffoldPreview() {
    Scaffold(
        topBar = { TopBar(title = { Text("Title") }) },
    ) { contentPadding ->
        Text(text = "Content", modifier = Modifier.padding(contentPadding))
    }
}
