package com.embarrasdf.palette.app.demo.components.color

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.color.navigation.ColorComponent
import com.embarrasdf.palette.components.demo.color.ColorDisplayDemo
import com.embarrasdf.palette.components.demo.color.ColorPickerDemo
import com.embarrasdf.palette.components.demo.color.ColorPickerDialogContentDemo
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun ColorComponentScreen(
    component: ColorComponent,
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
            ColorComponent.ColorDisplay -> ColorDisplayDemo(
                modifier = demoModifier,
            )
            ColorComponent.ColorPicker -> ColorPickerDemo(
                modifier = demoModifier,
            )
            ColorComponent.ColorPickerDialogContent -> ColorPickerDialogContentDemo(
                modifier = demoModifier,
            )
        }
    }
}
