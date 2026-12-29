package com.embarrasdf.palette.components.media

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import coil3.compose.AsyncImage
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle

data class MediaItemArtworkStyle(
    val fallbackColor: Color = Color.Unspecified,
    val fallbackTextStyle: TextStyle = TextStyle(),
    val disabledContentAlpha: Float = 1f,
)

@Composable
fun MediaItemArtwork(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    style: MediaItemArtworkStyle = MediaItemArtworkStyle(),
    isEnabled: Boolean = true,
) {
    val alpha = if (isEnabled) 1f else style.disabledContentAlpha
    if (imageUrl != null) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = modifier
                .alpha(alpha),
        )
    } else {
        // Note: no fallback image yet; shows a text placeholder instead.
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .alpha(alpha)
                .background(style.fallbackColor)
                .clearAndSetSemantics {},
        ) {
            Text(
                text = "Art",
                style = style.fallbackTextStyle,
            )
        }
    }
}
