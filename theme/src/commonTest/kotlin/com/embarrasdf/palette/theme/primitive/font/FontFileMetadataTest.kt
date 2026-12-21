package com.embarrasdf.palette.theme.primitive.font

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FontFileMetadataTest {

    @Test
    fun readsFamilyWeightAndStyle() {
        val metadata = parseFontFileMetadata(
            testFontBytes(family = "Inter", subfamily = "Bold Italic", weight = 700, italic = true),
        )

        assertEquals("Inter", metadata.familyName)
        assertEquals("Bold Italic", metadata.subfamilyName)
        assertEquals(700, metadata.weight)
        assertTrue(metadata.isItalic)
        assertNull(metadata.weightAxis)
    }

    @Test
    fun prefersTypographicFamilyName() {
        // Static fonts often put the weight in the legacy family name, e.g. "Inter SemiBold".
        val metadata = parseFontFileMetadata(
            testFontBytes(family = "Inter SemiBold", typographicFamily = "Inter", weight = 600),
        )

        assertEquals("Inter", metadata.familyName)
    }

    @Test
    fun readsVariableWeightAxis() {
        val metadata = parseFontFileMetadata(testFontBytes(family = "Inter", weightAxis = 100..900))

        assertEquals(100..900, metadata.weightAxis)
    }

    @Test
    fun acceptsOpenTypeCff() {
        val metadata = parseFontFileMetadata(testFontBytes(family = "Source", sfntVersion = 0x4F54544F))

        assertEquals("Source", metadata.familyName)
    }

    @Test
    fun rejectsWoff2() {
        val bytes = testFontBytes(family = "Inter", sfntVersion = 0x774F4632)

        val error = assertFailsWith<FontFormatException> { parseFontFileMetadata(bytes) }
        assertTrue("WOFF" in error.message.orEmpty())
    }

    @Test
    fun rejectsTruncatedFile() {
        val bytes = testFontBytes(family = "Inter").copyOf(40)

        assertFailsWith<FontFormatException> { parseFontFileMetadata(bytes) }
    }

    @Test
    fun rejectsNonFont() {
        assertFailsWith<FontFormatException> { parseFontFileMetadata("hello world".encodeToByteArray()) }
    }
}
