package com.embarrasdf.palette.app.theme.semantic

import com.embarrasdf.palette.components.layout.catalog.CatalogItem

enum class SemanticItem : CatalogItem {
    Color,
    Dimension,
    Format,
    Interaction,
    Layout,
    Shape,
    Typography,
    ;

    override val title = name
}
