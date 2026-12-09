package com.embarrasdf.palette.app.theme.component.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import com.embarrasdf.palette.app.navigation.catalogEntry
import com.embarrasdf.palette.app.theme.component.core.BorderStyleScreen
import com.embarrasdf.palette.app.theme.component.core.ButtonStyleScreen
import com.embarrasdf.palette.app.theme.component.core.CoreStyleItem
import com.embarrasdf.palette.app.theme.component.core.SecureTextFieldStyleScreen
import com.embarrasdf.palette.app.theme.component.core.SurfaceStyleScreen
import com.embarrasdf.palette.app.theme.component.core.TextFieldStyleScreen
import com.embarrasdf.palette.app.theme.component.core.TextStyleScreen
import com.embarrasdf.palette.app.theme.component.core.ToggleButtonStyleScreen
import com.embarrasdf.palette.app.theme.component.core.ToggleStyleScreen
import com.embarrasdf.palette.navigation.NavController
import com.embarrasdf.palette.navigation.NavGraphBuilder
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.theme.control.ThemeController

fun NavGraphBuilder.coreNavGraph() = navGraph(
    root = CoreGraph,
    start = CoreCatalogRoute,
) {
    route(CoreCatalogRoute)
    route(ButtonStylesRoute)
    route(BorderStylesRoute)
    route(SecureTextFieldStylesRoute)
    route(SurfaceStylesRoute)
    route(TextStylesRoute)
    route(TextFieldStylesRoute)
    route(ToggleStylesRoute)
    route(ToggleButtonStylesRoute)
}

fun EntryProviderScope<NavKey>.coreEntryProvider(
    navController: NavController,
    themeController: ThemeController,
) {
    catalogEntry<CoreCatalogRoute, CoreStyleItem>(
        onItemClick = { style ->
            when (style) {
                CoreStyleItem.Border -> navController.navigate(BorderStylesRoute)
                CoreStyleItem.Button -> navController.navigate(ButtonStylesRoute)
                CoreStyleItem.SecureTextField -> navController.navigate(SecureTextFieldStylesRoute)
                CoreStyleItem.Surface -> navController.navigate(SurfaceStylesRoute)
                CoreStyleItem.Text -> navController.navigate(TextStylesRoute)
                CoreStyleItem.TextField -> navController.navigate(TextFieldStylesRoute)
                CoreStyleItem.Toggle -> navController.navigate(ToggleStylesRoute)
                CoreStyleItem.ToggleButton -> navController.navigate(ToggleButtonStylesRoute)
            }
        },
        title = "Core",
        onNavigateUp = navController::goBack,
    )

    coreStyleEntries(navController, themeController)
}

private fun EntryProviderScope<NavKey>.coreStyleEntries(
    navController: NavController,
    themeController: ThemeController,
) {
    entry<BorderStylesRoute> {
        BorderStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<ButtonStylesRoute> {
        ButtonStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<SecureTextFieldStylesRoute> {
        SecureTextFieldStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<SurfaceStylesRoute> {
        SurfaceStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<TextStylesRoute> {
        TextStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<TextFieldStylesRoute> {
        TextFieldStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<ToggleStylesRoute> {
        ToggleStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }

    entry<ToggleButtonStylesRoute> {
        ToggleButtonStyleScreen(
            themeController = themeController,
            onNavigateUp = navController::goBack,
        )
    }
}
