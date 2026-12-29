package com.embarrasdf.palette.components.demo.auth

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.embarrasdf.palette.components.auth.AuthButton
import com.embarrasdf.palette.components.auth.AuthButtonStyle
import com.embarrasdf.palette.components.auth.AuthState
import com.embarrasdf.palette.components.demo.DemoScope
import com.embarrasdf.palette.components.demo.control.Control
import com.embarrasdf.palette.components.demo.control.enumControl
import com.embarrasdf.palette.components.demo.control.paddingValuesControls
import com.embarrasdf.palette.components.util.PaddingValuesSaver
import com.embarrasdf.palette.components.util.mapSaverSafe
import com.embarrasdf.palette.components.util.requireRestore
import com.embarrasdf.palette.components.util.save
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleToken
import com.embarrasdf.palette.theme.components.demo.Demo
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Composable
fun AuthButtonDemo(
    modifier: Modifier = Modifier,
    state: AuthButtonDemoState = rememberAuthButtonDemoState(),
    control: AuthButtonDemoControl = rememberAuthButtonDemoControl(state),
) {
    Demo(
        controls = control.controls,
        modifier = modifier
            .fillMaxSize(),
    ) {
        AuthButtonDemo(
            state = state,
        )
    }
}

@Composable
fun DemoScope.AuthButtonDemo(
    modifier: Modifier = Modifier,
    state: AuthButtonDemoState = rememberAuthButtonDemoState(),
) {
    AuthButton(
        authState = state.authState,
        style = state.authButtonStyle(PaletteTheme.component.auth.authButton[state.style]),
        enabled = state.enabled,
        onLogInClick = {},
        onLogOutClick = {},
        modifier = modifier
            .align(Alignment.Center)
            .padding(PaletteTheme.semantic.dimension.spacing.medium),
    )
}

@Composable
fun rememberAuthButtonDemoState(
    authStateInitial: AuthState = AuthState.LoggedOut,
    styleInitial: AuthButtonStyleToken = AuthButtonStyleToken.Secondary,
    contentPaddingInitial: PaddingValues =
        PaletteTheme.component.auth.authButton[styleInitial].buttonStyle.contentPadding,
): AuthButtonDemoState = rememberSaveable(
    saver = AuthButtonDemoStateSaver,
) {
    AuthButtonDemoState(
        authStateInitial = authStateInitial,
        styleInitial = styleInitial,
        contentPaddingInitial = contentPaddingInitial,
    )
}

@Stable
class AuthButtonDemoState(
    authStateInitial: AuthState,
    styleInitial: AuthButtonStyleToken,
    enabledInitial: Boolean = true,
    contentPaddingInitial: PaddingValues = PaddingValues(),
) {
    var authState by mutableStateOf(authStateInitial)
        internal set

    var style by mutableStateOf(styleInitial)
        internal set

    var enabled by mutableStateOf(enabledInitial)
        internal set

    var contentPadding by mutableStateOf(contentPaddingInitial)
        internal set

    /** [style] with the values edited in this demo. */
    fun authButtonStyle(style: AuthButtonStyle): AuthButtonStyle = style.copy(
        buttonStyle = style.buttonStyle.copy(contentPadding = contentPadding),
    )
}

private const val AuthStateKey = "authState"
private const val StyleKey = "style"
private const val EnabledKey = "enabled"
private const val ContentPaddingKey = "contentPadding"

val AuthButtonDemoStateSaver = mapSaverSafe(
    save = { value ->
        mapOf(
            AuthStateKey to value.authState,
            StyleKey to value.style,
            EnabledKey to value.enabled,
            ContentPaddingKey to save(value = value.contentPadding, saver = PaddingValuesSaver, scope = this),
        )
    },
    restore = { map ->
        AuthButtonDemoState(
            authStateInitial = map[AuthStateKey] as AuthState,
            styleInitial = map[StyleKey] as AuthButtonStyleToken,
            enabledInitial = map[EnabledKey] as Boolean,
            contentPaddingInitial = map.requireRestore(key = ContentPaddingKey, saver = PaddingValuesSaver),
        )
    },
)

@Composable
fun rememberAuthButtonDemoControl(state: AuthButtonDemoState): AuthButtonDemoControl =
    remember(state) { AuthButtonDemoControl(state) }

@Stable
class AuthButtonDemoControl(
    val state: AuthButtonDemoState,
    includeAuthStateControl: Boolean = true,
) {
    val authStateControl = enumControl(
        name = "Auth state",
        values = { AuthState.entries },
        selectedValue = { state.authState },
        onValueChange = { state.authState = it },
    )

    val enabledControl = Control.Toggle(
        name = "Enabled",
        value = { state.enabled },
        onValueChange = { state.enabled = it },
    )

    val styleTokenControl = enumControl(
        name = "Token",
        values = { AuthButtonStyleToken.entries },
        selectedValue = { state.style },
        onValueChange = { state.style = it },
    )

    val contentPaddingControl = paddingValuesControls(
        name = "Content padding",
        value = { state.contentPadding },
        onValueChange = { state.contentPadding = it },
    )

    val styleControls = Control.ControlColumn(
        name = "Style",
        indent = true,
        expandedInitial = true,
        controls = {
            persistentListOf(
                styleTokenControl,
                contentPaddingControl,
            )
        },
    )

    val controls: PersistentList<Control> = if (includeAuthStateControl) {
        persistentListOf(authStateControl, enabledControl, styleControls)
    } else {
        persistentListOf(enabledControl, styleControls)
    }
}

@Preview
@Composable
private fun AuthButtonDemoPreview() {
    PaletteTheme {
        AuthButtonDemo()
    }
}
