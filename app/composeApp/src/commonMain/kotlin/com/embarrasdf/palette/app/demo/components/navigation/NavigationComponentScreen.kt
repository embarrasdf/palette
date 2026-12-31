package com.embarrasdf.palette.app.demo.components.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.navigation.navigation.NavigationComponent
import com.embarrasdf.palette.components.demo.navigation.BackNavigationButtonDemo
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun NavigationComponentScreen(
    component: NavigationComponent,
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
            NavigationComponent.BackNavigationButton -> BackNavigationButtonDemo(
                modifier = demoModifier,
            )
        }
    }
}
