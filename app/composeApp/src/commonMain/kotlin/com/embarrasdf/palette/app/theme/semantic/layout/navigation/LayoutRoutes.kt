package com.embarrasdf.palette.app.theme.semantic.layout.navigation

import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface LayoutRoute : NavKey

@Serializable
@SerialName("theme-layout")
data object LayoutGraph : LayoutRoute, NavGraphRoute {
    override val pathSegment = "layout".toPathSegment()
}

@Serializable
@SerialName("theme-layout-catalog")
data object LayoutCatalogRoute : LayoutRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("edge-slot")
data object EdgeSlotRoute : LayoutRoute {
    override val pathSegment = "edge-slot".toPathSegment()
}
