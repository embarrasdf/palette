package com.embarrasdf.palette.app.demo.components.menu.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.demo.components.menu.MenuComponentScreen
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.ThemeButton
import com.embarrasdf.palette.app.theme.navigation.ThemeGraph
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey

fun NavGraphBuilder.menuComponentsNavGraph() = navGraph(
    root = MenuComponentsGraph,
    start = MenuComponentCatalogRoute,
) {
    route(MenuComponentCatalogRoute)
    wildcardRoute<MenuComponentRoute> { pathSegment ->
        MenuComponentRoute(pathSegment)
    }
}

fun EntryProviderScope<NavKey>.menuComponentsEntryProvider(navController: NavController) {
    catalogEntry<MenuComponentCatalogRoute, MenuComponent>(
        onItemClick = { component ->
            navController.navigate(MenuComponentRoute(component))
        },
        title = "Menu",
        onNavigateUp = navController::navigateUp,
        actions = {
            ThemeButton(
                onClick = { navController.navigate(ThemeGraph) },
            )
        },
    )

    entry<MenuComponentRoute> {
        MenuComponentScreen(
            component = it.component,
            onNavigateUp = navController::goBack,
            onThemeClick = {
                navController.navigate(ThemeGraph)
            },
        )
    }
}
