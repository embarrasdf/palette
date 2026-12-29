package com.embarrasdf.palette.theme.semantic.layout

import com.embarrasdf.palette.components.layout.EdgeAlignment
import com.embarrasdf.palette.theme.semantic.spacing.SpacingToken

/** Roles for content beside the main content, on its leading or trailing edge. */
enum class InlineSlotToken(override val default: EdgeSlotTokenSet) : EdgeSlotToken {
    /** Content such as an icon or toggle next to a text field's text. */
    Default(EdgeSlotTokenSet(alignment = EdgeAlignment.Center, spacing = SpacingToken.Small)),
}
