package com.embarrasdf.palette.theme.semantic.animation.duration

import com.embarrasdf.palette.theme.primitive.DurationPrimitiveToken

/**
 * The theme's duration scale: which step of the primitive duration ramp each magnitude selects.
 * The magnitudes are this theme's decision about what counts as short or long. A context that needs
 * different timing picks a different magnitude rather than redefining one.
 */
data class DurationScheme(
    val none: DurationPrimitiveToken = DurationPrimitiveToken.Duration0,
    val short: DurationPrimitiveToken = DurationPrimitiveToken.Duration150,
    val medium: DurationPrimitiveToken = DurationPrimitiveToken.Duration300,
    val long: DurationPrimitiveToken = DurationPrimitiveToken.Duration500,
    val extraLong: DurationPrimitiveToken = DurationPrimitiveToken.Duration1000,
    val extraExtraLong: DurationPrimitiveToken = DurationPrimitiveToken.Duration2000,
)

val PaletteDurationScheme = DurationScheme()

fun DurationScheme.copy(
    token: DurationToken,
    durationPrimitiveToken: DurationPrimitiveToken,
) = this.copy(
    none = if (token == DurationToken.None) durationPrimitiveToken else this.none,
    short = if (token == DurationToken.Short) durationPrimitiveToken else this.short,
    medium = if (token == DurationToken.Medium) durationPrimitiveToken else this.medium,
    long = if (token == DurationToken.Long) durationPrimitiveToken else this.long,
    extraLong = if (token == DurationToken.ExtraLong) durationPrimitiveToken else this.extraLong,
    extraExtraLong = if (token == DurationToken.ExtraExtraLong) durationPrimitiveToken else this.extraExtraLong,
)
