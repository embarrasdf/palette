package com.embarrasdf.palette.theme.component.media

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.components.core.ButtonStyle
import com.embarrasdf.palette.components.core.IconStyle
import com.embarrasdf.palette.components.core.Sizing
import com.embarrasdf.palette.components.core.SurfaceStyle
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.media.MediaControlBarStyle
import com.embarrasdf.palette.components.media.MediaControlSheetStyle
import com.embarrasdf.palette.components.media.MediaItemArtworkStyle
import com.embarrasdf.palette.components.media.PlayPauseButtonStyle
import com.embarrasdf.palette.components.media.SkipBackButtonStyle
import com.embarrasdf.palette.components.media.SkipButtonStyle
import com.embarrasdf.palette.components.media.SkipIconStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.CoreStyles
import com.embarrasdf.palette.theme.component.core.TextStyles
import com.embarrasdf.palette.theme.component.layout.LayoutStyles
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import com.embarrasdf.palette.theme.semantic.shape.ShapeToken
import com.embarrasdf.palette.theme.semantic.shape.toShape

object MediaStyles {

    val playPauseButton: PlayPauseButtonStyle
        @Composable get() = PlayPauseButtonStyle(
            buttonStyle = ButtonStyle(
                surfaceStyle = SurfaceStyle(
                    shape = ShapeToken.Primary.toShape(),
                    color = ColorToken.Primary.toColor(),
                    indication = PaletteTheme.semantic.indication,
                    disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
                    disabledContainerAlpha = PaletteTheme.semantic.color.disabledContainerAlpha,
                ),
                contentPadding = PaddingValues(PaletteTheme.semantic.dimension.spacing.none),
            ),
            iconStyle = IconStyle(
                size = Sizing.Scale(0.9f),
                color = PaletteTheme.semantic.color.onPrimary,
            ),
        )

    val skipButton: SkipButtonStyle
        @Composable get() = SkipButtonStyle(
            buttonStyle = skipButtonStyle,
            skipIconStyle = skipIcon,
        )

    val skipBackButton: SkipBackButtonStyle
        @Composable get() = SkipBackButtonStyle(
            buttonStyle = skipButtonStyle,
            skipIconStyle = skipIcon,
        )

    val skipIcon: SkipIconStyle
        @Composable get() = SkipIconStyle(
            iconStyle = IconStyle(
                size = Sizing.Scale(0.7f),
                color = PaletteTheme.semantic.color.secondary,
            ),
        )

    private val skipButtonStyle: ButtonStyle
        @Composable get() = CoreStyles.button.secondary.copy(
            contentPadding = PaddingValues(PaletteTheme.semantic.dimension.spacing.none),
        )

    val mediaItemArtwork: MediaItemArtworkStyle
        @Composable get() = MediaItemArtworkStyle(
            fallbackColor = ColorToken.Background.toColor(),
            fallbackTextStyle = TextStyles.labelLarge.copy(color = ColorToken.OnBackground.toColor()),
            disabledContentAlpha = PaletteTheme.semantic.color.disabledContentAlpha,
        )

    val mediaControlBar: MediaControlBarStyle
        @Composable get() = MediaControlBarStyle(
            titleStyle = TextStyles.titleMedium,
            artistStyle = TextStyles.bodyMedium,
            contentSpacing = PaletteTheme.semantic.dimension.spacing.small,
            artworkStyle = mediaItemArtwork,
            playPauseButtonStyle = mediaControlBarPlayPauseButton,
            surfaceStyle = CoreStyles.surface.default,
            maxContentSize = DpSize(width = Dp.Infinity, height = 600.dp),
        )

    // The bar's surface already dims everything in it when disabled.
    private val mediaControlBarPlayPauseButton: PlayPauseButtonStyle
        @Composable get() {
            val base = playPauseButton
            return base.copy(
                buttonStyle = base.buttonStyle.copy(
                    surfaceStyle = base.buttonStyle.surfaceStyle.copy(
                        disabledContentAlpha = 1f,
                        disabledContainerAlpha = 1f,
                    ),
                ),
            )
        }

    val mediaControlSheet: MediaControlSheetStyle
        @Composable get() = MediaControlSheetStyle(
            controlBarStyle = mediaControlBar,
            peekSheetStyle = LayoutStyles.peekSheet,
        )
}
