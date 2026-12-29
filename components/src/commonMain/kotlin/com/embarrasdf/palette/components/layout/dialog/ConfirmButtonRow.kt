package com.embarrasdf.palette.components.layout.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

data class ConfirmButtonRowStyle(
    val confirmButtonStyle: ConfirmButtonStyle = ConfirmButtonStyle(),
)

@Composable
fun ConfirmButtonRow(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    style: ConfirmButtonRowStyle = ConfirmButtonRowStyle(),
    enabled: Boolean = true,
) {
    DialogContentSingleButtonRow(
        modifier = modifier,
    ) {
        ConfirmButton(
            onConfirm = onConfirm,
            style = style.confirmButtonStyle,
            enabled = enabled,
        )
    }
}

@Preview
@Composable
private fun ConfirmButtonRow() {
    ConfirmButtonRow(
        onConfirm = {},
    )
}
