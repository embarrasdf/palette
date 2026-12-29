package com.embarrasdf.palette.app.demo.components.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.demo.components.Component
import com.embarrasdf.palette.app.demo.components.auth.navigation.AuthComponentsGraph
import com.embarrasdf.palette.app.demo.components.auth.navigation.authComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.auth.navigation.authComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.color.navigation.ColorComponentsGraph
import com.embarrasdf.palette.app.demo.components.color.navigation.colorComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.color.navigation.colorComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.core.navigation.CoreComponentsGraph
import com.embarrasdf.palette.app.demo.components.core.navigation.coreComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.core.navigation.coreComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.demo.navigation.DemoComponentsGraph
import com.embarrasdf.palette.app.demo.components.demo.navigation.demoComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.demo.navigation.demoComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.geometry.navigation.GeometryComponentsGraph
import com.embarrasdf.palette.app.demo.components.geometry.navigation.geometryComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.geometry.navigation.geometryComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.layout.navigation.LayoutComponentsGraph
import com.embarrasdf.palette.app.demo.components.layout.navigation.layoutComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.layout.navigation.layoutComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.media.navigation.MediaComponentsGraph
import com.embarrasdf.palette.app.demo.components.media.navigation.mediaComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.media.navigation.mediaComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.menu.navigation.MenuComponentsGraph
import com.embarrasdf.palette.app.demo.components.menu.navigation.menuComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.menu.navigation.menuComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.money.navigation.MoneyComponentsGraph
import com.embarrasdf.palette.app.demo.components.money.navigation.moneyComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.money.navigation.moneyComponentsNavGraph
import com.embarrasdf.palette.app.demo.components.navigation.navigation.NavigationComponentsGraph
import com.embarrasdf.palette.app.demo.components.navigation.navigation.navigationComponentsEntryProvider
import com.embarrasdf.palette.app.demo.components.navigation.navigation.navigationComponentsNavGraph
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.ThemeButton
import com.embarrasdf.palette.app.theme.navigation.ThemeGraph
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey

fun NavGraphBuilder.componentsNavGraph() = navGraph(
    root = ComponentsGraph,
    start = ComponentCatalogRoute,
) {
    route(ComponentCatalogRoute)
    authComponentsNavGraph()
    colorComponentsNavGraph()
    coreComponentsNavGraph()
    demoComponentsNavGraph()
    geometryComponentsNavGraph()
    layoutComponentsNavGraph()
    mediaComponentsNavGraph()
    menuComponentsNavGraph()
    moneyComponentsNavGraph()
    navigationComponentsNavGraph()
}

fun EntryProviderScope<NavKey>.componentsEntryProvider(navController: NavController) {
    catalogEntry<ComponentCatalogRoute, Component>(
        onItemClick = { component ->
            val targetRoute = when (component) {
                Component.Auth -> AuthComponentsGraph
                Component.Color -> ColorComponentsGraph
                Component.Core -> CoreComponentsGraph
                Component.Demo -> DemoComponentsGraph
                Component.Geometry -> GeometryComponentsGraph
                Component.Layout -> LayoutComponentsGraph
                Component.Media -> MediaComponentsGraph
                Component.Menu -> MenuComponentsGraph
                Component.Money -> MoneyComponentsGraph
                Component.Navigation -> NavigationComponentsGraph
            }
            navController.navigate(targetRoute)
        },
        title = "Components",
        onNavigateUp = navController::navigateUp,
        actions = {
            ThemeButton(
                onClick = { navController.navigate(ThemeGraph) },
            )
        },
    )
    authComponentsEntryProvider(navController)
    colorComponentsEntryProvider(navController)
    coreComponentsEntryProvider(navController)
    demoComponentsEntryProvider(navController)
    geometryComponentsEntryProvider(navController)
    layoutComponentsEntryProvider(navController)
    mediaComponentsEntryProvider(navController)
    menuComponentsEntryProvider(navController)
    moneyComponentsEntryProvider(navController)
    navigationComponentsEntryProvider(navController)
}
