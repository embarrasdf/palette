package com.embarrasdf.palette.detekt

import dev.detekt.api.Config
import dev.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals

class UnstableDemoHolderTest {

    private val rule = UnstableDemoHolder(Config.empty)

    @Test
    fun reportsStateAndControlWithoutStable() {
        val findings = rule.lint(
            """
            class TextDemoState
            class TextDemoControl
            """.trimIndent(),
            compile = false,
        )

        assertEquals(
            listOf("Annotate TextDemoState with @Stable.", "Annotate TextDemoControl with @Stable."),
            findings.map { it.message },
        )
    }

    @Test
    fun acceptsStableAndOtherClasses() {
        val findings = rule.lint(
            """
            @Stable
            class TextDemoState
            class TextState
            """.trimIndent(),
            compile = false,
        )

        assertEquals(emptyList(), findings)
    }
}
