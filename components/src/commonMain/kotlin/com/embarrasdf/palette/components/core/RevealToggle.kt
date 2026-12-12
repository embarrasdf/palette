package com.embarrasdf.palette.components.core

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.SecureTextFieldShowPasswordContentDescription
import com.embarrasdf.palette.components.preview.BoolPreviewParameterProvider

data class RevealToggleStyle(
    val toggleStyle: ToggleStyle = ToggleStyle(),
    val iconStyle: IconStyle = IconStyle(size = Sizing.Fixed(16.dp)),
)

/**
 * A [Toggle] for revealing obscured text, such as a password in a [SecureTextField], showing an eye icon while
 * hidden and a crossed-out eye while [revealed].
 *
 * It's labelled "Show password" and announced as a switch that's on while [revealed].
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
    Toggle(
        value = revealed,
        onValueChange = onRevealedChange,
        style = style.toggleStyle,
        enabled = enabled,
        role = Role.Switch,
        interactionSource = interactionSource,
        modifier = modifier,
    ) { isRevealed ->
        Icon(
            imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            contentDescription = SecureTextFieldShowPasswordContentDescription,
            style = style.iconStyle,
        )
    }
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
