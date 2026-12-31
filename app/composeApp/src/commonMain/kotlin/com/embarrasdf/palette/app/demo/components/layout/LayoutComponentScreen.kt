package com.embarrasdf.palette.app.demo.components.layout

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.layout.navigation.LayoutComponent
import com.embarrasdf.palette.components.demo.layout.BoxWithLabelDemo
import com.embarrasdf.palette.components.demo.layout.EdgeLayoutDemo
import com.embarrasdf.palette.components.demo.layout.FloatingActionDemo
import com.embarrasdf.palette.components.demo.layout.PeekSheetDemo
import com.embarrasdf.palette.components.demo.layout.ScaffoldDemo
import com.embarrasdf.palette.components.demo.layout.TopBarDemo
import com.embarrasdf.palette.components.demo.layout.catalog.CatalogDemo
import com.embarrasdf.palette.components.demo.layout.dialog.ConfirmCancelButtonRowDemo
import com.embarrasdf.palette.components.demo.layout.dialog.DeleteConfirmationDialogContentDemo
import com.embarrasdf.palette.components.demo.layout.dialog.DialogContentDemo
import com.embarrasdf.palette.components.demo.layout.dialog.ErrorDialogContentDemo
import com.embarrasdf.palette.components.demo.layout.dialog.IndeterminateProgressDialogContentDemo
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
        val demoModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
        when (component) {
            LayoutComponent.BoxWithLabel -> BoxWithLabelDemo(
                modifier = demoModifier,
            )
            LayoutComponent.Catalog -> CatalogDemo(
                modifier = demoModifier,
            )
            LayoutComponent.ConfirmCancelButtonRow -> ConfirmCancelButtonRowDemo(
                modifier = demoModifier,
            )
            LayoutComponent.DeleteConfirmationDialogContent -> DeleteConfirmationDialogContentDemo(
                modifier = demoModifier,
            )
            LayoutComponent.DialogContent -> DialogContentDemo(
                modifier = demoModifier,
            )
            LayoutComponent.EdgeLayout -> EdgeLayoutDemo(
                modifier = demoModifier,
            )
            LayoutComponent.ErrorDialogContent -> ErrorDialogContentDemo(
                modifier = demoModifier,
            )
            LayoutComponent.FloatingAction -> FloatingActionDemo(
                modifier = demoModifier,
            )
            LayoutComponent.IndeterminateProgressDialogContent -> IndeterminateProgressDialogContentDemo(
                modifier = demoModifier,
            )
            LayoutComponent.PeekSheet -> PeekSheetDemo(
                modifier = demoModifier,
            )
            LayoutComponent.Scaffold -> ScaffoldDemo(
                modifier = demoModifier,
            )
            LayoutComponent.TopBar -> TopBarDemo(
                modifier = demoModifier,
            )
        }
    }
}
