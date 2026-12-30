package com.embarrasdf.palette.app.demo.components.media

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.media.navigation.MediaComponent
import com.embarrasdf.palette.components.demo.media.MediaControlBarDemo
import com.embarrasdf.palette.components.demo.media.MediaControlSheetDemo
import com.embarrasdf.palette.components.demo.media.MediaItemArtworkDemo
import com.embarrasdf.palette.components.demo.media.PlayPauseButtonDemo
import com.embarrasdf.palette.components.demo.media.SkipButtonDemo
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun MediaComponentScreen(
    component: MediaComponent,
    onNavigateUp: () -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            DemoTopBar(
                title = component.title,
                onNavigateUp = onNavigateUp,
                onThemeClick = onThemeClick,
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        val demoModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        when (component) {
            MediaComponent.MediaControlBar -> MediaControlBarDemo(
                modifier = demoModifier,
            )
            MediaComponent.MediaControlSheet -> MediaControlSheetDemo(
                modifier = demoModifier,
            )
            MediaComponent.MediaItemArtwork -> MediaItemArtworkDemo(
                modifier = demoModifier,
            )
            MediaComponent.PlayPauseButton -> PlayPauseButtonDemo(
                modifier = demoModifier,
            )
            MediaComponent.SkipButton -> SkipButtonDemo(
                modifier = demoModifier,
            )
        }
    }
}
