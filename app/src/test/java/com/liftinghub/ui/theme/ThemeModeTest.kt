package com.liftinghub.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins the mode to scheme mapping. Pure Kotlin: the device answer is a parameter, not an Android
 * call, so a plain JVM test covers every pair.
 */
class ThemeModeTest {

    @Test
    fun `System follows the device`() {
        assertTrue(ThemeMode.System.isDark(systemInDark = true))
        assertFalse(ThemeMode.System.isDark(systemInDark = false))
    }

    @Test
    fun `Light is never dark`() {
        assertFalse(ThemeMode.Light.isDark(systemInDark = true))
        assertFalse(ThemeMode.Light.isDark(systemInDark = false))
    }

    @Test
    fun `Dark is always dark`() {
        assertTrue(ThemeMode.Dark.isDark(systemInDark = true))
        assertTrue(ThemeMode.Dark.isDark(systemInDark = false))
    }
}
