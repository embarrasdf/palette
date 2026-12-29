package com.embarrasdf.palette.components.layout.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

data class DeleteConfirmationDialogContentStyle(
    val dialogContentStyle: DialogContentStyle = DialogContentStyle(),
)

@Composable
fun DeleteConfirmationDialogContent(
    contentTitle: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    style: DeleteConfirmationDialogContentStyle = DeleteConfirmationDialogContentStyle(),
) {
    DialogContent(
        title = "Delete \"$contentTitle\"?",
        message = "This action cannot be undone.",
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        style = style.dialogContentStyle,
    )
}

@Preview
@Composable
private fun DeleteConfirmationDialogContentPreview() {
    DeleteConfirmationDialogContent(
        contentTitle = "Log entry",
        onConfirm = {},
        onDismissRequest = {},
    )
}
