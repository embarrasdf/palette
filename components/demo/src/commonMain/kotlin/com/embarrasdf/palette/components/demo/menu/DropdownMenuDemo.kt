package com.embarrasdf.palette.components.demo.menu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoControl
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoState
import com.embarrasdf.palette.components.demo.core.SurfaceStyleDemoStateSaver
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.menu.DropdownMenu
import com.embarrasdf.palette.components.menu.DropdownMenuAnimationStyle
import com.embarrasdf.palette.components.menu.DropdownMenuItem
import com.embarrasdf.palette.components.menu.DropdownMenuItemStyle
import com.embarrasdf.palette.components.menu.DropdownMenuStyle
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.roundToInt

@Composable
fun DropdownMenuDemo(
    modifier: Modifier = Modifier,
    state: DropdownMenuDemoState = rememberDropdownMenuDemoState(),
    control: DropdownMenuDemoControl = rememberDropdownMenuDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        DropdownMenuDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.DropdownMenuDemo(
    modifier: Modifier = Modifier,
    state: DropdownMenuDemoState = rememberDropdownMenuDemoState(),
) {
    val style = state.dropdownMenuStyle(PaletteTheme.component.menu.dropdownMenu)
    Box(
        modifier = modifier
            .align(Alignment.Center),
    ) {
        Button(
            onClick = { state.expanded = true },
            style = PaletteTheme.component.core.button.secondary,
        ) {
            Text(text = "Open menu", style = PaletteTheme.component.core.text.labelLarge)
        }
        DropdownMenu(
            expanded = state.expanded,
            onDismissRequest = { state.expanded = false },
            style = style,
        ) {
            DropdownMenuDemoItems(
                style = style.itemStyle,
                enabled = state.itemsEnabled,
                onItemClick = { state.expanded = false },
            )
        }
    }
}

@Composable
internal fun DropdownMenuDemoItems(
    style: DropdownMenuItemStyle,
    enabled: Boolean,
    onItemClick: () -> Unit,
) {
    listOf("Cut", "Copy", "Paste").forEach { item ->
        DropdownMenuItem(
            text = { Text(text = item, style = PaletteTheme.component.core.text.bodyMedium) },
            onClick = onItemClick,
            style = style,
            enabled = enabled,
        )
    }
}

@Composable
fun rememberDropdownMenuDemoState(
    styleInitial: DropdownMenuStyle = PaletteTheme.component.menu.dropdownMenu,
): DropdownMenuDemoState = rememberThemedSaveable(saver = DropdownMenuDemoStateSaver) {
    DropdownMenuDemoState(styleInitial = styleInitial)
}

@Stable
class DropdownMenuDemoState(
    expandedInitial: Boolean = false,
    itemsEnabledInitial: Boolean = true,
    contentPaddingInitial: PaddingValues = PaddingValues(),
    verticalWindowMarginInitial: Dp = 48.dp,
    itemContentPaddingInitial: PaddingValues = PaddingValues(),
    itemMinWidthInitial: Dp = 112.dp,
    itemMaxWidthInitial: Dp = 280.dp,
    itemMinHeightInitial: Dp = 48.dp,
    itemDisabledContentAlphaInitial: Float = 1f,
    enterDurationMillisInitial: Int = 120,
    enterFadeDurationMillisInitial: Int = 30,
    exitDurationMillisInitial: Int = 75,
    collapsedScaleInitial: Float = 0.8f,
    val surfaceStyleDemoState: SurfaceStyleDemoState = SurfaceStyleDemoState(),
) {
    var expanded by mutableStateOf(expandedInitial)
        internal set
    var itemsEnabled by mutableStateOf(itemsEnabledInitial)
        internal set
    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set
    var verticalWindowMargin by mutableStateOf(verticalWindowMarginInitial)
        internal set
    var itemContentPadding by mutableStateOf(itemContentPaddingInitial)
        internal set
    var itemMinWidth by mutableStateOf(itemMinWidthInitial)
        internal set
    var itemMaxWidth by mutableStateOf(itemMaxWidthInitial)
        internal set
    var itemMinHeight by mutableStateOf(itemMinHeightInitial)
        internal set
    var itemDisabledContentAlpha by mutableFloatStateOf(itemDisabledContentAlphaInitial)
        internal set
    var enterDurationMillis by mutableIntStateOf(enterDurationMillisInitial)
        internal set
    var enterFadeDurationMillis by mutableIntStateOf(enterFadeDurationMillisInitial)
        internal set
    var exitDurationMillis by mutableIntStateOf(exitDurationMillisInitial)
        internal set
    var collapsedScale by mutableFloatStateOf(collapsedScaleInitial)
        internal set

    constructor(
        styleInitial: DropdownMenuStyle,
    ) : this(
        contentPaddingInitial = styleInitial.contentPadding,
        verticalWindowMarginInitial = styleInitial.verticalWindowMargin,
        itemContentPaddingInitial = styleInitial.itemStyle.contentPadding,
        itemMinWidthInitial = styleInitial.itemStyle.minWidth,
        itemMaxWidthInitial = styleInitial.itemStyle.maxWidth,
        itemMinHeightInitial = styleInitial.itemStyle.minHeight,
        itemDisabledContentAlphaInitial = styleInitial.itemStyle.disabledContentAlpha,
        enterDurationMillisInitial = styleInitial.animationStyle.enterDurationMillis,
        enterFadeDurationMillisInitial = styleInitial.animationStyle.enterFadeDurationMillis,
        exitDurationMillisInitial = styleInitial.animationStyle.exitDurationMillis,
        collapsedScaleInitial = styleInitial.animationStyle.collapsedScale,
        surfaceStyleDemoState = SurfaceStyleDemoState(
            surfaceStyleInitial = styleInitial.surfaceStyle,
        ),
    )

    /** [style] with the values edited in this demo. */
    fun dropdownMenuStyle(style: DropdownMenuStyle): DropdownMenuStyle = style.copy(
        surfaceStyle = surfaceStyleDemoState.surfaceStyle(indication = style.surfaceStyle.indication),
        itemStyle = style.itemStyle.copy(
            contentPadding = itemContentPadding,
            minWidth = itemMinWidth,
            maxWidth = itemMaxWidth,
            minHeight = itemMinHeight,
            disabledContentAlpha = itemDisabledContentAlpha,
        ),
        contentPadding = contentPadding,
        verticalWindowMargin = verticalWindowMargin,
        animationStyle = DropdownMenuAnimationStyle(
            enterDurationMillis = enterDurationMillis,
            enterFadeDurationMillis = enterFadeDurationMillis,
            exitDurationMillis = exitDurationMillis,
            collapsedScale = collapsedScale,
        ),
    )
}

private const val ExpandedKey = "expanded"
private const val ItemsEnabledKey = "itemsEnabled"
private const val ContentPaddingKey = "contentPadding"
private const val VerticalWindowMarginKey = "verticalWindowMargin"
private const val ItemContentPaddingKey = "itemContentPadding"
private const val ItemMinWidthKey = "itemMinWidth"
private const val ItemMaxWidthKey = "itemMaxWidth"
private const val ItemMinHeightKey = "itemMinHeight"
private const val ItemDisabledContentAlphaKey = "itemDisabledContentAlpha"
private const val EnterDurationMillisKey = "enterDurationMillis"
private const val EnterFadeDurationMillisKey = "enterFadeDurationMillis"
private const val ExitDurationMillisKey = "exitDurationMillis"
private const val CollapsedScaleKey = "collapsedScale"
private const val SurfaceStyleDemoStateKey = "surfaceStyleDemoState"

val DropdownMenuDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ExpandedKey to value.expanded,
            ItemsEnabledKey to value.itemsEnabled,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
            VerticalWindowMarginKey to value.verticalWindowMargin.value,
            ItemContentPaddingKey to save(value = value.itemContentPadding, saver = PaddingValuesSaver, scope = this),
            ItemMinWidthKey to value.itemMinWidth.value,
            ItemMaxWidthKey to value.itemMaxWidth.value,
            ItemMinHeightKey to value.itemMinHeight.value,
            ItemDisabledContentAlphaKey to value.itemDisabledContentAlpha,
            EnterDurationMillisKey to value.enterDurationMillis,
            EnterFadeDurationMillisKey to value.enterFadeDurationMillis,
            ExitDurationMillisKey to value.exitDurationMillis,
            CollapsedScaleKey to value.collapsedScale,
            SurfaceStyleDemoStateKey to save(
                value = value.surfaceStyleDemoState,
                saver = SurfaceStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        DropdownMenuDemoState(
            expandedInitial = map[ExpandedKey] as Boolean,
            itemsEnabledInitial = map[ItemsEnabledKey] as Boolean,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
            verticalWindowMarginInitial = (map[VerticalWindowMarginKey] as Float).dp,
            itemContentPaddingInitial = map.requireRestore(key = ItemContentPaddingKey, saver = PaddingValuesSaver),
            itemMinWidthInitial = (map[ItemMinWidthKey] as Float).dp,
            itemMaxWidthInitial = (map[ItemMaxWidthKey] as Float).dp,
            itemMinHeightInitial = (map[ItemMinHeightKey] as Float).dp,
            itemDisabledContentAlphaInitial = map[ItemDisabledContentAlphaKey] as Float,
            enterDurationMillisInitial = map[EnterDurationMillisKey] as Int,
            enterFadeDurationMillisInitial = map[EnterFadeDurationMillisKey] as Int,
            exitDurationMillisInitial = map[ExitDurationMillisKey] as Int,
            collapsedScaleInitial = map[CollapsedScaleKey] as Float,
            surfaceStyleDemoState = map.requireRestore(
                key = SurfaceStyleDemoStateKey,
                saver = SurfaceStyleDemoStateSaver,
            ),
        )
    },
)

@Composable
fun rememberDropdownMenuDemoControl(
    state: DropdownMenuDemoState = rememberDropdownMenuDemoState(),
): DropdownMenuDemoControl = remember(state) { DropdownMenuDemoControl(state) }

@Stable
class DropdownMenuDemoControl(
    val state: DropdownMenuDemoState,
) {
    val itemsEnabledControl = Control.Toggle(
        name = "Items enabled",
        value = { state.itemsEnabled },
        onValueChange = { state.itemsEnabled = it },
    )

    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val verticalWindowMarginControl = Control.Slider(
        name = "Vertical window margin",
        value = { state.verticalWindowMargin.value },
        onValueChange = { state.verticalWindowMargin = it.dp },
        valueRange = { 0f..96f },
    )

    val itemContentPaddingControl = paddingValuesControls(
        name = "Item content padding",
        value = { state.itemContentPadding },
        onValueChange = { state.itemContentPadding = it },
    )

    val itemMinWidthControl = Control.Slider(
        name = "Item min width",
        value = { state.itemMinWidth.value },
        onValueChange = { state.itemMinWidth = it.dp },
        valueRange = { 0f..280f },
    )

    val itemMaxWidthControl = Control.Slider(
        name = "Item max width",
        value = { state.itemMaxWidth.value },
        onValueChange = { state.itemMaxWidth = it.dp },
        valueRange = { 0f..400f },
    )

    val itemMinHeightControl = Control.Slider(
        name = "Item min height",
        value = { state.itemMinHeight.value },
        onValueChange = { state.itemMinHeight = it.dp },
        valueRange = { 0f..96f },
    )

    val itemDisabledContentAlphaControl = Control.Slider(
        name = "Item disabled content alpha",
        value = { state.itemDisabledContentAlpha },
        onValueChange = { state.itemDisabledContentAlpha = it },
    )

    val enterDurationMillisControl = Control.Slider(
        name = "Enter duration (ms)",
        value = { state.enterDurationMillis.toFloat() },
        onValueChange = { state.enterDurationMillis = it.roundToInt() },
        valueRange = { 0f..1000f },
    )

    val enterFadeDurationMillisControl = Control.Slider(
        name = "Enter fade duration (ms)",
        value = { state.enterFadeDurationMillis.toFloat() },
        onValueChange = { state.enterFadeDurationMillis = it.roundToInt() },
        valueRange = { 0f..1000f },
    )

    val exitDurationMillisControl = Control.Slider(
        name = "Exit duration (ms)",
        value = { state.exitDurationMillis.toFloat() },
        onValueChange = { state.exitDurationMillis = it.roundToInt() },
        valueRange = { 0f..1000f },
    )

    val collapsedScaleControl = Control.Slider(
        name = "Collapsed scale",
        value = { state.collapsedScale },
        onValueChange = { state.collapsedScale = it },
    )

    val surfaceStyleDemoControl =
        SurfaceStyleDemoControl(state = state.surfaceStyleDemoState, includeDisabledControls = false)

    val surfaceStyleDemoControls = Control.ControlColumn(
        name = "Surface",
        indent = true,
        controls = { surfaceStyleDemoControl.controls },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                contentPaddingControl,
                verticalWindowMarginControl,
                itemContentPaddingControl,
                itemMinWidthControl,
                itemMaxWidthControl,
                itemMinHeightControl,
                itemDisabledContentAlphaControl,
                enterDurationMillisControl,
                enterFadeDurationMillisControl,
                exitDurationMillisControl,
                collapsedScaleControl,
            )
        },
    )

    val controls: PersistentList<Control> = persistentListOf(
        itemsEnabledControl,
        styleControls,
        surfaceStyleDemoControls,
    )
}

@Preview
@Composable
private fun DropdownMenuDemoPreview() {
    PaletteTheme {
        DropdownMenuDemo()
    }
}
