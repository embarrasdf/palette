package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.Text

data class FloatingActionStyle(
    val spacing: Dp = 8.dp,
)

@Composable
fun FloatingAction(
    modifier: Modifier = Modifier,
    style: FloatingActionStyle = FloatingActionStyle(),
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
            .padding(vertical = style.spacing),
    ) {
        content()
    }
}

@Preview
@Composable
private fun FloatingActionPreview() {
    FloatingAction {
        Button(onClick = {}) {
            Text("Action")
        }
    }
}
