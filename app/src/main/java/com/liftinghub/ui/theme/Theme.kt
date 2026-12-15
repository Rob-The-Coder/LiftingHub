package com.liftinghub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable

/**
 * The whole theme in one call: generated colour, the shape floor, the type scale, and the
 * expressive motion scheme. Screens never configure any of it themselves.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LiftingHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    materialYou: Boolean = true,
    themeColour: Int = DefaultThemeColour,
    paletteStyle: PaletteStyleOption = PaletteStyleOption.TonalSpot,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = appColorScheme(darkTheme, materialYou, themeColour, paletteStyle),
        motionScheme = AppMotion,
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}
