package com.embarrasdf.palette.theme.primitive

/**
 * The duration scale, in milliseconds: how long a timed animation, or the delay before one, takes.
 * The steps carry no design intent; a semantic animation token chooses which step a tempo uses.
 * [None] is a real step, so a zero delay is a token rather than a literal.
 */
enum class DurationPrimitiveToken(val default: Int) {
    None(default = 0),
    Short(default = 150),
    Medium(default = 300),
    Long(default = 500),
    ExtraLong(default = 1000),
    ExtraExtraLong(default = 2000),
}
