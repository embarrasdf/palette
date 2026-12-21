package com.embarrasdf.palette.theme.control

import androidx.compose.runtime.Composable
import com.embarrasdf.palette.theme.component.ComponentTokens
import com.embarrasdf.palette.theme.primitive.PrimitiveTokens
import com.embarrasdf.palette.theme.primitive.font.FontFile
import com.embarrasdf.palette.theme.primitive.font.FontImportResult
import com.embarrasdf.palette.theme.primitive.font.importFontFamilies
import com.embarrasdf.palette.theme.semantic.SemanticTokens

class ThemeController internal constructor(
    private val state: ThemeStateImpl,
) : ThemeState by state {

    fun updatePrimitive(block: (PrimitiveTokens) -> PrimitiveTokens) {
        state.primitive = block(state.primitive)
    }

    /**
     * Adds the fonts in [files] to [PrimitiveTokens.fontFamily], grouped into families by the family
     * name embedded in each file. Files that can't be read are skipped and reported in the result.
     */
    fun importFonts(files: List<FontFile>): FontImportResult {
        val imported = importFontFamilies(files = files, existing = state.primitive.fontFamily)
        updatePrimitive { it.copy(fontFamily = it.fontFamily + imported.composeFontFamilies) }
        return imported.result
    }

    fun updateSemantic(block: (SemanticTokens) -> SemanticTokens) {
        state.semantic = block(state.semantic)
    }

    fun updateComponent(block: (ComponentTokens) -> ComponentTokens) {
        state.component = block(state.component)
    }

    fun setIsDarkMode(isDarkMode: Boolean) {
        state.isDarkMode = isDarkMode
    }
}

@Composable
fun rememberThemeController(): ThemeController {
    val state: ThemeStateImpl = rememberThemeState()
    return ThemeController(state)
}
