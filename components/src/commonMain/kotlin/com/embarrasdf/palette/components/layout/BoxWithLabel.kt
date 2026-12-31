package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle

data class BoxWithLabelStyle(
    val labelPlacement: EdgePlacement = EdgePlacement(
        edge = Edge.Top,
        slotStyle = EdgeSlotStyle(alignment = EdgeAlignment.Start, spacing = 8.dp),
    ),
    val labelPadding: PaddingValues = PaddingValues(4.dp),
    val labelStyle: TextStyle = TextStyle(),
    val borderColor: Color = Color.Unspecified,
    val borderWidth: Dp = 1.dp,
)

/**
 * Labels [content], with the label on the edge given by [BoxWithLabelStyle.labelPlacement].
 *
 * [content] keeps its own size when the layout is given a larger one, such as a fixed width.
 */
@Composable
fun BoxWithLabel(
    label: String,
    modifier: Modifier = Modifier,
    style: BoxWithLabelStyle = BoxWithLabelStyle(),
    content: @Composable () -> Unit,
) {
    EdgeLayout(
        placement = style.labelPlacement,
        edgeContent = {
            Text(
                text = label,
                style = style.labelStyle,
                modifier = Modifier
                    .border(width = style.borderWidth, color = style.borderColor)
                    .padding(style.labelPadding),
            )
        },
        modifier = modifier,
    ) {
        // EdgeLayout stretches its content to fill the layout; the Column takes up that space instead of content.
        Column {
            content()
        }
    }
}

@Preview
@Composable
private fun BoxWithLabelPreview() {
    BoxWithLabel(label = "Label") {
        Text("Content")
    }
}
