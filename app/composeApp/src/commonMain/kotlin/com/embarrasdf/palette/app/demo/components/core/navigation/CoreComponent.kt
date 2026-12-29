package com.embarrasdf.palette.app.demo.components.core.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class CoreComponent : CatalogItem {
    Button,
    Checkbox,
    ChevronButton,
    ChevronIcon,
    Divider,
    Icon,
    IndeterminateProgressIndicator,
    RevealToggle,
    SecureTextField,
    Slider,
    Surface,
    Text,
    TextField,
    Toggle,
    ToggleButton,
    ;

    override val title = this.name
}
