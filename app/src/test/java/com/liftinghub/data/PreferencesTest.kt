package com.liftinghub.data

import android.content.Context
import android.content.SharedPreferences
import com.liftinghub.ui.theme.PaletteStyleOption
import com.liftinghub.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Pins the stored preferences: the defaults, the writes and the read-back through a second
 * instance, and an unknown stored name or a wrongly typed value falling back to the default
 * instead of throwing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PreferencesTest {

    private lateinit var context: Context
    private lateinit var store: SharedPreferences

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        store = context.getSharedPreferences("preferences", Context.MODE_PRIVATE)
        store.edit().clear().commit()
    }

    @Test
    fun `a fresh instance reads System`() {
        assertEquals(ThemeMode.System, Preferences(context).themeMode)
    }

    @Test
    fun `a fresh instance reads Material You on`() {
        assertTrue(Preferences(context).materialYou)
    }

    @Test
    fun `a fresh instance reads the default Theme colour`() {
        assertEquals(0xFF6750A4.toInt(), Preferences(context).themeColour)
    }

    @Test
    fun `a written Theme colour reads back, stores one key and outlives the instance`() {
        val preferences = Preferences(context)
        preferences.setThemeColour(0xFF006A6A.toInt())

        assertEquals(0xFF006A6A.toInt(), preferences.themeColour)
        assertEquals(mapOf("theme_colour" to 0xFF006A6A.toInt()), store.all)
        assertEquals(0xFF006A6A.toInt(), Preferences(context).themeColour)
    }

    @Test
    fun `a wrongly typed Theme colour value reads the default and never throws`() {
        store.edit().putString("theme_colour", "teal").commit()

        assertEquals(0xFF6750A4.toInt(), Preferences(context).themeColour)
    }

    @Test
    fun `a fresh instance reads Tonal spot`() {
        assertEquals(PaletteStyleOption.TonalSpot, Preferences(context).paletteStyle)
    }

    @Test
    fun `a written palette style reads back, stores one key and outlives the instance`() {
        val preferences = Preferences(context)
        preferences.setPaletteStyle(PaletteStyleOption.Expressive)

        assertEquals(PaletteStyleOption.Expressive, preferences.paletteStyle)
        assertEquals(mapOf("palette_style" to "Expressive"), store.all)
        assertEquals(PaletteStyleOption.Expressive, Preferences(context).paletteStyle)
    }

    @Test
    fun `an unknown stored palette style name reads Tonal spot`() {
        store.edit().putString("palette_style", "Fidelity").commit()

        assertEquals(PaletteStyleOption.TonalSpot, Preferences(context).paletteStyle)
    }

    @Test
    fun `turning Material You off reads back, stores one key and outlives the instance`() {
        val preferences = Preferences(context)
        preferences.setMaterialYou(false)

        assertFalse(preferences.materialYou)
        assertEquals(mapOf("material_you" to false), store.all)
        assertFalse(Preferences(context).materialYou)
    }

    @Test
    fun `a wrongly typed Material You value reads the default and never throws`() {
        store.edit().putString("material_you", "yes").commit()

        assertTrue(Preferences(context).materialYou)
    }

    @Test
    fun `a written mode reads back, stores one key and outlives the instance`() {
        val preferences = Preferences(context)
        preferences.setThemeMode(ThemeMode.Dark)

        assertEquals(ThemeMode.Dark, preferences.themeMode)
        assertEquals(mapOf("theme_mode" to "Dark"), store.all)
        assertEquals(ThemeMode.Dark, Preferences(context).themeMode)
    }

    @Test
    fun `an unknown stored name reads System`() {
        store.edit().putString("theme_mode", "Sepia").commit()

        assertEquals(ThemeMode.System, Preferences(context).themeMode)
    }

    @Test
    fun `a missing key reads both update switches off`() {
        val preferences = Preferences(context)

        assertFalse(preferences.updateAutoCheck)
        assertFalse(preferences.updateDevBuilds)
    }

    @Test
    fun `both switches read back through a second instance`() {
        val preferences = Preferences(context)
        preferences.setUpdateAutoCheck(true)
        preferences.setUpdateDevBuilds(true)

        assertTrue(preferences.updateAutoCheck)
        assertTrue(preferences.updateDevBuilds)
        assertEquals(mapOf("update_auto_check" to true, "update_dev_builds" to true), store.all)

        val reread = Preferences(context)
        assertTrue(reread.updateAutoCheck)
        assertTrue(reread.updateDevBuilds)
    }

    @Test
    fun `a wrongly typed stored value reads the default and never throws`() {
        store.edit()
            .putString("update_auto_check", "yes")
            .putString("update_dev_builds", "yes")
            .commit()

        val preferences = Preferences(context)
        assertFalse(preferences.updateAutoCheck)
        assertFalse(preferences.updateDevBuilds)
    }

    @Test
    fun `a missing last-check stamp reads zero`() {
        assertEquals(0L, Preferences(context).updateLastCheck)
    }

    @Test
    fun `a written last-check stamp reads back through a second instance`() {
        val preferences = Preferences(context)
        preferences.setUpdateLastCheck(1_766_000_000_000L)

        assertEquals(1_766_000_000_000L, preferences.updateLastCheck)
        assertEquals(mapOf("update_last_check" to 1_766_000_000_000L), store.all)
        assertEquals(1_766_000_000_000L, Preferences(context).updateLastCheck)
    }

    @Test
    fun `a wrongly typed last-check stamp reads zero and never throws`() {
        store.edit().putString("update_last_check", "yesterday").commit()

        assertEquals(0L, Preferences(context).updateLastCheck)
    }
}
