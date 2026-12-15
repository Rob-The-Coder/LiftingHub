package com.liftinghub.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * DESIGN §2: the scheme is generated, never hand-written.
 *
 * Android 12 and up generates it from the wallpaper, which is the platform version of the
 * same model materialkolor implements. Below 12 the platform has no generator, so the
 * baseline tonal scheme stands in; swapping in materialkolor later replaces this function
 * and nothing else.
 *
 * With [materialYou] off the baseline tonal scheme is used in both modes on every API level;
 * it defaults on so every existing call site keeps today's selection.
 *
 * Role usage is decided once in DESIGN §2.2 and read from the scheme at call sites.
 */
@Composable
internal fun appColorScheme(
    dark: Boolean = isSystemInDarkTheme(),
    materialYou: Boolean = true,
): ColorScheme {
    val context = LocalContext.current
    val dynamic = materialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    return when {
        dynamic && dark -> dynamicDarkColorScheme(context)
        dynamic -> dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
}
