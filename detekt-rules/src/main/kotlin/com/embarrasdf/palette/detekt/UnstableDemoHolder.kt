package com.embarrasdf.palette.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtClass

/** Reports a demo's State or Control class that isn't annotated with `@Stable`. */
class UnstableDemoHolder(config: Config) :
    Rule(
        config = config,
        description = "A demo's State and Control classes must be @Stable.",
    ) {

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        val name = klass.name ?: return
        if (HolderSuffixes.none(name::endsWith)) return
        if (klass.annotationEntries.any { it.shortName?.asString() == "Stable" }) return
        report(Finding(entity = Entity.atName(klass), message = "Annotate $name with @Stable."))
    }

    private companion object {
        val HolderSuffixes = listOf("DemoState", "DemoControl")
    }
}
