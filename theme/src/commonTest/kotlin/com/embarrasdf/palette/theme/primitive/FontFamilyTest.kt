package com.embarrasdf.palette.theme.primitive

import com.embarrasdf.palette.theme.platform.Platform
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FontFamilyTest {

    @Test
    fun onlyDefaultGenericFamilyIsSupportedOnWeb() {
        assertEquals(
            listOf(FontFamily.Default),
            FontFamily.generic.filter { it.isSupportedOn(Platform.Web) },
        )
    }

    @Test
    fun allGenericFamiliesAreSupportedOnNativePlatforms() {
        for (platform in Platform.entries - Platform.Web) {
            assertEquals(FontFamily.generic, FontFamily.generic.filter { it.isSupportedOn(platform) })
        }
    }

    @Test
    fun importedFamiliesAreSupportedEverywhere() {
        assertTrue(Platform.entries.all { FontFamily.Imported("Inter").isSupportedOn(it) })
    }

    @Test
    fun defaultPrimitiveTokensContainEveryGenericFamily() {
        assertEquals(FontFamily.generic.toSet(), PrimitiveTokens().fontFamily.keys)
    }

    @Test
    fun genericOrNullRoundTripsName() {
        FontFamily.generic.forEach { assertEquals(it, FontFamily.genericOrNull(it.name)) }
    }
}
