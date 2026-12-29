package com.embarrasdf.palette.components.media

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class MediaItemArtworkTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    @Test
    fun fallback(@TestParameter isEnabled: Boolean) {
        paparazzi.snapshot {
            PaletteTheme {
                MediaItemArtwork(
                    imageUrl = null,
                    style = PaletteTheme.component.media.mediaItemArtwork,
                    isEnabled = isEnabled,
                    modifier = Modifier.size(64.dp),
                )
            }
        }
    }
}
