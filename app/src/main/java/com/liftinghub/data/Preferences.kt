package com.liftinghub.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import com.liftinghub.ui.theme.ThemeMode

/**
 * The app's stored preferences. One private store and one key: the theme mode is the only thing
 * this app writes to disk.
 */
class Preferences(context: Context) {
    private val store = context.getSharedPreferences("preferences", Context.MODE_PRIVATE)
    private val state = mutableStateOf(readThemeMode())

    /** The stored mode, as state: a screen that reads it recomposes when it changes. */
    val themeMode: ThemeMode
        get() = state.value

    /** Applies [mode] at once and remembers it. Every write comes through here. */
    fun setThemeMode(mode: ThemeMode) {
        state.value = mode
        store.edit().putString("theme_mode", mode.name).apply()
    }

    /** A missing or unknown stored name reads as [ThemeMode.System] and never throws. */
    private fun readThemeMode(): ThemeMode {
        val name = store.getString("theme_mode", null)
        return ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.System
    }
}
