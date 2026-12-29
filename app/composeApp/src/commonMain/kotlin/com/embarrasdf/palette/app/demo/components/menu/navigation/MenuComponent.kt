package com.embarrasdf.palette.app.demo.components.menu.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class MenuComponent : CatalogItem {
    ContextMenu,
    DropdownMenu,
    ;

    override val title = this.name
}
