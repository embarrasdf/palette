package com.embarrasdf.palette.components.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.embarrasdf.palette.testing.PaparazziTestRule
import com.embarrasdf.palette.theme.PaletteTheme
import org.junit.Rule
import org.junit.Test

class ScaffoldTest {

    @get:Rule
    val paparazzi = PaparazziTestRule

    /**
     * The bars keep their own size when the scaffold's size is fixed. The floating action sits above the
     * navigation bar, and the content's padding clears them all.
     */
    @Test
    fun scaffoldFixedSize() {
        paparazzi.snapshot {
            PaletteTheme {
                Scaffold(
                    style = PaletteTheme.component.layout.scaffold,
                    topBar = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .background(Color.Red),
                        )
                    },
                    floatingAction = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.Blue),
                        )
                    },
                    navigationBar = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .background(Color.Green),
                        )
                    },
                    modifier = Modifier.size(240.dp),
                ) { contentPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding)
                            .background(Color.Gray),
                    )
                }
            }
        }
    }
}
