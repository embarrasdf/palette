package com.embarrasdf.palette.theme.component.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.core.TextFieldStyle
import com.embarrasdf.palette.theme.component.LocalComponentTokens
import com.embarrasdf.palette.theme.semantic.color.ColorToken

enum class TextFieldStyleToken(val default: TextFieldStyleTokenSet) {
    Default(
        TextFieldStyleTokenSet(
            textStyle = TextStyleToken.BodyMedium,
            cursorColor = ColorToken.Primary,
        ),
    ),
}

@Composable
@ReadOnlyComposable
fun TextFieldStyleToken.tokenSet(): TextFieldStyleTokenSet = LocalComponentTokens.current.textField.getValue(this)

@Composable
fun TextFieldStyleToken.resolve(): TextFieldStyle = tokenSet().toComponentStyle()
