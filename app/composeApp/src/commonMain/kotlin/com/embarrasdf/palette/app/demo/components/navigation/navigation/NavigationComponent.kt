package com.embarrasdf.palette.app.demo.components.navigation.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class NavigationComponent : CatalogItem {
    BackNavigationButton,
    ;

    override val title = this.name
}
