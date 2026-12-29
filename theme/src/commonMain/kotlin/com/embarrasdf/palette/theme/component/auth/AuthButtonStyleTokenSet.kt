package com.embarrasdf.palette.theme.component.auth

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.components.auth.AuthButtonStyle
import com.embarrasdf.palette.components.auth.AuthButtonTextStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.theme.component.core.ButtonStyleToken
import com.embarrasdf.palette.theme.component.core.TextStyleToken
import com.embarrasdf.palette.theme.component.core.resolve
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor

/** Without a [textColor], the text keeps the color of its [textStyle]. */
data class AuthButtonStyleTokenSet(
    val button: ButtonStyleToken,
    val textStyle: TextStyleToken,
    val textColor: ColorToken? = null,
)

@Composable
fun AuthButtonStyleTokenSet.toComponentStyle(): AuthButtonStyle {
    val baseTextStyle = textStyle.resolve()
    return AuthButtonStyle(
        buttonStyle = button.resolve(),
        authButtonTextStyle = AuthButtonTextStyle(
            textStyle = textColor?.let { baseTextStyle.copy(color = it.toColor()) } ?: baseTextStyle,
        ),
    )
}
