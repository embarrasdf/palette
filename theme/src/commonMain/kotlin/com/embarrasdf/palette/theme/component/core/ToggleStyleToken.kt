package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.core.ToggleStyle
import com.embarrasdf.palette.theme.component.LocalComponentTokens

enum class ToggleStyleToken(val default: ToggleStyleTokenSet) {
    Default(ToggleStyleTokenSet()),
}

@Composable
@ReadOnlyComposable
fun ToggleStyleToken.tokenSet(): ToggleStyleTokenSet = LocalComponentTokens.current.toggle.getValue(this)

@Composable
fun ToggleStyleToken.resolve(): ToggleStyle = tokenSet().toComponentStyle()
