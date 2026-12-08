package com.liftinghub.ui.theme

import androidx.annotation.StringRes
import com.liftinghub.R

/** The app's one real setting: which scheme the theme builds. */
enum class ThemeMode(@StringRes val label: Int) {
    System(R.string.theme_mode_system),
    Light(R.string.theme_mode_light),
    Dark(R.string.theme_mode_dark),
}

/** The scheme this mode resolves to when the device reports [systemInDark]. */
fun ThemeMode.isDark(systemInDark: Boolean): Boolean = when (this) {
    ThemeMode.System -> systemInDark
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}
