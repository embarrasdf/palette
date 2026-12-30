package com.embarrasdf.palette.theme.component.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.embarrasdf.palette.components.auth.AuthButtonStyle
import com.embarrasdf.palette.theme.component.LocalComponentTokens
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.component.core.TextStyleToken
import com.embarrasdf.palette.theme.semantic.color.ColorToken

enum class AuthButtonStyleToken(val default: AuthButtonStyleTokenSet) {
    Primary(
        AuthButtonStyleTokenSet(
            button = ButtonStyleToken.Primary,
            textStyle = TextStyleToken.LabelLarge,
            textColor = ColorToken.OnPrimary,
        ),
    ),
    Secondary(
        AuthButtonStyleTokenSet(
            button = ButtonStyleToken.Secondary,
            textStyle = TextStyleToken.LabelSmall,
        ),
    ),
    Tertiary(
        AuthButtonStyleTokenSet(
            button = ButtonStyleToken.Tertiary,
            textStyle = TextStyleToken.LabelSmall,
        ),
    ),
}

@Composable
@ReadOnlyComposable
fun AuthButtonStyleToken.tokenSet(): AuthButtonStyleTokenSet = LocalComponentTokens.current.authButton.getValue(this)

@Composable
fun AuthButtonStyleToken.resolve(): AuthButtonStyle = tokenSet().toComponentStyle()
