package com.embarrasdf.palette.components.layout.dialog

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
data class ConfirmCancelButtonRowStyle(
    val confirmButtonStyle: ConfirmButtonStyle = ConfirmButtonStyle(),
    val cancelButtonStyle: CancelButtonStyle = CancelButtonStyle(),
    val spacing: Dp = 16.dp,
)

@Composable
fun ConfirmCancelButtonRow(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    style: ConfirmCancelButtonRowStyle = ConfirmCancelButtonRowStyle(),
    enabled: Boolean = true,
) {
    DialogContentButtonRow(
        modifier = modifier,
    ) {
        CancelButton(
            onDismiss = onDismiss,
            style = style.cancelButtonStyle,
            enabled = enabled,
        )
        ConfirmButton(
            onConfirm = onConfirm,
            style = style.confirmButtonStyle,
            enabled = enabled,
            modifier = Modifier
                .padding(start = style.spacing),
        )
    }
}

@Preview
@Composable
private fun ConfirmCancelButtonRowPreview() {
    ConfirmCancelButtonRow(
        onConfirm = {},
        onDismiss = {},
    )
}
