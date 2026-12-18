package com.deuna.maven.shared

import com.deuna.maven.shared.enums.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DarkModeConfigTest {

    private val default = ThemeMode.DARK_BACKGROUND_COLOR

    @Test
    fun parsesValidUppercaseHex() {
        assertEquals(0xFF112233.toInt(), DarkModeConfig.parseHexColor("#112233"))
        assertEquals(0xFFAABBCC.toInt(), DarkModeConfig.parseHexColor("#AABBCC"))
    }

    @Test
    fun parsesLowercaseAndMixedCase() {
        assertEquals(0xFFAABBCC.toInt(), DarkModeConfig.parseHexColor("#aabbcc"))
        assertEquals(0xFFAABBCC.toInt(), DarkModeConfig.parseHexColor("#aAbBcC"))
    }

    @Test
    fun trimsWhitespace() {
        assertEquals(0xFF010203.toInt(), DarkModeConfig.parseHexColor("  #010203 \n"))
    }

    @Test
    fun rejectsMissingHash() {
        assertNull(DarkModeConfig.parseHexColor("112233"))
    }

    @Test
    fun rejectsAlphaEightDigits() {
        assertNull(DarkModeConfig.parseHexColor("#80112233"))
    }

    @Test
    fun rejectsShorthand() {
        assertNull(DarkModeConfig.parseHexColor("#fff"))
    }

    @Test
    fun rejectsEmptyBlankAndNull() {
        assertNull(DarkModeConfig.parseHexColor(""))
        assertNull(DarkModeConfig.parseHexColor("   "))
        assertNull(DarkModeConfig.parseHexColor(null))
    }

    @Test
    fun rejectsGarbage() {
        assertNull(DarkModeConfig.parseHexColor("#GGGGGG"))
        assertNull(DarkModeConfig.parseHexColor("red"))
        assertNull(DarkModeConfig.parseHexColor("#12 456"))
        assertNull(DarkModeConfig.parseHexColor("##112233"))
        assertNull(DarkModeConfig.parseHexColor("#1122334"))
    }

    @Test
    fun resolvesConfigColorOrFallsBackToDefault() {
        assertEquals(0xFF112233.toInt(), DarkModeConfig.resolveDarkBackgroundColor(DarkModeConfig("#112233")))
        assertEquals(default, DarkModeConfig.resolveDarkBackgroundColor(null))
        assertEquals(default, DarkModeConfig.resolveDarkBackgroundColor(DarkModeConfig()))
        assertEquals(default, DarkModeConfig.resolveDarkBackgroundColor(DarkModeConfig("nope")))
        assertEquals(default, DarkModeConfig.resolveDarkBackgroundColor(DarkModeConfig("#80112233")))
    }
}
