package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the shell's page transition by where it lands: a tab tap must show the new page, and
 * coming back must render the first page again. The two pages overlap for the length of the
 * cross-fade, so nothing here asserts that the outgoing page is gone.
 *
 * The shell is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LiftingShellTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show() {
        compose.setContent {
            LiftingHubTheme {
                LiftingShell()
            }
        }
        compose.waitForIdle()
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun tab(@StringRes id: Int) = compose.onNode(hasText(label(id)) and isSelectable())

    @Test
    fun `a tab tap shows the new page and coming back shows the first page again`() {
        show()

        compose.onNodeWithText("Nothing logged yet.").assertIsDisplayed()

        listOf(
            R.string.nav_plan to label(R.string.plan_not_built),
            R.string.nav_comp to label(R.string.comp_title),
            // The Exercises screen is the library; "Snatch" labels its Snatch category tile.
            R.string.nav_exercises to "Snatch",
        ).forEach { (destination, marker) ->
            tab(destination).performClick()
            compose.waitForIdle()

            compose.onNodeWithText(marker).assertIsDisplayed()
        }

        tab(R.string.nav_home).performClick()
        compose.waitForIdle()

        compose.onNodeWithText("Nothing logged yet.").assertIsDisplayed()
    }
}
