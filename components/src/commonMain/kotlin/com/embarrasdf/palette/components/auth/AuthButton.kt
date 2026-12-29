package com.embarrasdf.palette.components.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.embarrasdf.palette.components.core.Button
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.Surface
import com.embarrasdf.palette.components.core.Text
import com.embarrasdf.palette.components.core.TextStyle

enum class AuthState {
    Loading,
    LoggedOut,
    LoggedIn,
}

data class AuthButtonStyle(
    val buttonStyle: ButtonStyle = ButtonStyle(),
    val authButtonTextStyle: AuthButtonTextStyle = AuthButtonTextStyle(),
)

data class LogInButtonStyle(
    val authButtonStyle: AuthButtonStyle = AuthButtonStyle(),
)

data class LogOutButtonStyle(
    val authButtonStyle: AuthButtonStyle = AuthButtonStyle(),
)

data class AuthButtonTextStyle(
    val textStyle: TextStyle = TextStyle(),
)

@Composable
fun AuthButton(
    authState: AuthState,
    onLogInClick: () -> Unit,
    onLogOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AuthButtonStyle = AuthButtonStyle(),
    enabled: Boolean = true,
) {
    when (authState) {
        AuthState.Loading -> AuthButtonText(
            authState = authState,
            style = style.authButtonTextStyle,
            modifier = modifier,
        )
        AuthState.LoggedOut -> AuthButton(
            authState = authState,
            style = style,
            onClick = onLogInClick,
            enabled = enabled,
            modifier = modifier,
        )
        AuthState.LoggedIn -> AuthButton(
            authState = authState,
            style = style,
            onClick = onLogOutClick,
            enabled = enabled,
            modifier = modifier,
        )
    }
}

@Composable
fun LogInButton(
    onLogInClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LogInButtonStyle = LogInButtonStyle(),
    enabled: Boolean = true,
) {
    AuthButton(
        authState = AuthState.LoggedOut,
        style = style.authButtonStyle,
        onClick = onLogInClick,
        enabled = enabled,
        modifier = modifier,
    )
}

@Composable
fun LogOutButton(
    onLogOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LogOutButtonStyle = LogOutButtonStyle(),
    enabled: Boolean = true,
) {
    AuthButton(
        authState = AuthState.LoggedIn,
        style = style.authButtonStyle,
        onClick = onLogOutClick,
        enabled = enabled,
        modifier = modifier,
    )
}

@Composable
fun AuthButton(
    authState: AuthState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AuthButtonStyle = AuthButtonStyle(),
    enabled: Boolean = true,
) {
    Button(
        style = style.buttonStyle,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
    ) {
        AuthButtonText(
            authState = authState,
            style = style.authButtonTextStyle,
        )
    }
}

@Composable
fun AuthButtonText(
    authState: AuthState,
    modifier: Modifier = Modifier,
    style: AuthButtonTextStyle = AuthButtonTextStyle(),
) {
    Text(
        text = when (authState) {
            AuthState.Loading -> "..."
            AuthState.LoggedIn -> "Log out"
            AuthState.LoggedOut -> "Log in"
        },
        style = style.textStyle,
        modifier = modifier,
    )
}

internal class AuthStatePreviewParameterProvider : PreviewParameterProvider<AuthState> {
    override val values = sequenceOf(AuthState.Loading, AuthState.LoggedOut, AuthState.LoggedIn)
}

@Preview
@Composable
private fun PreviewAuthButton(@PreviewParameter(AuthStatePreviewParameterProvider::class) authState: AuthState) {
    Surface {
        AuthButton(
            authState = authState,
            onLogInClick = {},
            onLogOutClick = {},
        )
    }
}
