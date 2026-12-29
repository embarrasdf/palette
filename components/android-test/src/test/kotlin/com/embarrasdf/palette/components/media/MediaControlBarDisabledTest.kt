package com.embarrasdf.palette.components.media

import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import org.junit.Rule
import org.junit.Test

class MediaControlBarDisabledTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun mediaControlBarDisabled() {
        paparazzi.snapshot {
            PaletteTheme {
                MediaControlBar(
                    mediaItem = testMediaItem,
                    isPlaying = false,
                    onPlayPauseClick = {},
                    style = PaletteTheme.component.media.mediaControlBar,
                    enabled = false,
                )
            }
        }
    }
}
