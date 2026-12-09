package com.embarrasdf.palette.app.demo.components.layout.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.demo.components.layout.LayoutComponentScreen
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.ThemeButton
import com.embarrasdf.palette.app.theme.navigation.ThemeGraph
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey

fun NavGraphBuilder.layoutComponentsNavGraph() = navGraph(
    root = LayoutComponentsGraph,
    start = LayoutComponentCatalogRoute,
) {
    route(LayoutComponentCatalogRoute)
    wildcardRoute<LayoutComponentRoute> { pathSegment ->
        LayoutComponentRoute(pathSegment)
    }
}

fun EntryProviderScope<NavKey>.layoutComponentsEntryProvider(navController: NavController) {
    catalogEntry<LayoutComponentCatalogRoute, LayoutComponent>(
        onItemClick = { component ->
            navController.navigate(LayoutComponentRoute(component))
        },
        title = "Layout",
        onNavigateUp = navController::navigateUp,
        actions = {
            ThemeButton(
                onClick = { navController.navigate(ThemeGraph) },
            )
        },
    )

    entry<LayoutComponentRoute> {
        LayoutComponentScreen(
            component = it.component,
            onNavigateUp = navController::goBack,
            onThemeClick = {
                navController.navigate(ThemeGraph)
            },
        )
    }
}
