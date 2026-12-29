package com.embarrasdf.palette.theme.component.auth

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.auth.AuthButtonStyle
import com.embarrasdf.palette.components.auth.LogInButtonStyle
import com.embarrasdf.palette.components.auth.LogOutButtonStyle

object AuthButtonStyles {
    val primary: AuthButtonStyle @Composable get() = AuthButtonStyleToken.Primary.resolve()
    val secondary: AuthButtonStyle @Composable get() = AuthButtonStyleToken.Secondary.resolve()
    val tertiary: AuthButtonStyle @Composable get() = AuthButtonStyleToken.Tertiary.resolve()

    @Composable
    operator fun get(token: AuthButtonStyleToken): AuthButtonStyle = token.resolve()
}

object AuthStyles {
    val authButton get() = AuthButtonStyles

    val logInButton: LogInButtonStyle
        @Composable get() = LogInButtonStyle(authButtonStyle = authButton.primary)

    val logOutButton: LogOutButtonStyle
        @Composable get() = LogOutButtonStyle(authButtonStyle = authButton.secondary)
}
