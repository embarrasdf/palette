package com.embarrasdf.palette.components.demo.control

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.ChevronDirection
import com.embarrasdf.palette.components.core.ChevronIcon
import com.embarrasdf.palette.components.core.ChevronIconStyle
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.SurfaceStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class ExpandableHeaderStyle(
    val headerStyle: TextStyle = TextStyle(),
    val borderColor: Color = Color.Unspecified,
    val spacing: Dp = 8.dp,
    val borderWidth: Dp = 1.dp,
    val labelPadding: PaddingValues = PaddingValues(4.dp),
    val chevronIconStyle: ChevronIconStyle = ChevronIconStyle(),
    val chevronPadding: PaddingValues = PaddingValues(0.dp),
    val surfaceStyle: SurfaceStyle = SurfaceStyle(),
)

@Composable
fun ExpandableHeader(
    name: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: ExpandableHeaderStyle = ExpandableHeaderStyle(),
    enabled: Boolean = true,
) {
    Surface(
        onClick = { onExpandedChange(!expanded) },
        style = style.surfaceStyle,
        enabled = enabled,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(style.spacing),
            modifier = Modifier
                .height(IntrinsicSize.Min),
        ) {
            Text(
                text = name,
                style = style.headerStyle,
                modifier = Modifier
                    .border(width = style.borderWidth, color = style.borderColor)
                    .padding(style.labelPadding),
            )
            ChevronIcon(
                direction = if (expanded) ChevronDirection.Up else ChevronDirection.Down,
                style = style.chevronIconStyle,
                modifier = Modifier
                    .padding(style.chevronPadding),
            )
        }
    }
}

@Preview
@Composable
private fun ExpandableHeaderPreview(@PreviewParameter(BoolPreviewParameterProvider::class) expanded: Boolean) {
    ExpandableHeader(
        name = "Header",
        expanded = expanded,
        onExpandedChange = {},
    )
}
