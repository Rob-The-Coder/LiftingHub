package com.liftinghub.data

import android.content.Context
import android.content.SharedPreferences
import com.liftinghub.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Pins the one stored preference: the default, the write and the read-back through a second
 * instance, and an unknown stored name falling back to System instead of throwing.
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
}
