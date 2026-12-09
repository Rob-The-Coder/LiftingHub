package com.liftinghub.ui.navigation

import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.liftinghub.R
import com.liftinghub.ui.haptics.AppHaptic
import com.liftinghub.ui.haptics.AppHapticsProvider
import com.liftinghub.ui.haptics.HapticPlayer
import com.liftinghub.ui.theme.LiftingHubTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pins the shell first pushed route: the profile card Settings row opens the hub with one tick,
 * the tabs and the top bar leave, the header sits where the reference puts it, and back pops the
 * route and hands the page its bar back.
 *
 * The shell is rendered by Robolectric rather than an emulator, so it runs in
 * `:app:testDebugUnitTest` with the rest of the JVM tests.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsRouteTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var density = 1f
    private val haptics = RecordingHaptics()

    private class RecordingHaptics : HapticPlayer {
        val performed = mutableListOf<AppHaptic>()

        override fun invoke(event: AppHaptic) {
            performed += event
        }
    }

    private fun label(@StringRes id: Int): String = compose.activity.getString(id)

    private fun px(dp: Float): Float = dp * density

    private fun show() {
        compose.setContent {
            LiftingHubTheme(darkTheme = false) {
                density = LocalDensity.current.density
                AppHapticsProvider(player = haptics) {
                    LiftingShell()
                }
            }
        }
        compose.waitForIdle()
    }

    /** The way in: the account action opens the card, then its Settings row opens the hub. */
    private fun openSettings() {
        compose.onNodeWithContentDescription(label(R.string.profile)).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.profile_settings)).performClick()
        compose.waitForIdle()
    }

    private fun tab(@StringRes id: Int) = compose.onNode(hasText(label(id)) and isSelectable())

    private fun tabBounds(@StringRes id: Int) = tab(id).fetchSemanticsNode().boundsInRoot

    /**
     * The header title: the "Settings" node below the back target. The profile card prints the
     * same word in its row, so the test picks by position rather than racing the card exit.
     */
    private fun headerTitle(): SemanticsNodeInteraction {
        val backBottom = compose.onNodeWithContentDescription(label(R.string.back))
            .fetchSemanticsNode().boundsInRoot.bottom
        val nodes = compose.onAllNodesWithText(label(R.string.settings_title), useUnmergedTree = true)
        val index = nodes.fetchSemanticsNodes().indexOfFirst { it.boundsInRoot.top >= backBottom }
        check(index >= 0) { "no header title for Settings" }
        return nodes[index]
    }

    @Test
    fun `Settings opens from the profile card and back returns to the tabs`() {
        show()

        compose.onNodeWithContentDescription(label(R.string.profile)).performClick()
        compose.waitForIdle()
        assertEquals("opening the card is not a row tap", emptyList<AppHaptic>(), haptics.performed)

        compose.onNodeWithText(label(R.string.profile_settings)).performClick()
        compose.waitForIdle()

        assertEquals("the Settings row ticks once", listOf(AppHaptic.Tap), haptics.performed)
        headerTitle().assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance)).assertIsDisplayed()
        compose.onNodeWithText(label(R.string.settings_appearance_detail)).assertIsDisplayed()
        assertEquals(
            "a route leaves no tab in the tree",
            0,
            compose.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
                .fetchSemanticsNodes().size,
        )

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()

        listOf(
            R.string.nav_home,
            R.string.nav_plan,
            R.string.nav_comp,
            R.string.nav_exercises,
        ).forEach { id -> tab(id).assertExists() }
        compose.onNodeWithText(label(R.string.settings_appearance)).assertDoesNotExist()
        assertEquals(
            "the bar is back at the window bottom",
            compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom,
            tabBounds(R.string.nav_home).bottom,
            px(0.5f),
        )
    }

    @Test
    fun `the header is the reference header`() {
        show()
        openSettings()

        val back = compose.onNodeWithContentDescription(label(R.string.back))
        back.assertIsDisplayed()
        val backBounds = back.fetchSemanticsNode().boundsInRoot
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot

        assertEquals("the back target is 40dp wide", px(40f), backBounds.width, px(0.5f))
        assertEquals("the back target is 40dp tall", px(40f), backBounds.height, px(0.5f))
        assertEquals(
            "the route is full-bleed, so the header is 16dp from the window edge",
            window.left + px(16f),
            backBounds.left,
            px(0.5f),
        )

        val title = headerTitle()
        title.assertIsDisplayed()
        val titleBounds = title.fetchSemanticsNode().boundsInRoot
        assertEquals(
            "the title starts at the back target left edge",
            backBounds.left,
            titleBounds.left,
            px(0.5f),
        )
        assertEquals(
            "the back target sits 12dp above the title",
            titleBounds.top - px(12f),
            backBounds.bottom,
            px(0.75f),
        )

        val layouts = mutableListOf<TextLayoutResult>()
        title.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        val style = layout.layoutInput.style
        assertEquals("title size", 36.sp, style.fontSize)
        assertEquals("title weight", FontWeight.Bold, style.fontWeight)
        assertEquals("title line height", 44.sp, style.lineHeight)
        assertEquals("the title never wraps", 1, layout.layoutInput.maxLines)
        assertEquals(
            "a title too wide for its line ellipsises",
            TextOverflow.Ellipsis,
            layout.layoutInput.overflow,
        )
    }
}
