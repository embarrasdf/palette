package com.embarrasdf.palette.app.demo.components.layout.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class LayoutComponent : CatalogItem {
    EdgeLayout,
    ;

    override val title = this.name
}
