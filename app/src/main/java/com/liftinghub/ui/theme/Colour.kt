package com.liftinghub.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec

/**
 * DESIGN §2: the scheme is generated, never hand-written.
 *
 * Material You on at Android 12 and up reads the platform wallpaper scheme at Tonal spot, and
 * generates from the wallpaper's accent colour at the chosen [paletteStyle] otherwise. Every
 * other case generates it from a seed with materialkolor at `SPEC_2025` and contrast 0.0: from
 * [themeColour] while Material You is off, and from [DefaultThemeColour] while it is on below
 * Android 12.
 *
 * [materialYou], [themeColour] and [paletteStyle] default to on, the default seed and Tonal spot,
 * so every existing call site keeps its selection.
 *
 * Role usage is decided once in DESIGN §2.2 and read from the scheme at call sites.
 */
@Composable
internal fun appColorScheme(
    dark: Boolean = isSystemInDarkTheme(),
    materialYou: Boolean = true,
    themeColour: Int = DefaultThemeColour,
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
): ColorScheme {
    val context = LocalContext.current
    val resources = LocalResources.current
    val dynamic = materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val seed = if (materialYou) DefaultThemeColour else themeColour

    return when {
        dynamic && paletteStyle == PaletteStyleOption.TonalSpot && dark ->
            dynamicDarkColorScheme(context)
        dynamic && paletteStyle == PaletteStyleOption.TonalSpot ->
            dynamicLightColorScheme(context)
        dynamic -> {
            // The wallpaper's accent, read once per configuration behind the Android-12 guard.
            val configuration = LocalConfiguration.current
            val accent = remember(context, configuration) {
                resources.getColor(android.R.color.system_accent1_500, context.theme)
            }
            remember(accent, dark, paletteStyle) {
                generatedColorScheme(accent, dark, paletteStyle)
            }
        }
        else -> remember(seed, dark, paletteStyle) {
            generatedColorScheme(seed, dark, paletteStyle)
        }
    }
}

/**
 * The one generator configuration: materialkolor's [style] scheme at `SPEC_2025` and contrast
 * 0.0, generated from an opaque ARGB [seed] in either [dark] mode. Tonal spot is the default.
 */
internal fun generatedColorScheme(
    seed: Int,
    dark: Boolean,
    style: PaletteStyleOption = PaletteStyleOption.TonalSpot,
): ColorScheme =
    dynamicColorScheme(
        seedColor = Color(seed),
        isDark = dark,
        style = style.style,
        contrastLevel = 0.0,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
    )
