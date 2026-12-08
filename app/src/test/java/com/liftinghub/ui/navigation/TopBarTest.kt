package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.liftinghub.R
import com.liftinghub.ui.components.ProfileSheetContent
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the shell's static top bar and the profile card its account action opens. The bar is
 * found by bounds rather than by text, because Home, Plan and Exercises print the same word in
 * the bar as in the tab below it.
 *
 * The shell is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TopBarTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f

    private fun show() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                LiftingShell()
            }
        }
        compose.waitForIdle()
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    /**
     * The bar's title node: the single node carrying [text] whose bounds sit above the nav bar.
     * The page itself prints no heading, so the tab label is the only other node with the word.
     */
    private fun barTitle(text: String): SemanticsNodeInteraction {
        val navTop = compose.onNode(hasText(label(R.string.nav_home)) and isSelectable())
            .fetchSemanticsNode()
            .boundsInRoot
            .top
        val nodes = compose.onAllNodesWithText(text, useUnmergedTree = true)
        val index = nodes.fetchSemanticsNodes().indexOfFirst { it.boundsInRoot.top < navTop }
        check(index >= 0) { "no bar title for \"$text\"" }
        return nodes[index]
    }

    @Test
    fun `the bar carries the page title and follows the tab`() {
        show()

        val home = barTitle(label(R.string.nav_home))
        home.assertIsDisplayed()
        assertEquals(
            "the bar title starts at the screen inset",
            px(16f),
            home.fetchSemanticsNode().boundsInRoot.left,
            px(0.5f),
        )

        compose.onNode(hasText(label(R.string.nav_plan)) and isSelectable()).performClick()
        compose.waitForIdle()
        barTitle(label(R.string.nav_plan)).assertIsDisplayed()
        assertEquals(
            "the bar title and the tab label are the only Plan nodes",
            2,
            compose.onAllNodesWithText(label(R.string.nav_plan)).fetchSemanticsNodes().size,
        )

        compose.onNode(hasText(label(R.string.nav_comp)) and isSelectable()).performClick()
        compose.waitForIdle()
        barTitle(label(R.string.comp_title)).assertIsDisplayed()
        assertEquals(
            "the Comp page keeps its short tab label",
            1,
            compose.onAllNodesWithText(label(R.string.nav_comp)).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun `the account action opens the profile card`() {
        show()

        compose.onNodeWithContentDescription(label(R.string.profile)).performClick()
        compose.waitForIdle()

        listOf(
            R.string.profile_sign_in,
            R.string.profile_statistics,
            R.string.profile_settings,
            R.string.profile_licence,
        ).forEach { id ->
            compose.onNodeWithText(label(id), useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun `the card's content is inert`() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                ProfileSheetContent()
            }
        }
        compose.waitForIdle()

        listOf(
            R.string.profile_sign_in,
            R.string.profile_statistics,
            R.string.profile_settings,
        ).forEach { id ->
            compose.onNodeWithText(label(id)).assertIsDisplayed().assertHasNoClickAction()
        }
    }
}
