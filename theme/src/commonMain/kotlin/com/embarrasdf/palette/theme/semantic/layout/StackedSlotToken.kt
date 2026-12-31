package com.embarrasdf.palette.theme.semantic.layout

import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken

/** Roles for content above or below the main content, on its top or bottom edge. */
enum class StackedSlotToken(override val default: EdgeSlotTokenSet) : EdgeSlotToken {
    /** Content such as supporting text. */
    Default(EdgeSlotTokenSet(alignment = EdgeAlignment.Center, spacing = SpacingToken.XS)),

    /** A label that names the main content. */
    Label(EdgeSlotTokenSet(alignment = EdgeAlignment.Start, spacing = SpacingToken.Small)),
}
