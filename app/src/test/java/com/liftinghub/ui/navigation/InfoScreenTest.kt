package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.screens.InfoScreen
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the Info screen against a version handed in, never the test APK's own manifest, and the
 * shell's way in and out: the hub's Info row opens the screen and back returns to the hub.
 *
 * The screen is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InfoScreenTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun showInfo(versionName: String?) {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                InfoScreen(versionName = versionName, onBack = {})
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `the hero shows the version it is handed`() {
        showInfo(versionName = "2026.12")

        compose.onNodeWithText("2026.12").assertIsDisplayed()
    }

    @Test
    fun `a null version drops the chip`() {
        val version = mutableStateOf<String?>("2026.12")
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                InfoScreen(versionName = version.value, onBack = {})
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("2026.12").assertIsDisplayed()

        version.value = null
        compose.waitForIdle()

        compose.onAllNodesWithText("2026.12").assertCountEquals(0)
    }

    @Test
    fun `the About paragraph and the licence are the last blocks`() {
        showInfo(versionName = "2026.12")

        val about = compose.onNodeWithText(label(R.string.info_about_body))
        about.assertIsDisplayed()
        val licence = compose.onNodeWithText(label(R.string.info_licence))
        licence.assertIsDisplayed()
        assertTrue(
            "the licence closes the page below the About paragraph",
            licence.fetchSemanticsNode().boundsInRoot.top >
                about.fetchSemanticsNode().boundsInRoot.bottom,
        )
    }

    @Test
    fun `the Info row opens the Info screen and back returns to the hub`() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                AppHapticsProvider {
                    LiftingShell()
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithContentDescription(label(R.string.profile)).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.profile_settings)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.settings_info)).performClick()
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.info_about_body)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertDoesNotExist()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        compose.onNodeWithText(label(R.string.settings_appearance)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_info_detail)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.info_about_body)).assertDoesNotExist()
    }
}
