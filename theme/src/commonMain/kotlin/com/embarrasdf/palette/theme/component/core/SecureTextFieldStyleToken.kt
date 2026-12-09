package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.core.SecureTextFieldStyle
import com.embarrasdf.palette.components.layout.Edge
import com.embarrasdf.palette.theme.component.LocalComponentTokens
import com.embarrasdf.palette.theme.component.layout.EdgePlacementTokenSet
import com.embarrasdf.palette.theme.semantic.layout.EdgeSlotToken

enum class SecureTextFieldStyleToken(val default: SecureTextFieldStyleTokenSet) {
    Default(
        SecureTextFieldStyleTokenSet(
            textField = TextFieldStyleToken.Default,
            revealToggle = ToggleStyleToken.Default,
            revealTogglePlacement = EdgePlacementTokenSet(
                edge = Edge.Trailing,
                slot = EdgeSlotToken.Inline,
            ),
        ),
    ),
}

@Composable
@ReadOnlyComposable
fun SecureTextFieldStyleToken.tokenSet(): SecureTextFieldStyleTokenSet =
    LocalComponentTokens.current.secureTextField.getValue(this)

@Composable
fun SecureTextFieldStyleToken.resolve(): SecureTextFieldStyle = tokenSet().toComponentStyle()
