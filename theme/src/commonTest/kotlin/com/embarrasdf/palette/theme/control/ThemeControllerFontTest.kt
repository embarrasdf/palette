package com.embarrasdf.palette.theme.control

import com.embarrasdf.palette.theme.platform.Platform
import com.embarrasdf.palette.theme.primitive.FontFamily
import com.embarrasdf.palette.theme.primitive.font.FontFile
import com.embarrasdf.palette.theme.primitive.font.testFontBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemeControllerFontTest {

    private val controller = ThemeController(ThemeStateImpl(isDarkModeInitial = false))

    @Test
    fun importedFontsAreAddedToPrimitiveTokensAndAvailable() {
        val result = controller.importFonts(listOf(FontFile("Lora.ttf", testFontBytes(family = "Lora"))))

        assertEquals(listOf(FontFamily.Imported("Lora")), result.fontFamilies)
        assertTrue(FontFamily.Imported("Lora") in controller.primitive.fontFamily)
        assertTrue(FontFamily.Imported("Lora") in controller.availableFontFamilies)
    }

    @Test
    fun availableFontFamiliesExcludesFamiliesUnsupportedOnThisPlatform() {
        assertEquals(
            FontFamily.generic.filter { it.isSupportedOn(Platform.current) },
            controller.availableFontFamilies,
        )
    }
}
