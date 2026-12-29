package com.embarrasdf.palette.app.theme.component.auth.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.component.auth.AuthButtonStyleScreen
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.theme.control.ThemeController

fun NavGraphBuilder.authNavGraph() = navGraph(
    root = AuthGraph,
    start = AuthCatalogRoute,
) {
    route(AuthCatalogRoute)
    route(AuthButtonStylesRoute)
}

fun EntryProviderScope<NavKey>.authEntryProvider(
    navController: NavController,
    themeController: ThemeController,
) {
    catalogEntry<AuthCatalogRoute, AuthStyleItem>(
        onItemClick = { style ->
            when (style) {
                AuthStyleItem.AuthButton -> navController.navigate(AuthButtonStylesRoute)
            }
        },
        title = "Auth",
        onNavigateUp = navController::goBack,
    )

    entry<AuthButtonStylesRoute> {
        AuthButtonStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }
}
