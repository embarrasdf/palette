package com.embarrasdf.palette.app.demo.components.menu

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.menu.navigation.MenuComponent
import com.embarrasdf.palette.components.demo.menu.ContextMenuDemo
import com.embarrasdf.palette.components.demo.menu.DropdownMenuDemo
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun MenuComponentScreen(
    component: MenuComponent,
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
            MenuComponent.ContextMenu -> ContextMenuDemo(
                modifier = demoModifier,
            )
            MenuComponent.DropdownMenu -> DropdownMenuDemo(
                modifier = demoModifier,
            )
        }
    }
}
