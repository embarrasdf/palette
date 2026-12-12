package com.embarrasdf.palette.app.demo.components.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.layout.navigation.LayoutComponent
import com.embarrasdf.palette.components.demo.layout.EdgeLayoutDemo
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun LayoutComponentScreen(
    component: LayoutComponent,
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
        when (component) {
            LayoutComponent.EdgeLayout -> EdgeLayoutDemo(
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
