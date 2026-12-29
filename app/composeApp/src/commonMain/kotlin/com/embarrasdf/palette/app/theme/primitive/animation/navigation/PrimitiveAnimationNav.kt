package com.embarrasdf.palette.app.theme.primitive.animation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.primitive.animation.DurationScreen
import com.embarrasdf.palette.app.theme.primitive.animation.EasingScreen
import com.embarrasdf.palette.app.theme.primitive.animation.SpringScreen
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.theme.control.ThemeController

fun NavGraphBuilder.primitiveAnimationNavGraph() = navGraph(
    root = PrimitiveAnimationGraph,
    start = PrimitiveAnimationCatalogRoute,
) {
    route(PrimitiveAnimationCatalogRoute)
    route(PrimitiveDurationRoute)
    route(PrimitiveEasingRoute)
    route(PrimitiveSpringRoute)
}

fun EntryProviderScope<NavKey>.primitiveAnimationEntryProvider(
    navController: NavController,
    themeController: ThemeController,
) {
    catalogEntry<PrimitiveAnimationCatalogRoute, PrimitiveAnimation>(
        onItemClick = { animation ->
            when (animation) {
                PrimitiveAnimation.Duration -> navController.navigate(PrimitiveDurationRoute)
                PrimitiveAnimation.Easing -> navController.navigate(PrimitiveEasingRoute)
                PrimitiveAnimation.Spring -> navController.navigate(PrimitiveSpringRoute)
            }
        },
        title = "Animation",
        onNavigateUp = navController::goBack,
    )

    entry<PrimitiveDurationRoute> {
        DurationScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<PrimitiveEasingRoute> {
        EasingScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<PrimitiveSpringRoute> {
        SpringScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }
}
