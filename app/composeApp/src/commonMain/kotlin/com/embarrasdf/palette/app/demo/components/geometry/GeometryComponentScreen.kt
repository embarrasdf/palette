package com.embarrasdf.palette.app.demo.components.geometry

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.geometry.navigation.GeometryComponent
import com.embarrasdf.palette.components.demo.geometry.CurveStitchDemo
import com.embarrasdf.palette.components.demo.geometry.GridDemo
import com.embarrasdf.palette.components.demo.geometry.SphereDemo
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun GeometryComponentScreen(
    component: GeometryComponent,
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
            GeometryComponent.CurveStitch -> CurveStitchDemo(
                modifier = demoModifier,
            )
            GeometryComponent.Grid -> GridDemo(
                modifier = demoModifier,
            )
            GeometryComponent.Sphere -> SphereDemo(
                modifier = demoModifier,
            )
        }
    }
}
