package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.screens.AppearanceScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import com.liftinghub.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the Appearance row menu: it opens on the row tap, reports the choice once, ticks once per
 * choice, closes itself, and the row shows the value it was handed back. The mode is stateful,
 * the way the shell and `MainActivity` hoist it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppearanceScreenTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val recorded = mutableListOf<ThemeMode>()
    private val mode = mutableStateOf(ThemeMode.System)
    private val haptics = RecordingHaptics()

    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun show() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                AppHapticsProvider(player = haptics) {
                    AppearanceScreen(
                        themeMode = mode.value,
                        onThemeModeChange = {
                            recorded += it
                            mode.value = it
                        },
                        onBack = {},
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `the row opens the menu and the choice lands on the row`() {
        show()

        compose.onNodeWithText(label(R.string.settings_theme_mode)).performClick()
        compose.waitForIdle()

        // The row already prints "System", so the menu item makes two.
        assertEquals(
            2,
            compose.onAllNodesWithText(label(R.string.theme_mode_system))
                .fetchSemanticsNodes().size,
        )
        listOf(R.string.theme_mode_light, R.string.theme_mode_dark).forEach { id ->
            compose.onNodeWithText(label(id)).assertIsDisplayed()
        }
        // The current mode is announced as selected, the way a radio group reports it.
        compose.onNode(hasText(label(R.string.theme_mode_system)) and isSelectable())
            .assertIsSelected()
        listOf(R.string.theme_mode_light, R.string.theme_mode_dark).forEach { id ->
            compose.onNode(hasText(label(id)) and isSelectable()).assertIsNotSelected()
        }
        assertEquals("opening the menu ticks once", listOf(AppHaptic.Tap), haptics.performed)

        compose.onNodeWithText(label(R.string.theme_mode_dark)).performClick()
        compose.waitForIdle()

        assertEquals("the choice is reported once", listOf(ThemeMode.Dark), recorded)
        assertEquals("choosing ticks once more", 2, haptics.performed.size)
        assertEquals("the second tick is a Tap", AppHaptic.Tap, haptics.performed.last())
        listOf(
            R.string.theme_mode_system,
            R.string.theme_mode_light,
        ).forEach { id ->
            compose.onNodeWithText(label(id)).assertDoesNotExist()
        }
        compose.onNodeWithText(label(R.string.theme_mode_dark)).assertIsDisplayed()
    }
}
