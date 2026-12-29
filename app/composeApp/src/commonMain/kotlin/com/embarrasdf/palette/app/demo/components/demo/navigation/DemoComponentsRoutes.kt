package com.embarrasdf.palette.app.demo.components.demo.navigation

import com.embarrasdf.palette.navigation.EnumNavKey
import com.embarrasdf.palette.navigation.NavGraphRoute
import com.embarrasdf.palette.navigation.NavKey
import com.embarrasdf.palette.navigation.PathSegment
import com.embarrasdf.palette.navigation.toEnumEntry
import com.embarrasdf.palette.navigation.toPathSegment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface DemoComponentsRoute : NavKey

@Serializable
@SerialName("demo-components")
data object DemoComponentsGraph : DemoComponentsRoute, NavGraphRoute {
    override val pathSegment = "demo".toPathSegment()
}

@Serializable
@SerialName("demo-catalog")
data object DemoComponentCatalogRoute : DemoComponentsRoute {
    override val pathSegment = "catalog".toPathSegment()
}

@Serializable
@SerialName("demo-component")
data class DemoComponentRoute(
    override val ordinal: Int,
) : DemoComponentsRoute, EnumNavKey<DemoComponent> {
    override val entries = DemoComponent.entries

    val component get() = value
    constructor(component: DemoComponent) : this(component.ordinal)
    constructor(pathSegment: PathSegment) : this(component = pathSegment.toEnumEntry(DemoComponent.entries))
}
