package com.liftinghub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.remember
import com.liftinghub.data.Preferences
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.navigation.LiftingShell
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.isDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // The stored preferences. The whole scheme is built from the theme mode, the
            // Material You choice, the theme colour seed and the palette style at the root, so
            // a change swaps it at once instead of interpolating it.
            val preferences = remember { Preferences(applicationContext) }
            LiftingHubTheme(
                darkTheme = preferences.themeMode.isDark(isSystemInDarkTheme()),
                materialYou = preferences.materialYou,
                themeColour = preferences.themeColour,
                paletteStyle = preferences.paletteStyle,
            ) {
                AppHapticsProvider {
                    LiftingShell(
                        themeMode = preferences.themeMode,
                        onThemeModeChange = preferences::setThemeMode,
                        materialYou = preferences.materialYou,
                        onMaterialYouChange = preferences::setMaterialYou,
                        themeColour = preferences.themeColour,
                        onThemeColourChange = preferences::setThemeColour,
                        paletteStyle = preferences.paletteStyle,
                        onPaletteStyleChange = preferences::setPaletteStyle,
                        updateAutoCheck = preferences.updateAutoCheck,
                        onUpdateAutoCheckChange = preferences::setUpdateAutoCheck,
                        updateDevBuilds = preferences.updateDevBuilds,
                        onUpdateDevBuildsChange = preferences::setUpdateDevBuilds,
                        updateLastCheck = preferences.updateLastCheck,
                        onUpdateLastCheckChange = preferences::setUpdateLastCheck,
                    )
                }
            }
        }
    }
}
