package com.embarrasdf.palette.app.theme.semantic.layout.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.semantic.layout.EdgeSlotScreen
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.theme.control.ThemeController

fun NavGraphBuilder.layoutNavGraph() = navGraph(
    root = LayoutGraph,
    start = LayoutCatalogRoute,
) {
    route(LayoutCatalogRoute)
    route(EdgeSlotRoute)
}

fun EntryProviderScope<NavKey>.layoutEntryProvider(
    navController: NavController,
    themeController: ThemeController,
) {
    catalogEntry<LayoutCatalogRoute, Layout>(
        onItemClick = { layout ->
            when (layout) {
                Layout.EdgeSlot -> navController.navigate(EdgeSlotRoute)
            }
        },
        title = "Layout",
        onNavigateUp = navController::goBack,
    )

    entry<EdgeSlotRoute> {
        EdgeSlotScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }
}
