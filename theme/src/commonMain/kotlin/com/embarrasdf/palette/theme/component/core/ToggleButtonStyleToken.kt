package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.core.ToggleButtonStyle
import com.embarrasdf.palette.theme.component.LocalComponentTokens

enum class ToggleButtonStyleToken(val default: ToggleButtonStyleTokenSet) {
    Default(ToggleButtonStyleTokenSet(button = ButtonStyleToken.Secondary)),
}

@Composable
@ReadOnlyComposable
fun ToggleButtonStyleToken.tokenSet(): ToggleButtonStyleTokenSet =
    LocalComponentTokens.current.toggleButton.getValue(this)

@Composable
fun ToggleButtonStyleToken.resolve(): ToggleButtonStyle = tokenSet().toComponentStyle()
