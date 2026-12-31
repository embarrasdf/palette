package com.embarrasdf.palette.theme.component.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import com.embarrasdf.palette.components.core.copy
import com.embarrasdf.palette.components.layout.BoxWithLabelStyle
import com.embarrasdf.palette.components.layout.EdgeLayoutStyle
import com.embarrasdf.palette.components.layout.FloatingActionStyle
import com.embarrasdf.palette.components.layout.PeekSheetStyle
import com.embarrasdf.palette.components.layout.ScaffoldStyle
import com.embarrasdf.palette.components.layout.TopBarStyle
import com.embarrasdf.palette.components.layout.catalog.CatalogStyle
import com.embarrasdf.palette.components.layout.dialog.CancelButtonStyle
import com.embarrasdf.palette.components.layout.dialog.ConfirmButtonRowStyle
import com.embarrasdf.palette.components.layout.dialog.ConfirmButtonStyle
import com.embarrasdf.palette.components.layout.dialog.ConfirmCancelButtonRowStyle
import com.embarrasdf.palette.components.layout.dialog.DeleteConfirmationDialogContentStyle
import com.embarrasdf.palette.components.layout.dialog.DialogContentStyle
import com.embarrasdf.palette.components.layout.dialog.ErrorDialogContentStyle
import com.embarrasdf.palette.components.layout.dialog.IndeterminateProgressDialogContentStyle
import com.embarrasdf.palette.theme.PaletteTheme
import com.embarrasdf.palette.theme.component.core.CoreStyles
import com.embarrasdf.palette.theme.component.core.TextStyles
import com.embarrasdf.palette.theme.semantic.color.ColorToken
import com.embarrasdf.palette.theme.semantic.color.toColor
import com.embarrasdf.palette.theme.semantic.dimension.SizeToken
import com.embarrasdf.palette.theme.semantic.dimension.toSize
import com.embarrasdf.palette.theme.semantic.layout.StackedSlotToken

object LayoutStyles {

    val scaffold: ScaffoldStyle
        @Composable get() = ScaffoldStyle(
            surfaceStyle = CoreStyles.surface.default,
        )

    val edgeLayout: EdgeLayoutStyle
        @Composable get() = EdgeLayoutStyleTokenSet().toEdgeLayoutStyle()

    val peekSheet: PeekSheetStyle
        @Composable get() = PeekSheetStyle(
            contentPadding = PaddingValues(PaletteTheme.semantic.dimension.spacing.none),
        )

    val floatingAction: FloatingActionStyle
        @Composable get() = FloatingActionStyle(
            spacing = PaletteTheme.semantic.dimension.spacing.small,
        )

    val topBar: TopBarStyle
        @Composable get() = TopBarStyle(
            spacing = PaletteTheme.semantic.dimension.spacing.small,
            minHeight = SizeToken.TouchTargetMin.toSize(),
        )

    val boxWithLabel: BoxWithLabelStyle
        @Composable get() = BoxWithLabelStyle(
            labelPlacement = EdgePlacementTokenSet.Stacked(
                stackedEdge = StackedEdge.Top,
                slot = StackedSlotToken.Label,
            ).toEdgePlacement(),
            labelPadding = PaddingValues(PaletteTheme.semantic.dimension.spacing.xs),
            labelStyle = TextStyles.labelSmall,
            borderColor = PaletteTheme.semantic.color.outline,
        )

    val catalog: CatalogStyle
        @Composable get() = CatalogStyle(
            itemSpacing = PaletteTheme.semantic.dimension.spacing.medium,
            itemStyle = CoreStyles.button.secondary,
            itemTextStyle = TextStyles.bodyMedium.copy(
                color = ColorToken.Secondary.toColor(),
            ),
        )

    val confirmButton: ConfirmButtonStyle
        @Composable get() = ConfirmButtonStyle(
            buttonStyle = CoreStyles.button.secondary,
            textStyle = TextStyles.bodyMedium.copy(
                color = ColorToken.Secondary.toColor(),
            ),
        )

    val cancelButton: CancelButtonStyle
        @Composable get() = CancelButtonStyle(
            buttonStyle = CoreStyles.button.secondary,
            textStyle = TextStyles.bodyMedium.copy(
                color = ColorToken.Secondary.toColor(),
            ),
        )

    val confirmButtonRow: ConfirmButtonRowStyle
        @Composable get() = ConfirmButtonRowStyle(confirmButtonStyle = confirmButton)

    val confirmCancelButtonRow: ConfirmCancelButtonRowStyle
        @Composable get() = ConfirmCancelButtonRowStyle(
            confirmButtonStyle = confirmButton,
            cancelButtonStyle = cancelButton,
            spacing = PaletteTheme.semantic.dimension.spacing.medium,
        )

    val dialogContent: DialogContentStyle
        @Composable get() = DialogContentStyle(
            titleStyle = TextStyles.titleLarge.copy(textAlign = TextAlign.Center),
            messageStyle = TextStyles.bodyLarge.copy(textAlign = TextAlign.Center),
            surfaceStyle = CoreStyles.surface.container,
            confirmButtonRowStyle = confirmButtonRow,
            confirmCancelButtonRowStyle = confirmCancelButtonRow,
            spacing = PaletteTheme.semantic.dimension.spacing.medium,
            padding = PaddingValues(PaletteTheme.semantic.dimension.spacing.large),
            titlePadding = PaddingValues(bottom = PaletteTheme.semantic.dimension.spacing.medium),
            messagePadding = PaddingValues(bottom = PaletteTheme.semantic.dimension.spacing.large),
        )

    val errorDialogContent: ErrorDialogContentStyle
        @Composable get() = ErrorDialogContentStyle(dialogContentStyle = dialogContent)

    val deleteConfirmationDialogContent: DeleteConfirmationDialogContentStyle
        @Composable get() = DeleteConfirmationDialogContentStyle(dialogContentStyle = dialogContent)

    val indeterminateProgressDialogContent: IndeterminateProgressDialogContentStyle
        @Composable get() = IndeterminateProgressDialogContentStyle(
            dialogContentStyle = dialogContent,
            progressIndicatorStyle = CoreStyles.indeterminateProgressIndicator,
        )
}
