package com.embarrasdf.palette.detekt

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

/**
 * Checks for rules that only apply to palette. Turn each one on in `config/config.yml`. Checks that any
 * Compose repository could use belong in gradle-plugins.
 */
class PaletteRuleSetProvider : RuleSetProvider {
    override val ruleSetId = RuleSetId("palette")

    override fun instance() = RuleSet(
        id = ruleSetId,
        rules = listOf(::UnstableDemoHolder),
    )
}
