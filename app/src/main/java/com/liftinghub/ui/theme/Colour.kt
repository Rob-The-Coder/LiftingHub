package com.liftinghub.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec

/**
 * DESIGN §2: the scheme is generated, never hand-written.
 *
 * Material You on at Android 12 and up generates it from the platform wallpaper scheme. Every
 * other case generates it from a seed with materialkolor at `TonalSpot`, `SPEC_2025` and
 * contrast 0.0: from [themeColour] while Material You is off, and from [DefaultThemeColour]
 * while it is on below Android 12.
 *
 * [materialYou] and [themeColour] default to on and the default seed, so every existing call
 * site keeps its selection.
 *
 * Role usage is decided once in DESIGN §2.2 and read from the scheme at call sites.
 */
@Composable
internal fun appColorScheme(
    dark: Boolean = isSystemInDarkTheme(),
    materialYou: Boolean = true,
    themeColour: Int = DefaultThemeColour,
): ColorScheme {
    val context = LocalContext.current
    val dynamic = materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val seed = if (materialYou) DefaultThemeColour else themeColour

    return when {
        dynamic && dark -> dynamicDarkColorScheme(context)
        dynamic -> dynamicLightColorScheme(context)
        else -> remember(seed, dark) { generatedColorScheme(seed, dark) }
    }
}

/**
 * The one generator configuration: materialkolor's TonalSpot scheme at `SPEC_2025` and contrast
 * 0.0, generated from an opaque ARGB [seed] in either [dark] mode.
 */
internal fun generatedColorScheme(seed: Int, dark: Boolean): ColorScheme =
    dynamicColorScheme(
        seedColor = Color(seed),
        isDark = dark,
        style = PaletteStyle.TonalSpot,
        contrastLevel = 0.0,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
    )
