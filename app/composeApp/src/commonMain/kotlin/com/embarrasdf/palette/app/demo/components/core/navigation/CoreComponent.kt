package com.embarrasdf.palette.app.demo.components.core.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class CoreComponent : CatalogItem {
    Button,
    Icon,
    RevealToggle,
    SecureTextField,
    Slider,
    Text,
    TextField,
    Toggle,
    ToggleButton,
    ;

    override val title = this.name
}
