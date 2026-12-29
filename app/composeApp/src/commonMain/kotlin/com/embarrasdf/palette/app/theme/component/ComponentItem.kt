package com.embarrasdf.palette.app.theme.component

import com.embarrasdf.palette.components.layout.catalog.CatalogItem

enum class ComponentItem : CatalogItem {
    Auth,
    Core,
    ;

    override val title = name
}
