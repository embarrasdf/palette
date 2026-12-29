package com.embarrasdf.palette.app.demo.components.layout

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
        when (component) {
            LayoutComponent.BoxWithLabel -> BoxWithLabelDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.Catalog -> CatalogDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.ConfirmCancelButtonRow -> ConfirmCancelButtonRowDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.DeleteConfirmationDialogContent -> DeleteConfirmationDialogContentDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.DialogContent -> DialogContentDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.EdgeLayout -> EdgeLayoutDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.ErrorDialogContent -> ErrorDialogContentDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.FloatingAction -> FloatingActionDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.IndeterminateProgressDialogContent -> IndeterminateProgressDialogContentDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.PeekSheet -> PeekSheetDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.Scaffold -> ScaffoldDemo(
                modifier = Modifier.padding(innerPadding),
            )
            LayoutComponent.TopBar -> TopBarDemo(
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
