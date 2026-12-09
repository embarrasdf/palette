package com.embarrasdf.palette.components.core

import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.SecureTextFieldHidePasswordContentDescription
import com.embarrasdf.palette.components.SecureTextFieldShowPasswordContentDescription
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class RevealToggleStyle(
    val iconStyle: IconStyle = IconStyle(size = Sizing.Fixed(16.dp)),
    val indication: Indication? = null,
    val disabledContentAlpha: Float = 1f,
)

/**
 * A show/hide icon button for revealing obscured text, such as a password in a [SecureTextField].
 *
 * Its content description reads "Show password" while hidden and "Hide password" while [revealed].
 */
@Composable
fun RevealToggle(
    revealed: Boolean,
    onRevealedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    style: RevealToggleStyle = RevealToggleStyle(),
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    Icon(
        imageVector = if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
        contentDescription = if (revealed) {
            SecureTextFieldHidePasswordContentDescription
        } else {
            SecureTextFieldShowPasswordContentDescription
        },
        style = style.iconStyle,
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else style.disabledContentAlpha }
            .clickable(
                interactionSource = interactionSource,
                indication = style.indication,
                enabled = enabled,
                role = Role.Button,
                onClick = { onRevealedChange(!revealed) },
            ),
    )
}

@Preview
@Composable
private fun RevealTogglePreview(@PreviewParameter(BoolPreviewParameterProvider::class) revealed: Boolean) {
    Surface {
        RevealToggle(
            revealed = revealed,
            onRevealedChange = {},
        )
    }
}
