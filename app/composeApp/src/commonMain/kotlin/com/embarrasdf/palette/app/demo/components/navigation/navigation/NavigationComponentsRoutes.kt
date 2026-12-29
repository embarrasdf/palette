package com.embarrasdf.palette.app.demo.components.navigation.navigation

import com.embarrasdf.palette.navigation.EnumNavKey
import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.PathSegment
import com.embarrasdf.palette.navigation.toEnumEntry
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface NavigationComponentsRoute : NavKey

@Serializable
@SerialName("navigation-components")
data object NavigationComponentsGraph : NavigationComponentsRoute, NavGraphRoute {
    override val pathSegment = "navigation".toPathSegment()
}

@Serializable
@SerialName("navigation-catalog")
data object NavigationComponentCatalogRoute : NavigationComponentsRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("navigation-component")
data class NavigationComponentRoute(
    override val ordinal: Int,
) : NavigationComponentsRoute, EnumNavKey<NavigationComponent> {
    override val entries = NavigationComponent.entries

    val component get() = value
    constructor(component: NavigationComponent) : this(component.ordinal)
    constructor(pathSegment: PathSegment) : this(component = pathSegment.toEnumEntry(NavigationComponent.entries))
}
