package com.embarrasdf.palette.app.demo.components.navigation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.demo.components.navigation.NavigationComponentScreen
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.ThemeButton
import com.embarrasdf.palette.app.theme.navigation.ThemeGraph
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey

fun NavGraphBuilder.navigationComponentsNavGraph() = navGraph(
    root = NavigationComponentsGraph,
    start = NavigationComponentCatalogRoute,
) {
    route(NavigationComponentCatalogRoute)
    wildcardRoute<NavigationComponentRoute> { pathSegment ->
        NavigationComponentRoute(pathSegment)
    }
}

fun EntryProviderScope<NavKey>.navigationComponentsEntryProvider(navController: NavController) {
    catalogEntry<NavigationComponentCatalogRoute, NavigationComponent>(
        onItemClick = { component ->
            navController.navigate(NavigationComponentRoute(component))
        },
        title = "Navigation",
        onNavigateUp = navController::navigateUp,
        actions = {
            ThemeButton(
                onClick = { navController.navigate(ThemeGraph) },
            )
        },
    )

    entry<NavigationComponentRoute> {
        NavigationComponentScreen(
            component = it.component,
            onNavigateUp = navController::goBack,
            onThemeClick = {
                navController.navigate(ThemeGraph)
            },
        )
    }
}
