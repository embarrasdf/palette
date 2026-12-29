package com.embarrasdf.palette.components.menu

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Indication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.embarrasdf.palette.components.core.Shape
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.SurfaceStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider
import kotlin.math.max
import kotlin.math.min

// Adapted from Material3's DropdownMenu.

data class DropdownMenuStyle(
    val surfaceStyle: SurfaceStyle = SurfaceStyle(),
    val itemStyle: DropdownMenuItemStyle = DropdownMenuItemStyle(),
    val contentPadding: PaddingValues = PaddingValues(vertical = 8.dp),
    val verticalWindowMargin: Dp = 48.dp,
    val animationStyle: DropdownMenuAnimationStyle = DropdownMenuAnimationStyle(),
)

data class DropdownMenuAnimationStyle(
    val enterDurationMillis: Int = 120,
    val enterFadeDurationMillis: Int = 30,
    val exitDurationMillis: Int = 75,
    val collapsedScale: Float = 0.8f,
)

data class DropdownMenuItemStyle(
    val indication: Indication? = null,
    val contentPadding: PaddingValues = MenuDefaults.DropdownMenuItemContentPadding,
    val minWidth: Dp = 112.dp,
    val maxWidth: Dp = 280.dp,
    val minHeight: Dp = 48.dp,
    val disabledContentAlpha: Float = 1f,
)

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    style: DropdownMenuStyle = DropdownMenuStyle(),
    offset: DpOffset = DpOffset(x = 0.dp, y = 0.dp),
    scrollState: ScrollState = rememberScrollState(),
    properties: PopupProperties = PopupProperties(focusable = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val expandedState = remember { MutableTransitionState(false) }
    expandedState.targetState = expanded

    if (expandedState.currentState || expandedState.targetState) {
        val transformOriginState = remember { mutableStateOf(TransformOrigin.Center) }
        val density = LocalDensity.current
        val popupPositionProvider = remember(offset, density, style.verticalWindowMargin) {
            DropdownMenuPositionProvider(
                contentOffset = offset,
                density = density,
                verticalMargin = with(density) { style.verticalWindowMargin.roundToPx() },
            ) { parentBounds, menuBounds ->
                transformOriginState.value = calculateTransformOrigin(
                    anchorBounds = parentBounds,
                    menuBounds = menuBounds,
                )
            }
        }

        Popup(
            onDismissRequest = onDismissRequest,
            popupPositionProvider = popupPositionProvider,
            properties = properties,
        ) {
            DropdownMenuContent(
                expandedState = expandedState,
                transformOriginProvider = { transformOriginState.value },
                scrollState = scrollState,
                style = style,
                modifier = modifier,
                content = content,
            )
        }
    }
}

@Composable
internal fun DropdownMenuContent(
    expandedState: MutableTransitionState<Boolean>,
    transformOriginProvider: () -> TransformOrigin,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    style: DropdownMenuStyle = DropdownMenuStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    // Menu open/close animation.
    val animationStyle = style.animationStyle
    val transition = rememberTransition(transitionState = expandedState, label = "DropDownMenu")

    val scale by transition.animateFloat(
        transitionSpec = {
            if (false isTransitioningTo true) {
                // Dismissed to expanded
                tween(
                    durationMillis = animationStyle.enterDurationMillis,
                    easing = LinearOutSlowInEasing,
                )
            } else {
                // Expanded to dismissed.
                tween(
                    durationMillis = 1,
                    delayMillis = (animationStyle.exitDurationMillis - 1).coerceAtLeast(0),
                )
            }
        },
        label = "DropdownMenuScale",
    ) { expanded ->
        if (expanded) 1f else animationStyle.collapsedScale
    }

    val alpha by transition.animateFloat(
        transitionSpec = {
            if (false isTransitioningTo true) {
                // Dismissed to expanded
                tween(durationMillis = animationStyle.enterFadeDurationMillis)
            } else {
                // Expanded to dismissed.
                tween(durationMillis = animationStyle.exitDurationMillis)
            }
        },
        label = "DropdownMenuAlpha",
    ) { expanded ->
        if (expanded) 1f else 0f
    }

    Surface(
        style = style.surfaceStyle,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
            transformOrigin = transformOriginProvider()
        },
    ) {
        Column(
            modifier = Modifier
                .padding(style.contentPadding)
                .width(IntrinsicSize.Max)
                .verticalScroll(scrollState),
            content = content,
        )
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: DropdownMenuItemStyle = DropdownMenuItemStyle(),
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    Row(
        modifier = modifier
            .clickable(
                enabled = enabled,
                onClick = onClick,
                interactionSource = interactionSource,
                indication = style.indication,
            )
            .fillMaxWidth()
            // Preferred min and max width used during the intrinsic measurement.
            .sizeIn(
                minWidth = style.minWidth,
                maxWidth = style.maxWidth,
                minHeight = style.minHeight,
            )
            .padding(style.contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { alpha = if (enabled) 1f else style.disabledContentAlpha },
        ) {
            text()
        }
    }
}

internal fun calculateTransformOrigin(
    anchorBounds: IntRect,
    menuBounds: IntRect,
): TransformOrigin {
    val pivotX = when {
        menuBounds.left >= anchorBounds.right -> 0f
        menuBounds.right <= anchorBounds.left -> 1f
        menuBounds.width == 0 -> 0f
        else -> {
            val intersectionCenter =
                (
                    max(anchorBounds.left, menuBounds.left) +
                        min(anchorBounds.right, menuBounds.right)
                    ) / 2
            (intersectionCenter - menuBounds.left).toFloat() / menuBounds.width
        }
    }
    val pivotY = when {
        menuBounds.top >= anchorBounds.bottom -> 0f
        menuBounds.bottom <= anchorBounds.top -> 1f
        menuBounds.height == 0 -> 0f
        else -> {
            val intersectionCenter =
                (
                    max(anchorBounds.top, menuBounds.top) +
                        min(anchorBounds.bottom, menuBounds.bottom)
                    ) / 2
            (intersectionCenter - menuBounds.top).toFloat() / menuBounds.height
        }
    }
    return TransformOrigin(pivotFractionX = pivotX, pivotFractionY = pivotY)
}

@Immutable
class MenuItemColors(
    val textColor: Color,
    val disabledTextColor: Color,
) {
    fun copy(
        textColor: Color = this.textColor,
        disabledTextColor: Color = this.disabledTextColor,
    ) = MenuItemColors(
        textColor = textColor.takeOrElse { this.textColor },
        disabledTextColor = disabledTextColor.takeOrElse { this.disabledTextColor },
    )

    @Composable
    internal fun textColor(enabled: Boolean): State<Color> {
        return rememberUpdatedState(if (enabled) textColor else disabledTextColor)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || other !is MenuItemColors) return false

        if (textColor != other.textColor) return false
        if (disabledTextColor != other.disabledTextColor) return false

        return true
    }

    override fun hashCode(): Int {
        var result = textColor.hashCode()
        result = 31 * result + disabledTextColor.hashCode()
        return result
    }
}

object MenuDefaults {

    fun itemColors(
        textColor: Color = Color.Unspecified,
        disabledTextColor: Color = Color.Unspecified,
    ): MenuItemColors = MenuItemColors(
        textColor = textColor,
        disabledTextColor = disabledTextColor,
    )

    val DropdownMenuItemContentPadding = PaddingValues(
        horizontal = 12.dp,
        vertical = 0.dp,
    )

    val ContainerShape: Shape = Shape.Rectangle()
}

@Preview
@Composable
private fun DropdownMenuPreview() {
    DropdownMenu(
        expanded = true,
        onDismissRequest = {},
    ) {
        DropdownMenuItem(text = { Text("First") }, onClick = {})
        DropdownMenuItem(text = { Text("Second") }, onClick = {})
    }
}

@Preview
@Composable
private fun DropdownMenuItemPreview(@PreviewParameter(BoolPreviewParameterProvider::class) enabled: Boolean) {
    DropdownMenuItem(
        text = { Text("Item") },
        onClick = {},
        enabled = enabled,
    )
}
