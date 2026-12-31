package com.embarrasdf.palette.components.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.MutableWindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.onConsumedWindowInsetsChanged
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.control.Control
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

data class DemoListStyle(
    val demoStyle: DemoStyle = DemoStyle(),
    val itemSpacing: Dp = 24.dp,
    val contentPadding: PaddingValues = PaddingValues(16.dp),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> DemoList(
    items: List<T>,
    controls: PersistentList<Control>,
    modifier: Modifier = Modifier,
    style: DemoListStyle = DemoListStyle(),
    key: ((item: T) -> Any)? = null,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(
        space = style.itemSpacing,
        alignment = Alignment.CenterVertically,
    ),
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable DemoScope.(T) -> Unit,
) {
    Demo(
        controls = controls,
        style = style.demoStyle,
        modifier = modifier,
    ) {
        // Without controls below it, the list reaches the bottom of the window.
        val navigationBars = WindowInsets.navigationBars
        val unconsumedNavigationBars = remember(navigationBars) { MutableWindowInsets(navigationBars) }
        LazyColumn(
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            contentPadding = rememberContentPadding(
                contentPadding = style.contentPadding,
                insets = unconsumedNavigationBars,
            ),
            modifier = Modifier
                .onConsumedWindowInsetsChanged { consumed ->
                    unconsumedNavigationBars.insets = navigationBars.exclude(consumed)
                }
                .fillMaxHeight()
                .align(Alignment.Center),
        ) {
            items(
                items = items,
                key = key,
            ) { item ->
                content(item)
            }
        }
    }
}

/** Reads [insets] when the list is measured, so that the list never draws with the wrong padding first. */
@Composable
private fun rememberContentPadding(
    contentPadding: PaddingValues,
    insets: WindowInsets,
): PaddingValues {
    val density = LocalDensity.current
    return remember(contentPadding, insets, density) {
        object : PaddingValues by contentPadding {
            override fun calculateBottomPadding(): Dp =
                contentPadding.calculateBottomPadding() + with(density) { insets.getBottom(this).toDp() }
        }
    }
}

@Preview
@Composable
private fun DemoListPreview() {
    DemoList(
        items = listOf("First", "Second"),
        controls = persistentListOf(
            Control.Toggle(name = "Enabled", value = { true }, onValueChange = {}),
        ),
    ) { item ->
        Text(item)
    }
}
