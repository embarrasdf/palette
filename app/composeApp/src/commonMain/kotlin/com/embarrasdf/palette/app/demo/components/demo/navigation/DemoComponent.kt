package com.embarrasdf.palette.app.demo.components.demo.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class DemoComponent : CatalogItem {
    Controls,
    ;

    override val title = this.name
}
