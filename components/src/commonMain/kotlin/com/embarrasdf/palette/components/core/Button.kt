package com.embarrasdf.palette.components.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class ButtonStyle(
    val surfaceStyle: SurfaceStyle = SurfaceStyle(),
    val contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    val minWidth: Dp = ButtonDefaults.MinWidth,
    val minHeight: Dp = ButtonDefaults.MinHeight,
)

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle(),
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    hapticFeedbackEnabled: Boolean = true,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.(PaddingValues) -> Unit,
) {
    Surface(
        onClick = onClick,
        onLongClickLabel = onLongClickLabel,
        onLongClick = onLongClick,
        onDoubleClick = onDoubleClick,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        enabled = enabled,
        style = style.surfaceStyle,
        interactionSource = interactionSource,
        modifier = modifier.semantics { role = Role.Button },
    ) { shapePadding ->
        Row(
            modifier = Modifier
                .defaultMinSize(
                    minWidth = style.minWidth,
                    minHeight = style.minHeight,
                )
                .padding(style.contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content(shapePadding)
        }
    }
}

object ButtonDefaults {
    val MinWidth = 58.dp
    val MinHeight = 40.dp

    val ContentPadding: PaddingValues = PaddingValues(
        horizontal = 24.dp,
        vertical = 8.dp,
    )
}

@Preview
@Composable
private fun ButtonPreview(@PreviewParameter(BoolPreviewParameterProvider::class) isEnabled: Boolean) {
    val interactionSource = MutableInteractionSource().apply {
        this.tryEmit(PressInteraction.Press(Offset.Zero))
    }
    Surface {
        Button(
            enabled = isEnabled,
            interactionSource = interactionSource,
            onClick = {},
        ) {
            Text("Button")
        }
    }
}
