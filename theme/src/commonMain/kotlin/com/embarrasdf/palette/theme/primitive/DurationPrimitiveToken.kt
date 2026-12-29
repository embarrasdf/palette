package com.embarrasdf.palette.theme.primitive

/**
 * The duration ramp, in milliseconds: the set of durations the theme offers. Each step is named by
 * its default value rather than by what it is for; deciding which step counts as "short" or "long"
 * is a semantic choice. A step can still be retuned — its name is a label on the ramp, as `Blue100`
 * is on a color ramp.
 */
enum class DurationPrimitiveToken(val default: Int) {
    Duration0(default = 0),
    Duration50(default = 50),
    Duration100(default = 100),
    Duration150(default = 150),
    Duration200(default = 200),
    Duration300(default = 300),
    Duration500(default = 500),
    Duration1000(default = 1000),
    Duration2000(default = 2000),
}
