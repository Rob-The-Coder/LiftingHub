package com.liftinghub.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pins the Theme colour seeds and the hex parse: the default seed is Purple's own, six hex digits
 * in either case map to an opaque ARGB seed, and anything short, non-hex or empty is null.
 */
class ThemeColourTest {

    @Test
    fun `the default seed is Purple's 6750A4`() {
        assertEquals(0xFF6750A4.toInt(), DefaultThemeColour)
        assertEquals(DefaultThemeColour, ThemeColourPreset.Purple.argb)
        assertEquals("6750A4", themeColourHex(DefaultThemeColour))
    }

    @Test
    fun `six hex digits parse to an opaque ARGB seed`() {
        assertEquals(0xFF6750A4.toInt(), parseThemeColour("6750A4"))
        assertEquals(0xFF006A6A.toInt(), parseThemeColour("006A6A"))
        assertEquals(0xFF006A6A.toInt(), parseThemeColour("006a6a"))
    }

    @Test
    fun `short, non-hex and empty text is null`() {
        assertNull(parseThemeColour("006A"))
        assertNull(parseThemeColour("006A6G"))
        assertNull(parseThemeColour("#006A6A"))
        assertNull(parseThemeColour(""))
        assertNull(parseThemeColour("006A6A0"))
    }
}
