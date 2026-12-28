package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.core.ToggleButtonStyle

data class ToggleButtonStyleTokenSet(
    val button: ButtonStyleToken,
)

@Composable
fun ToggleButtonStyleTokenSet.toComponentStyle(): ToggleButtonStyle = ToggleButtonStyle(
    buttonStyle = button.resolve(),
)
