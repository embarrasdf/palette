package com.embarrasdf.palette.app.demo.components.layout.navigation

import com.embarrasdf.palette.components.layout.catalog.CatalogItem
import kotlinx.serialization.Serializable

@Serializable
enum class LayoutComponent : CatalogItem {
    BoxWithLabel,
    Catalog,
    ConfirmCancelButtonRow,
    DeleteConfirmationDialogContent,
    DialogContent,
    EdgeLayout,
    ErrorDialogContent,
    FloatingAction,
    IndeterminateProgressDialogContent,
    PeekSheet,
    Scaffold,
    TopBar,
    ;

    override val title = this.name
}
