package com.embarrasdf.palette.app.demo.components.layout.navigation

import com.embarrasdf.palette.navigation.EnumNavKey
import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.PathSegment
import com.embarrasdf.palette.navigation.toEnumEntry
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface LayoutComponentsRoute : NavKey

@Serializable
@SerialName("layout-components")
data object LayoutComponentsGraph : LayoutComponentsRoute, NavGraphRoute {
    override val pathSegment = "layout".toPathSegment()
}

@Serializable
@SerialName("layout-catalog")
data object LayoutComponentCatalogRoute : LayoutComponentsRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("layout-component")
data class LayoutComponentRoute(
    override val ordinal: Int,
) : LayoutComponentsRoute, EnumNavKey<LayoutComponent> {
    override val entries = LayoutComponent.entries

    val component get() = value
    constructor(component: LayoutComponent) : this(component.ordinal)
    constructor(pathSegment: PathSegment) : this(component = pathSegment.toEnumEntry(LayoutComponent.entries))
}
