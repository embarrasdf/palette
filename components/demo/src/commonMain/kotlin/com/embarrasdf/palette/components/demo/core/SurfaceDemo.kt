package com.embarrasdf.palette.components.demo.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.BorderStyle
import com.embarrasdf.palette.components.core.Shape
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.SurfaceStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.ColorSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@Composable
fun SurfaceDemo(
    modifier: Modifier = Modifier,
    state: SurfaceDemoState = rememberSurfaceDemoState(),
    control: SurfaceDemoControl = rememberSurfaceDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        SurfaceDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.SurfaceDemo(
    modifier: Modifier = Modifier,
    state: SurfaceDemoState = rememberSurfaceDemoState(),
) {
    val style = state.surfaceStyleDemoState.surfaceStyle(indication = PaletteTheme.semantic.indication)
    val surfaceModifier = modifier
        .align(Alignment.Center)
        .size(defaultShapeDemoSize(style.shape.type))
    if (state.clickable) {
        Surface(
            onClick = {},
            style = style,
            enabled = state.enabled,
            modifier = surfaceModifier,
        ) { contentPadding ->
            SurfaceDemoContent(contentPadding = contentPadding)
        }
    } else {
        Surface(
            style = style,
            modifier = surfaceModifier,
        ) { contentPadding ->
            SurfaceDemoContent(contentPadding = contentPadding)
        }
    }
}

@Composable
private fun SurfaceDemoContent(contentPadding: PaddingValues) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.padding(contentPadding),
    ) {
        Text(text = "Surface", style = PaletteTheme.component.core.text.labelLarge)
    }
}

@Composable
fun rememberSurfaceDemoState(
    styleInitial: SurfaceStyle = PaletteTheme.component.core.surface.container,
    borderStyleInitial: BorderStyle = PaletteTheme.component.core.border.surface,
): SurfaceDemoState = rememberThemedSaveable(saver = SurfaceDemoStateSaver) {
    SurfaceDemoState(
        surfaceStyleDemoState = SurfaceStyleDemoState(
            surfaceStyleInitial = styleInitial,
            borderStyleInitial = borderStyleInitial,
        ),
    )
}

@Stable
class SurfaceDemoState(
    clickableInitial: Boolean = true,
    enabledInitial: Boolean = true,
    val surfaceStyleDemoState: SurfaceStyleDemoState = SurfaceStyleDemoState(),
) {
    var clickable by mutableStateOf(clickableInitial)
        internal set
    var enabled by mutableStateOf(enabledInitial)
        internal set
}

private const val ClickableKey = "clickable"
private const val EnabledKey = "enabled"
private const val SurfaceStyleDemoStateKey = "surfaceStyleDemoState"

val SurfaceDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ClickableKey to value.clickable,
            EnabledKey to value.enabled,
            SurfaceStyleDemoStateKey to save(
                value = value.surfaceStyleDemoState,
                saver = SurfaceStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        SurfaceDemoState(
            clickableInitial = map[ClickableKey] as Boolean,
            enabledInitial = map[EnabledKey] as Boolean,
            surfaceStyleDemoState = map.requireRestore(
                key = SurfaceStyleDemoStateKey,
                saver = SurfaceStyleDemoStateSaver,
            ),
        )
    },
)

/**
 * The editable values of a [SurfaceStyle]. The border follows the surface's shape. The indication can't be saved,
 * so callers pass it to [surfaceStyle].
 */
@Stable
class SurfaceStyleDemoState(
    surfaceStyleInitial: SurfaceStyle = SurfaceStyle(),
    borderStyleInitial: BorderStyle = surfaceStyleInitial.borderStyle ?: BorderStyle(width = 1.dp, color = Color.Gray),
    val shapeTypeDemoState: ShapeTypeDemoState = ShapeTypeDemoState(shapeInitial = surfaceStyleInitial.shape),
    val borderStyleDemoState: BorderStyleDemoState = BorderStyleDemoState(borderStyleInitial = borderStyleInitial),
) {
    var color by mutableStateOf(surfaceStyleInitial.color)
        internal set
    var hasBorder by mutableStateOf(surfaceStyleInitial.borderStyle != null)
        internal set
    var disabledContentAlpha by mutableFloatStateOf(surfaceStyleInitial.disabledContentAlpha)
        internal set
    var disabledContainerAlpha by mutableFloatStateOf(surfaceStyleInitial.disabledContainerAlpha)
        internal set

    fun surfaceStyle(indication: Indication? = null): SurfaceStyle {
        val shape = shapeTypeDemoState.shape
        return SurfaceStyle(
            shape = shape,
            color = color,
            borderStyle = if (hasBorder) borderStyleDemoState.borderStyle(shape = shape) else null,
            indication = indication,
            disabledContentAlpha = disabledContentAlpha,
            disabledContainerAlpha = disabledContainerAlpha,
        )
    }
}

private const val ShapeTypeDemoStateKey = "shapeTypeDemoState"
private const val BorderStyleDemoStateKey = "borderStyleDemoState"
private const val ColorKey = "color"
private const val HasBorderKey = "hasBorder"
private const val DisabledContentAlphaKey = "disabledContentAlpha"
private const val DisabledContainerAlphaKey = "disabledContainerAlpha"

val SurfaceStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            ColorKey to save(value = value.color, saver = ColorSaver, scope = this),
            HasBorderKey to value.hasBorder,
            DisabledContentAlphaKey to value.disabledContentAlpha,
            DisabledContainerAlphaKey to value.disabledContainerAlpha,
            ShapeTypeDemoStateKey to save(
                value = value.shapeTypeDemoState,
                saver = ShapeTypeDemoStateSaver,
                scope = this,
            ),
            BorderStyleDemoStateKey to save(
                value = value.borderStyleDemoState,
                saver = BorderStyleDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        SurfaceStyleDemoState(
            surfaceStyleInitial = SurfaceStyle(
                color = map.requireRestore(key = ColorKey, saver = ColorSaver),
                borderStyle = if (map[HasBorderKey] as Boolean) BorderStyle() else null,
                disabledContentAlpha = map[DisabledContentAlphaKey] as Float,
                disabledContainerAlpha = map[DisabledContainerAlphaKey] as Float,
            ),
            shapeTypeDemoState = map.requireRestore(key = ShapeTypeDemoStateKey, saver = ShapeTypeDemoStateSaver),
            borderStyleDemoState = map.requireRestore(key = BorderStyleDemoStateKey, saver = BorderStyleDemoStateSaver),
        )
    },
)

/** The shape comes from whatever the border is drawn around, so callers pass it to [borderStyle]. */
@Stable
class BorderStyleDemoState(
    borderStyleInitial: BorderStyle = BorderStyle(width = 1.dp),
) {
    var width by mutableStateOf(borderStyleInitial.width)
        internal set
    var color by mutableStateOf(borderStyleInitial.color)
        internal set

    fun borderStyle(shape: Shape): BorderStyle = BorderStyle(width = width, color = color, shape = shape)
}

private const val BorderWidthKey = "width"
private const val BorderColorKey = "color"

val BorderStyleDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            BorderWidthKey to value.width.value,
            BorderColorKey to save(value = value.color, saver = ColorSaver, scope = this),
        )
    },
    restore = { map ->
        BorderStyleDemoState(
            borderStyleInitial = BorderStyle(
                width = (map[BorderWidthKey] as Float).dp,
                color = map.requireRestore(key = BorderColorKey, saver = ColorSaver),
            ),
        )
    },
)

@Composable
fun rememberSurfaceDemoControl(state: SurfaceDemoState = rememberSurfaceDemoState()): SurfaceDemoControl =
    remember(state) { SurfaceDemoControl(state) }

@Stable
class SurfaceDemoControl(
    val state: SurfaceDemoState,
) {
    val clickableControl = Control.Toggle(
        name = "Clickable",
        value = { state.clickable },
        onValueChange = { state.clickable = it },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val surfaceStyleDemoControl = SurfaceStyleDemoControl(state = state.surfaceStyleDemoState)

    val surfaceStyleDemoControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = { surfaceStyleDemoControl.controls },
    )

    // Only a clickable surface can be disabled.
    val controls: PersistentList<Control> = persistentListOf(
        Control.ControlColumn(
            indent = false,
            controls = {
                if (state.clickable) {
                    persistentListOf(
                        clickableControl,
                        enabledControl,
                    )
                } else {
                    persistentListOf(clickableControl)
                }
            },
        ),
        surfaceStyleDemoControls,
    )
}

@Stable
class SurfaceStyleDemoControl(
    val state: SurfaceStyleDemoState,
    includeDisabledControls: Boolean = true,
) {
    val colorControl = Control.Color(
        name = "Color",
        color = { state.color },
        onColorChange = { state.color = it },
    )

    val shapeTypeDemoControl = ShapeTypeDemoControl(state = state.shapeTypeDemoState)
    val shapeTypeDemoControls = Control.ControlColumn(
        name = "Shape",
        indent = true,
        controls = { shapeTypeDemoControl.controls },
    )

    val hasBorderControl = Control.Toggle(
        name = "Has border",
        value = { state.hasBorder },
        onValueChange = { state.hasBorder = it },
    )

    val borderStyleDemoControl = BorderStyleDemoControl(state = state.borderStyleDemoState)
    val borderStyleDemoControls = Control.ControlColumn(
        name = "Border",
        indent = true,
        controls = {
            if (state.hasBorder) {
                (listOf(hasBorderControl) + borderStyleDemoControl.controls).toPersistentList()
            } else {
                persistentListOf(hasBorderControl)
            }
        },
    )

    val disabledContentAlphaControl = Control.Slider(
        name = "Disabled content alpha",
        value = { state.disabledContentAlpha },
        onValueChange = { state.disabledContentAlpha = it },
    )

    val disabledContainerAlphaControl = Control.Slider(
        name = "Disabled container alpha",
        value = { state.disabledContainerAlpha },
        onValueChange = { state.disabledContainerAlpha = it },
    )

    val controls: PersistentList<Control> = buildList<Control> {
        add(colorControl)
        add(shapeTypeDemoControls)
        add(borderStyleDemoControls)
        if (includeDisabledControls) {
            add(disabledContentAlphaControl)
            add(disabledContainerAlphaControl)
        }
    }.toPersistentList()
}

@Stable
class BorderStyleDemoControl(
    val state: BorderStyleDemoState,
) {
    val widthControl = Control.Slider(
        name = "Width",
        value = { state.width.value },
        onValueChange = { state.width = it.dp },
        valueRange = { 0f..16f },
    )

    val colorControl = Control.Color(
        name = "Color",
        color = { state.color },
        onColorChange = { state.color = it },
    )

    val controls = persistentListOf(widthControl, colorControl)
}

@Preview
@Composable
private fun SurfaceDemoPreview() {
    PaletteTheme {
        SurfaceDemo()
    }
}
