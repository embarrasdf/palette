package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.core.RevealToggleStyle
import com.embarrasdf.palette.components.core.SecureTextFieldDefaults
import com.embarrasdf.palette.components.core.SecureTextFieldStyle
import com.embarrasdf.palette.theme.component.layout.EdgePlacementTokenSet
import com.embarrasdf.palette.theme.component.layout.toEdgePlacement

data class SecureTextFieldStyleTokenSet(
    val textField: TextFieldStyleToken,
    val revealToggle: ToggleStyleToken,
    val revealTogglePlacement: EdgePlacementTokenSet,
    val obfuscationCharacter: Char = SecureTextFieldDefaults.ObfuscationCharacter,
)

@Composable
fun SecureTextFieldStyleTokenSet.toComponentStyle(): SecureTextFieldStyle = SecureTextFieldStyle(
    textFieldStyle = textField.resolve(),
    revealToggleStyle = RevealToggleStyle(
        // The field already dims its whole decoration when disabled, so the toggle doesn't dim again.
        toggleStyle = revealToggle.resolve().copy(disabledContentAlpha = 1f),
        iconStyle = CoreStyles.icon,
    ),
    revealTogglePlacement = revealTogglePlacement.toEdgePlacement(),
    obfuscationCharacter = obfuscationCharacter,
)
