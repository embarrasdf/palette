package com.embarrasdf.palette.theme.primitive.font

import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.embarrasdf.palette.theme.primitive.FontFamily
import com.embarrasdf.palette.theme.primitive.PrimitiveTokens
import kotlin.test.Test
import kotlin.test.assertEquals

class FontImportTest {

    private val existing = PrimitiveTokens().fontFamily

    @Test
    fun groupsFilesByFamily() {
        val imported = importFontFamilies(
            files = listOf(
                FontFile("Inter-Regular.ttf", testFontBytes(family = "Inter")),
                FontFile("Lora-Regular.ttf", testFontBytes(family = "Lora")),
                FontFile("Inter-BoldItalic.ttf", testFontBytes(family = "Inter", weight = 700, italic = true)),
            ),
            existing = existing,
        )

        assertEquals(
            listOf(FontFamily.Imported("Inter"), FontFamily.Imported("Lora")),
            imported.result.fontFamilies,
        )
        val inter = imported.composeFontFamilies.getValue(FontFamily.Imported("Inter")) as FontListFontFamily
        assertEquals(
            listOf(FontWeight.Normal to FontStyle.Normal, FontWeight.Bold to FontStyle.Italic),
            inter.fonts.map { it.weight to it.style },
        )
    }

    @Test
    fun registersStandardWeightsWithinVariableAxis() {
        val imported = importFontFamilies(
            files = listOf(FontFile("Inter[wght].ttf", testFontBytes(family = "Inter", weightAxis = 250..700))),
            existing = existing,
        )

        val inter = imported.composeFontFamilies.getValue(FontFamily.Imported("Inter")) as FontListFontFamily
        assertEquals(listOf(300, 400, 500, 600, 700), inter.fonts.map { it.weight.weight })
    }

    @Test
    fun mergesIntoPreviouslyImportedFamily() {
        val first = importFontFamilies(
            files = listOf(FontFile("Inter-Regular.ttf", testFontBytes(family = "Inter"))),
            existing = existing,
        )
        val second = importFontFamilies(
            files = listOf(FontFile("Inter-Bold.ttf", testFontBytes(family = "Inter", weight = 700))),
            existing = existing + first.composeFontFamilies,
        )

        val inter = second.composeFontFamilies.getValue(FontFamily.Imported("Inter")) as FontListFontFamily
        assertEquals(listOf(400, 700), inter.fonts.map { it.weight.weight })
    }

    @Test
    fun reportsUnreadableFilesAndKeepsTheRest() {
        val imported = importFontFamilies(
            files = listOf(
                FontFile("notes.txt", "not a font".encodeToByteArray()),
                FontFile("Inter-Regular.ttf", testFontBytes(family = "Inter")),
            ),
            existing = existing,
        )

        assertEquals(listOf(FontFamily.Imported("Inter")), imported.result.fontFamilies)
        assertEquals(listOf("notes.txt"), imported.result.failures.map { it.fileName })
    }
}
