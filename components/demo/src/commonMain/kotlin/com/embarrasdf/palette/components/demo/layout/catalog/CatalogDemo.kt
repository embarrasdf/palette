package com.embarrasdf.palette.components.demo.layout.catalog

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.TextStyleDemoControl
import com.embarrasdf.palette.components.demo.core.TextStyleDemoState
import com.embarrasdf.palette.components.demo.core.TextStyleDemoStateSaver
import com.embarrasdf.palette.components.layout.catalog.Catalog
import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import com.embarrasdf.palette.components.layout.catalog.CatalogStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun CatalogDemo(
    modifier: Modifier = Modifier,
    state: CatalogDemoState = rememberCatalogDemoState(),
    control: CatalogDemoControl = rememberCatalogDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        CatalogDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.CatalogDemo(
    modifier: Modifier = Modifier,
    state: CatalogDemoState = rememberCatalogDemoState(),
) {
    Catalog(
        items = CatalogDemoItem.entries,
        onItemClick = {},
        style = PaletteTheme.component.layout.catalog.copy(
            itemSpacing = state.itemSpacing,
            itemTextStyle = state.itemTextStyleDemoState.textStyle,
        ),
        contentPadding = state.contentPadding,
        modifier = modifier,
    )
}

private enum class CatalogDemoItem : CatalogItem {
    First,
    Second,
    Third,
    Fourth,
    ;

    override val title = this.name
}

@Composable
fun rememberCatalogDemoState(
    styleInitial: CatalogStyle = PaletteTheme.component.layout.catalog,
    contentPaddingInitial: PaddingValues = PaddingValues(PaletteTheme.semantic.dimension.spacing.medium),
): CatalogDemoState = rememberSaveable(saver = CatalogDemoStateSaver) {
    CatalogDemoState(
        contentPaddingInitial = contentPaddingInitial,
        itemSpacingInitial = styleInitial.itemSpacing,
        itemTextStyleDemoState = TextStyleDemoState(textStyleInitial = styleInitial.itemTextStyle),
    )
}

@Stable
class CatalogDemoState(
    contentPaddingInitial: PaddingValues = PaddingValues(),
    itemSpacingInitial: Dp = 16.dp,
    val itemTextStyleDemoState: TextStyleDemoState = TextStyleDemoState(),
) {
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var itemSpacing by mutableStateOf(itemSpacingInitial)
        internal set
}

private const val ContentPaddingKey = "contentPadding"
private const val ItemSpacingKey = "itemSpacing"
private const val ItemTextStyleDemoStateKey = "itemTextStyleDemoState"

val CatalogDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            ItemSpacingKey to value.itemSpacing.value,
            ItemTextStyleDemoStateKey to save(
                value = value.itemTextStyleDemoState,
                saver = TextStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        CatalogDemoState(
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            itemSpacingInitial = (map[ItemSpacingKey] as Float).dp,
            itemTextStyleDemoState = map.requireRestore(
                key = ItemTextStyleDemoStateKey,
                saver = TextStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberCatalogDemoControl(state: CatalogDemoState = rememberCatalogDemoState()): CatalogDemoControl =
    remember(state) { CatalogDemoControl(state) }

@Stable
class CatalogDemoControl(
    val state: CatalogDemoState,
) {
    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val itemSpacingControl = Control.Slider(
        name = "Item spacing",
        value = { state.itemSpacing.value },
        onValueChange = { state.itemSpacing = it.dp },
        valueRange = { 0f..64f },
    )

    val itemTextStyleDemoControl = TextStyleDemoControl(state = state.itemTextStyleDemoState)

    val itemTextStyleDemoControls = Control.ControlColumn(
        name = "Item text style",
        indent = true,
        controls = { itemTextStyleDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                itemSpacingControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        contentPaddingControl,
        styleControls,
        itemTextStyleDemoControls,
    )
}

@Preview
@Composable
private fun CatalogDemoPreview() {
    PaletteTheme {
        CatalogDemo()
    }
}
