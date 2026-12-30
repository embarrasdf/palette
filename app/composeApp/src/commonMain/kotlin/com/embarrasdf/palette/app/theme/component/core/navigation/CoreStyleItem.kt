package com.embarrasdf.palette.app.theme.component.core.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem

enum class CoreStyleItem : CatalogItem {
    Border,
    Button,
    SecureTextField,
    Surface,
    Text,
    TextField,
    Toggle,
    ToggleButton,
    ;

    override val title = name
}
