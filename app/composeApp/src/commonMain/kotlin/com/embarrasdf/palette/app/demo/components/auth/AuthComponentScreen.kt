package com.embarrasdf.palette.app.demo.components.auth

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.embarrasdf.palette.app.demo.DemoTopBar
import com.embarrasdf.palette.app.demo.components.auth.navigation.AuthComponent
import com.embarrasdf.palette.components.demo.auth.AuthButtonDemo
import com.embarrasdf.palette.components.demo.auth.LogInButtonDemo
import com.embarrasdf.palette.components.demo.auth.LogOutButtonDemo
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.components.layout.Scaffold

@Composable
fun AuthComponentScreen(
    component: AuthComponent,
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
            AuthComponent.Button -> AuthButtonDemo(
                modifier = demoModifier,
            )
            AuthComponent.LogInButton -> LogInButtonDemo(
                modifier = demoModifier,
            )
            AuthComponent.LogOutButton -> LogOutButtonDemo(
                modifier = demoModifier,
            )
        }
    }
}
