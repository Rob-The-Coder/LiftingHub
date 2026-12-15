package com.liftinghub.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import com.liftinghub.ui.appVersionName
import com.liftinghub.ui.theme.DefaultThemeColour
import com.liftinghub.ui.theme.PaletteStyleOption
import com.liftinghub.ui.theme.ThemeMode

/**
 * The app's stored preferences. One private store and seven keys: the theme mode, whether the
 * scheme follows the wallpaper's generated colours, the seed that generates the scheme while it
 * does not, the style the generated scheme is shaped by, whether the Updates screen checks for a
 * release when it opens, whether that check follows pre-releases, and when the last check settled
 * with a release payload. Nothing else is written to disk.
 */
class Preferences(context: Context) {
    private val store = context.getSharedPreferences("preferences", Context.MODE_PRIVATE)
    private val state = mutableStateOf(readThemeMode())
    private val materialYouState = mutableStateOf(readBoolean("material_you", true))
    private val themeColourState = mutableStateOf(readInt("theme_colour", DefaultThemeColour))
    private val paletteStyleState = mutableStateOf(readPaletteStyle())
    private val autoCheckState = mutableStateOf(readBoolean("update_auto_check", false))
    private val devBuildsState = mutableStateOf(
        readBoolean("update_dev_builds", devBuildsByDefault(context)),
    )
    private val lastCheckState = mutableStateOf(readLong("update_last_check"))

    /** The stored mode, as state: a screen that reads it recomposes when it changes. */
    val themeMode: ThemeMode
        get() = state.value

    /** Applies [mode] at once and remembers it. Every write comes through here. */
    fun setThemeMode(mode: ThemeMode) {
        state.value = mode
        store.edit().putString("theme_mode", mode.name).apply()
    }

    /** Whether the scheme follows the wallpaper's generated colours, as state. */
    val materialYou: Boolean
        get() = materialYouState.value

    /** Applies [enabled] at once and remembers it. */
    fun setMaterialYou(enabled: Boolean) {
        materialYouState.value = enabled
        store.edit().putBoolean("material_you", enabled).apply()
    }

    /** The seed the scheme generates from while Material You is off, as state. */
    val themeColour: Int
        get() = themeColourState.value

    /** Applies [colour] at once and remembers it. Every write comes through here. */
    fun setThemeColour(colour: Int) {
        themeColourState.value = colour
        store.edit().putInt("theme_colour", colour).apply()
    }

    /** The style the generated scheme is shaped by, as state. */
    val paletteStyle: PaletteStyleOption
        get() = paletteStyleState.value

    /** Applies [style] at once and remembers it. Every write comes through here. */
    fun setPaletteStyle(style: PaletteStyleOption) {
        paletteStyleState.value = style
        store.edit().putString("palette_style", style.name).apply()
    }

    /** Whether the Updates screen checks as it opens, as state. */
    val updateAutoCheck: Boolean
        get() = autoCheckState.value

    /** Applies [enabled] at once and remembers it. */
    fun setUpdateAutoCheck(enabled: Boolean) {
        autoCheckState.value = enabled
        store.edit().putBoolean("update_auto_check", enabled).apply()
    }

    /** Whether the update check follows pre-releases as well as stable releases, as state. */
    val updateDevBuilds: Boolean
        get() = devBuildsState.value

    /** Applies [enabled] at once and remembers it. */
    fun setUpdateDevBuilds(enabled: Boolean) {
        devBuildsState.value = enabled
        store.edit().putBoolean("update_dev_builds", enabled).apply()
    }

    /**
     * When a check last settled with a release payload, in epoch millis, as state: 0 means no such
     * check has settled on this device.
     */
    val updateLastCheck: Long
        get() = lastCheckState.value

    /** Applies [epochMillis] at once and remembers it. Every write comes through here. */
    fun setUpdateLastCheck(epochMillis: Long) {
        lastCheckState.value = epochMillis
        store.edit().putLong("update_last_check", epochMillis).apply()
    }

    /** A missing or unknown stored name reads as [ThemeMode.System] and never throws. */
    private fun readThemeMode(): ThemeMode {
        val name = store.getString("theme_mode", null)
        return ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.System
    }

    /**
     * A missing or unknown stored name reads as [PaletteStyleOption.TonalSpot] and never throws.
     */
    private fun readPaletteStyle(): PaletteStyleOption {
        val name = store.getString("palette_style", null)
        return PaletteStyleOption.entries.firstOrNull { it.name == name }
            ?: PaletteStyleOption.TonalSpot
    }

    /**
     * A missing or wrongly typed stored value reads as [default] and never throws, so a store a
     * future build wrote differently still opens.
     */
    private fun readBoolean(key: String, default: Boolean): Boolean =
        store.all[key] as? Boolean ?: default

    /** The same tolerance as [readBoolean]: a missing or wrongly typed seed reads as [default]. */
    private fun readInt(key: String, default: Int): Int = store.all[key] as? Int ?: default

    /** The same tolerance as [readBoolean]: a missing or wrongly typed stamp reads as 0. */
    private fun readLong(key: String): Long = store.all[key] as? Long ?: 0L

    /** A dev build's version name carries a `+` suffix, so it follows pre-releases by default. */
    private fun devBuildsByDefault(context: Context): Boolean =
        appVersionName(context)?.contains('+') == true
}
