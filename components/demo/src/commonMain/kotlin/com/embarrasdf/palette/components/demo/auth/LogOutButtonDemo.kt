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
import com.embarrasdf.palette.components.auth.LogOutButton
import com.embarrasdf.palette.components.auth.LogOutButtonStyle
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.util.rememberThemedSaveable
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo

@Composable
fun LogOutButtonDemo(
    modifier: Modifier = Modifier,
    state: LogOutButtonDemoState = rememberLogOutButtonDemoState(),
    control: LogOutButtonDemoControl = rememberLogOutButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        LogOutButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.LogOutButtonDemo(
    modifier: Modifier = Modifier,
    state: LogOutButtonDemoState = rememberLogOutButtonDemoState(),
) {
    val authButtonState = state.authButtonDemoState
    LogOutButton(
        onLogOutClick = {},
        style = LogOutButtonStyle(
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
fun rememberLogOutButtonDemoState(
    stylesInitial: Map<AuthButtonStyleToken, AuthButtonStyle> = authButtonStylesByToken(),
): LogOutButtonDemoState = rememberThemedSaveable(saver = LogOutButtonDemoStateSaver) {
    LogOutButtonDemoState(
        authButtonDemoState = AuthButtonDemoState(
            authStateInitial = AuthState.LoggedIn,
            styleInitial = AuthButtonStyleToken.Secondary,
            textButtonStyleDemoStates = stylesInitial.mapValues { (_, style) -> style.toTextButtonStyleDemoState() },
        ),
    )
}

@Stable
class LogOutButtonDemoState(
    val authButtonDemoState: AuthButtonDemoState = AuthButtonDemoState(
        authStateInitial = AuthState.LoggedIn,
        styleInitial = AuthButtonStyleToken.Secondary,
    ),
)

private const val AuthButtonDemoStateKey = "authButtonDemoState"

val LogOutButtonDemoStateSaver = mapSaverSafe(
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
        LogOutButtonDemoState(
            authButtonDemoState = map.requireRestore(key = AuthButtonDemoStateKey, saver = AuthButtonDemoStateSaver),
        )
    },
)

@Composable
fun rememberLogOutButtonDemoControl(
    state: LogOutButtonDemoState = rememberLogOutButtonDemoState(),
): LogOutButtonDemoControl = remember(state) { LogOutButtonDemoControl(state) }

@Stable
class LogOutButtonDemoControl(
    val state: LogOutButtonDemoState,
) {
    val authButtonDemoControl =
        AuthButtonDemoControl(state = state.authButtonDemoState, includeAuthStateControl = false)

    val controls = authButtonDemoControl.controls
}

@Preview
@Composable
private fun LogOutButtonDemoPreview() {
    PaletteTheme {
        LogOutButtonDemo()
    }
}
