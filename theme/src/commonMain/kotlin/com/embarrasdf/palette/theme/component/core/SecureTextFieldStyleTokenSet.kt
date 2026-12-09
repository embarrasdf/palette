package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.core.SecureTextFieldStyle
import com.embarrasdf.palette.theme.component.layout.EdgePlacementTokenSet
import com.embarrasdf.palette.theme.component.layout.toEdgePlacement

data class SecureTextFieldStyleTokenSet(
    val textField: TextFieldStyleToken,
    val revealTogglePlacement: EdgePlacementTokenSet,
)

@Composable
fun SecureTextFieldStyleTokenSet.toComponentStyle(): SecureTextFieldStyle = SecureTextFieldStyle(
    textFieldStyle = textField.resolve(),
    // The field already dims its whole decoration when disabled, so the toggle doesn't dim again.
    revealToggleStyle = CoreStyles.revealToggle.copy(disabledContentAlpha = 1f),
    revealTogglePlacement = revealTogglePlacement.toEdgePlacement(),
)
