package com.embarrasdf.palette.components.demo.auth

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.auth.AuthButtonStyle
import com.embarrasdf.palette.components.auth.AuthState
import com.embarrasdf.palette.components.auth.LogInButton
import com.embarrasdf.palette.components.auth.LogInButtonStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo

@Composable
fun LogInButtonDemo(
    modifier: Modifier = Modifier,
    state: LogInButtonDemoState = rememberLogInButtonDemoState(),
    control: LogInButtonDemoControl = rememberLogInButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        LogInButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.LogInButtonDemo(
    modifier: Modifier = Modifier,
    state: LogInButtonDemoState = rememberLogInButtonDemoState(),
) {
    val authButtonState = state.authButtonDemoState
    LogInButton(
        onLogInClick = {},
        style = LogInButtonStyle(
            authButtonStyle = authButtonState.authButtonStyle(
                PaletteTheme.component.auth.authButton[authButtonState.style],
            ),
        ),
        enabled = authButtonState.enabled,
        modifier = modifier
            .align(Alignment.Center),
    )
}

@Composable
fun rememberLogInButtonDemoState(
    stylesInitial: Map<AuthButtonStyleToken, AuthButtonStyle> = authButtonStylesByToken(),
): LogInButtonDemoState = rememberThemedSaveable(saver = LogInButtonDemoStateSaver) {
    LogInButtonDemoState(
        authButtonDemoState = AuthButtonDemoState(
            authStateInitial = AuthState.LoggedOut,
            styleInitial = AuthButtonStyleToken.Primary,
            textButtonStyleDemoStates = stylesInitial.mapValues { (_, style) -> style.toTextButtonStyleDemoState() },
        ),
    )
}

@Stable
class LogInButtonDemoState(
    val authButtonDemoState: AuthButtonDemoState = AuthButtonDemoState(
        authStateInitial = AuthState.LoggedOut,
        styleInitial = AuthButtonStyleToken.Primary,
    ),
)

private const val AuthButtonDemoStateKey = "authButtonDemoState"

val LogInButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            AuthButtonDemoStateKey to save(
                value = value.authButtonDemoState,
                saver = AuthButtonDemoStateSaver,
                scope = this,
            ),
        )
    },
    restore = { map ->
        LogInButtonDemoState(
            authButtonDemoState = map.requireRestore(key = AuthButtonDemoStateKey, saver = AuthButtonDemoStateSaver),
        )
    },
)

@Composable
fun rememberLogInButtonDemoControl(
    state: LogInButtonDemoState = rememberLogInButtonDemoState(),
): LogInButtonDemoControl = remember(state) { LogInButtonDemoControl(state) }

@Stable
class LogInButtonDemoControl(
    val state: LogInButtonDemoState,
) {
    val authButtonDemoControl =
        AuthButtonDemoControl(state = state.authButtonDemoState, includeAuthStateControl = false)

    val controls = authButtonDemoControl.controls
}

@Preview
@Composable
private fun LogInButtonDemoPreview() {
    PaletteTheme {
        LogInButtonDemo()
    }
}
