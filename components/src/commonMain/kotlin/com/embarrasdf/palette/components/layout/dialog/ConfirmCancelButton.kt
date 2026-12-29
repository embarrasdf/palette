package com.embarrasdf.palette.components.layout.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle

data class ConfirmButtonStyle(
    val buttonStyle: ButtonStyle = ButtonStyle(),
    val textStyle: TextStyle = TextStyle(),
)

data class CancelButtonStyle(
    val buttonStyle: ButtonStyle = ButtonStyle(),
    val textStyle: TextStyle = TextStyle(),
)

@Composable
fun ConfirmButton(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    style: ConfirmButtonStyle = ConfirmButtonStyle(),
    enabled: Boolean = true,
) {
    Button(
        style = style.buttonStyle,
        onClick = onConfirm,
        enabled = enabled,
        modifier = modifier,
    ) {
        Text(text = "OK", style = style.textStyle)
    }
}

@Composable
fun CancelButton(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    style: CancelButtonStyle = CancelButtonStyle(),
    enabled: Boolean = true,
) {
    Button(
        style = style.buttonStyle,
        onClick = onDismiss,
        enabled = enabled,
        modifier = modifier,
    ) {
        Text(text = "Cancel", style = style.textStyle)
    }
}

@Preview
@Composable
private fun ConfirmButtonPreview() {
    ConfirmButton(
        onConfirm = {},
    )
}

@Preview
@Composable
private fun CancelButtonPreview() {
    CancelButton(
        onDismiss = {},
    )
}
