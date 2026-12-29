package com.embarrasdf.palette.app.demo.components.demo.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.demo.components.demo.DemoComponentScreen
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.ThemeButton
import com.embarrasdf.palette.app.theme.navigation.ThemeGraph
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey

fun NavGraphBuilder.demoComponentsNavGraph() = navGraph(
    root = DemoComponentsGraph,
    start = DemoComponentCatalogRoute,
) {
    route(DemoComponentCatalogRoute)
    wildcardRoute<DemoComponentRoute> { pathSegment ->
        DemoComponentRoute(pathSegment)
    }
}

fun EntryProviderScope<NavKey>.demoComponentsEntryProvider(navController: NavController) {
    catalogEntry<DemoComponentCatalogRoute, DemoComponent>(
        onItemClick = { component ->
            navController.navigate(DemoComponentRoute(component))
        },
        title = "Demo",
        onNavigateUp = navController::navigateUp,
        actions = {
            ThemeButton(
                onClick = { navController.navigate(ThemeGraph) },
            )
        },
    )

    entry<DemoComponentRoute> {
        DemoComponentScreen(
            component = it.component,
            onNavigateUp = navController::goBack,
            onThemeClick = {
                navController.navigate(ThemeGraph)
            },
        )
    }
}
