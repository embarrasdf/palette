package com.embarrasdf.palette.theme.component

import androidx.compose.runtime.staticCompositionLocalOf
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleToken
import com.embarrasdf.palette.theme.component.auth.AuthButtonStyleTokenSet
import com.embarrasdf.palette.theme.component.core.BorderStyleToken
import com.embarrasdf.palette.theme.component.core.BorderStyleTokenSet
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.component.core.ButtonStyleTokenSet
import com.embarrasdf.palette.theme.component.core.SecureTextFieldStyleToken
import com.embarrasdf.palette.theme.component.core.SecureTextFieldStyleTokenSet
import com.embarrasdf.palette.theme.component.core.SurfaceStyleToken
import com.embarrasdf.palette.theme.component.core.SurfaceStyleTokenSet
import com.embarrasdf.palette.theme.component.core.TextFieldStyleToken
import com.embarrasdf.palette.theme.component.core.TextFieldStyleTokenSet
import com.embarrasdf.palette.theme.component.core.TextStyleToken
import com.embarrasdf.palette.theme.component.core.TextStyleTokenSet
import com.embarrasdf.palette.theme.component.core.ToggleButtonStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleButtonStyleTokenSet
import com.embarrasdf.palette.theme.component.core.ToggleStyleToken
import com.embarrasdf.palette.theme.component.core.ToggleStyleTokenSet

data class ComponentTokens(
    val text: Map<TextStyleToken, TextStyleTokenSet> =
        TextStyleToken.entries.associateWith { it.default },
    val button: Map<ButtonStyleToken, ButtonStyleTokenSet> =
        ButtonStyleToken.entries.associateWith { it.default },
    val surface: Map<SurfaceStyleToken, SurfaceStyleTokenSet> =
        SurfaceStyleToken.entries.associateWith { it.default },
    val border: Map<BorderStyleToken, BorderStyleTokenSet> =
        BorderStyleToken.entries.associateWith { it.default },
    val toggle: Map<ToggleStyleToken, ToggleStyleTokenSet> =
        ToggleStyleToken.entries.associateWith { it.default },
    val toggleButton: Map<ToggleButtonStyleToken, ToggleButtonStyleTokenSet> =
        ToggleButtonStyleToken.entries.associateWith { it.default },
    val textField: Map<TextFieldStyleToken, TextFieldStyleTokenSet> =
        TextFieldStyleToken.entries.associateWith { it.default },
    val secureTextField: Map<SecureTextFieldStyleToken, SecureTextFieldStyleTokenSet> =
        SecureTextFieldStyleToken.entries.associateWith { it.default },
    val authButton: Map<AuthButtonStyleToken, AuthButtonStyleTokenSet> =
        AuthButtonStyleToken.entries.associateWith { it.default },
)

// Part of the theme's public API: PaletteTheme provides it and components read it.
@Suppress("CompositionLocalAllowlist")
val LocalComponentTokens = staticCompositionLocalOf { ComponentTokens() }
