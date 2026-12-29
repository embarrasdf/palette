package com.embarrasdf.palette.components.media

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.IconStyle
import com.embarrasdf.palette.components.core.Sizing

data class SkipBackButtonStyle(
    val buttonStyle: ButtonStyle = ButtonStyle(contentPadding = PaddingValues(0.dp)),
    val skipIconStyle: SkipIconStyle = SkipIconStyle(iconStyle = IconStyle(size = Sizing.Scale(DefaultSkipIconScale))),
)

@Composable
fun SkipBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SkipBackButtonStyle = SkipBackButtonStyle(),
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        style = style.buttonStyle,
        modifier = modifier
            .aspectRatio(1f),
    ) { shapePadding ->
        SkipIcon(
            style = style.skipIconStyle,
            modifier = Modifier
                .padding(shapePadding)
                .graphicsLayer { scaleX = -1f },
        )
    }
}

@Preview
@Composable
private fun SkipBackButtonPreview() {
    SkipBackButton(onClick = {})
}
