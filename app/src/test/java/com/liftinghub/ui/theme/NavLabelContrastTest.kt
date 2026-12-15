package com.liftinghub.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The selected nav label sits on the page, not inside the capsule, so DESIGN §2.3's
 * `onSecondaryContainer` / `secondaryContainer` row does not cover it. This pins the pair the
 * label actually paints on: `onSecondaryContainer` over `surface`, on the generated default-seed
 * schemes the app now paints.
 */
class NavLabelContrastTest {

    @Test
    fun `light label reads on the page`() {
        assertLegible("light", generatedColorScheme(DefaultThemeColour, dark = false))
    }

    @Test
    fun `dark label reads on the page`() {
        assertLegible("dark", generatedColorScheme(DefaultThemeColour, dark = true))
    }

    private fun assertLegible(mode: String, scheme: ColorScheme) {
        val ratio = contrast(scheme.onSecondaryContainer, scheme.surface)
        assertTrue(
            "$mode: onSecondaryContainer on surface is $ratio, below the 4.0 text floor",
            ratio >= 4.0f,
        )
    }

    private fun contrast(a: Color, b: Color): Float {
        val aLuminance = a.luminance()
        val bLuminance = b.luminance()
        return (maxOf(aLuminance, bLuminance) + 0.05f) / (minOf(aLuminance, bLuminance) + 0.05f)
    }
}
