package com.embarrasdf.palette.theme.component.core

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.CheckboxStyle
import com.embarrasdf.palette.components.core.ChevronButtonStyle
import com.embarrasdf.palette.components.core.ChevronIconStyle
import com.embarrasdf.palette.components.core.HorizontalDividerStyle
import com.embarrasdf.palette.components.core.IconStyle
import com.embarrasdf.palette.components.core.IndeterminateProgressIndicatorStyle
import com.embarrasdf.palette.components.core.RangeSliderStyle
import com.embarrasdf.palette.components.core.RevealToggleStyle
import com.embarrasdf.palette.components.core.SecureTextFieldStyle
import com.embarrasdf.palette.components.core.Sizing
import com.embarrasdf.palette.components.core.SliderColors
import com.embarrasdf.palette.components.core.SliderStyle
import com.embarrasdf.palette.components.core.SurfaceStyle
import com.embarrasdf.palette.components.core.TextFieldDecorationStyle
import com.embarrasdf.palette.components.core.TextFieldStyle
import com.embarrasdf.palette.components.core.ToggleButtonStyle
import com.embarrasdf.palette.components.core.ToggleStyle
import com.embarrasdf.palette.components.core.VerticalDividerStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import com.embarrasdf.palette.theme.semantic.dimension.PaddingValuesToken
import com.embarrasdf.palette.theme.semantic.dimension.SizeToken
import com.embarrasdf.palette.theme.semantic.dimension.toPaddingValues
import com.embarrasdf.palette.theme.semantic.dimension.toSize
import com.embarrasdf.palette.theme.semantic.shape.ShapeToken
import com.embarrasdf.palette.theme.semantic.shape.toShape

object CoreStyles {
    val text get() = TextStyles

    val button get() = ButtonStyles

    val border get() = BorderStyles

    val surface get() = SurfaceStyles

    val horizontalDivider: HorizontalDividerStyle
        @Composable get() = HorizontalDividerStyle(
            color = PaletteTheme.semantic.color.outline,
        )

    val verticalDivider: VerticalDividerStyle
        @Composable get() = VerticalDividerStyle(
            color = PaletteTheme.semantic.color.outline,
        )

    val indeterminateProgressIndicator: IndeterminateProgressIndicatorStyle
        @Composable get() = IndeterminateProgressIndicatorStyle(
            textStyle = text.bodyMedium,
        )

    val toggle: ToggleStyle
        @Composable get() = ToggleStyleToken.Default.resolve()

    val toggleButton: ToggleButtonStyle
        @Composable get() = ToggleButtonStyleToken.Default.resolve()

    val checkbox: CheckboxStyle
        @Composable get() = CheckboxStyle(
            toggleStyle = toggle,
            textStyle = text.titleLarge,
            contentPadding = PaddingValuesToken.Wide.toPaddingValues(),
        )

    val icon: IconStyle
        @Composable get() = IconStyle(
            size = Sizing.Fixed(SizeToken.IconSmall.toSize()),
            color = PaletteTheme.semantic.color.primary,
        )

    val chevronIcon: ChevronIconStyle
        @Composable get() = ChevronIconStyle(iconStyle = icon)

    val chevronButton: ChevronButtonStyle
        @Composable get() = ChevronButtonStyle(
            buttonStyle = ButtonStyle(
                surfaceStyle = SurfaceStyle(
                    shape = ShapeToken.Primary.toShape(),
                    color = ColorToken.Surface.toColor(),
                    indication = PaletteTheme.semantic.indication,
                    disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
                    disabledContainerAlpha = PaletteTheme.semantic.color.disabledContainerAlpha,
                ),
                contentPadding = PaddingValues(PaletteTheme.semantic.dimension.spacing.medium),
            ),
            chevronIconStyle = chevronIcon,
        )

    val revealToggle: RevealToggleStyle
        @Composable get() = RevealToggleStyle(
            toggleStyle = toggle,
            iconStyle = icon,
        )

    val secureTextField: SecureTextFieldStyle
        @Composable get() = SecureTextFieldStyleToken.Default.resolve()

    val slider: SliderStyle
        @Composable get() = SliderStyle(
            colors = sliderColors,
            disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
        )

    val rangeSlider: RangeSliderStyle
        @Composable get() = RangeSliderStyle(
            colors = sliderColors,
            disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
        )

    private val sliderColors: SliderColors
        @Composable get() = SliderColors(
            trackColor = PaletteTheme.semantic.color.primary,
            thumbColor = PaletteTheme.semantic.color.primary,
            thumbPointColor = PaletteTheme.semantic.color.primary,
            thumbBackgroundColor = PaletteTheme.semantic.color.surface,
        )

    val textField: TextFieldStyle
        @Composable get() = TextFieldStyleToken.Default.resolve()

    val textFieldDecoration: TextFieldDecorationStyle
        @Composable get() = textField.decorationStyle
}
