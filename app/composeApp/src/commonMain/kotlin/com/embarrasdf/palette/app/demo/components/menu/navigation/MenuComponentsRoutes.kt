package com.embarrasdf.palette.app.demo.components.menu.navigation

import com.embarrasdf.palette.navigation.EnumNavKey
import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.PathSegment
import com.embarrasdf.palette.navigation.toEnumEntry
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface MenuComponentsRoute : NavKey

@Serializable
@SerialName("menu-components")
data object MenuComponentsGraph : MenuComponentsRoute, NavGraphRoute {
    override val pathSegment = "menu".toPathSegment()
}

@Serializable
@SerialName("menu-catalog")
data object MenuComponentCatalogRoute : MenuComponentsRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("menu-component")
data class MenuComponentRoute(
    override val ordinal: Int,
) : MenuComponentsRoute, EnumNavKey<MenuComponent> {
    override val entries = MenuComponent.entries

    val component get() = value
    constructor(component: MenuComponent) : this(component.ordinal)
    constructor(pathSegment: PathSegment) : this(component = pathSegment.toEnumEntry(MenuComponent.entries))
}
